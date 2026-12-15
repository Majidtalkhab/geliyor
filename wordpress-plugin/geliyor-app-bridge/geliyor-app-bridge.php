<?php
/**
 * Plugin Name: GeliYor App Account & Courses Bridge
 * Description: Secure REST API bridge connecting the GeliYor Android app with WordPress, Digits OTP/Login, User Profiles, and WooCommerce Purchased Courses.
 * Version: 1.0.0
 * Author: GeliYor
 * Requires at least: 6.0
 * Requires PHP: 7.4
 */

if (!defined('ABSPATH')) {
    exit;
}

final class GeliYor_App_Bridge {
    const REST_NAMESPACE = 'geliyor-app/v1';
    const OPTION_SECRET = 'geliyor_app_jwt_secret';
    const META_TOKEN_VERSION = 'geliyor_app_token_version';
    const META_REFRESH_TOKENS = 'geliyor_app_refresh_tokens';
    const META_ACTIVITY_LOG = 'geliyor_app_activity_log';
    const ACCESS_TTL_SECONDS = 900;      // 15 minutes
    const REFRESH_TTL_SECONDS = 2592000; // 30 days
    const OTP_TTL_SECONDS = 180;         // 3 minutes

    private static ?self $instance = null;

    public static function instance(): self {
        if (self::$instance === null) {
            self::$instance = new self();
        }
        return self::$instance;
    }

    private function __construct() {
        register_activation_hook(__FILE__, [__CLASS__, 'activate']);
        add_action('rest_api_init', [$this, 'register_routes']);
    }

    public static function activate(): void {
        if (!get_option(self::OPTION_SECRET)) {
            update_option(self::OPTION_SECRET, bin2hex(random_bytes(32)), false);
        }
    }

    private function get_signing_secret(): string {
        $secret = (string) get_option(self::OPTION_SECRET, '');
        if ($secret === '') {
            $secret = bin2hex(random_bytes(32));
            update_option(self::OPTION_SECRET, $secret, false);
        }
        return $secret;
    }

    public function register_routes(): void {
        register_rest_route(self::REST_NAMESPACE, '/status', [
            'methods'             => WP_REST_Server::READABLE,
            'callback'            => [$this, 'handle_status'],
            'permission_callback' => '__return_true',
        ]);

        register_rest_route(self::REST_NAMESPACE, '/auth/otp/request', [
            'methods'             => WP_REST_Server::CREATABLE,
            'callback'            => [$this, 'handle_otp_request'],
            'permission_callback' => '__return_true',
        ]);

        register_rest_route(self::REST_NAMESPACE, '/auth/otp/verify', [
            'methods'             => WP_REST_Server::CREATABLE,
            'callback'            => [$this, 'handle_otp_verify'],
            'permission_callback' => '__return_true',
        ]);

        register_rest_route(self::REST_NAMESPACE, '/auth/login', [
            'methods'             => WP_REST_Server::CREATABLE,
            'callback'            => [$this, 'handle_password_login'],
            'permission_callback' => '__return_true',
        ]);

        register_rest_route(self::REST_NAMESPACE, '/auth/refresh', [
            'methods'             => WP_REST_Server::CREATABLE,
            'callback'            => [$this, 'handle_refresh'],
            'permission_callback' => '__return_true',
        ]);

        register_rest_route(self::REST_NAMESPACE, '/auth/logout', [
            'methods'             => WP_REST_Server::CREATABLE,
            'callback'            => [$this, 'handle_logout'],
            'permission_callback' => '__return_true',
        ]);

        register_rest_route(self::REST_NAMESPACE, '/auth/sso-exchange', [
            'methods'             => WP_REST_Server::CREATABLE,
            'callback'            => [$this, 'handle_sso_exchange'],
            'permission_callback' => [$this, 'require_authenticated_user'],
        ]);

        register_rest_route(self::REST_NAMESPACE, '/auth/sso-consume', [
            'methods'             => WP_REST_Server::CREATABLE,
            'callback'            => [$this, 'handle_sso_consume'],
            'permission_callback' => '__return_true',
        ]);

        register_rest_route(self::REST_NAMESPACE, '/me', [
            [
                'methods'             => WP_REST_Server::READABLE,
                'callback'            => [$this, 'handle_get_me'],
                'permission_callback' => [$this, 'require_authenticated_user'],
            ],
            [
                'methods'             => WP_REST_Server::CREATABLE,
                'callback'            => [$this, 'handle_update_me'],
                'permission_callback' => [$this, 'require_authenticated_user'],
            ],
        ]);

        register_rest_route(self::REST_NAMESPACE, '/courses', [
            'methods'             => WP_REST_Server::READABLE,
            'callback'            => [$this, 'handle_get_courses'],
            'permission_callback' => [$this, 'require_authenticated_user'],
        ]);

        register_rest_route(self::REST_NAMESPACE, '/orders', [
            'methods'             => WP_REST_Server::READABLE,
            'callback'            => [$this, 'handle_get_orders'],
            'permission_callback' => [$this, 'require_authenticated_user'],
        ]);
    }

    public function handle_status(): WP_REST_Response {
        return new WP_REST_Response([
            'ok'                 => true,
            'version'            => '1.0.0',
            'siteName'           => get_bloginfo('name'),
            'digitsActive'       => defined('DIGITS_PLUGIN_VERSION') || function_exists('digit_send_otp') || class_exists('Digits'),
            'wooCommerceActive'  => class_exists('WooCommerce') && function_exists('wc_get_orders'),
            'loginMethods'       => ['otp', 'password', 'web_portal'],
            'purchasedPageUrl'   => home_url('/my_account/purchased-products/'),
            'myAccountUrl'       => home_url('/my_account/'),
        ], 200);
    }

    public function handle_otp_request(WP_REST_Request $request): WP_REST_Response {
        $raw_mobile = sanitize_text_field((string) $request->get_param('mobile'));
        $normalized = $this->normalize_mobile($raw_mobile);
        if ($normalized === null) {
            return $this->error_response('invalid_mobile', 'شماره موبایل واردشده معتبر نیست.', 400);
        }

        if (!$this->consume_rate_limit('otp_req_' . $this->client_ip() . '_' . $normalized['e164'], 5, 600)) {
            return $this->error_response('rate_limited', 'تعداد درخواست‌های کد تأیید بیش از حد مجاز است. لطفاً چند دقیقه صبر کنید.', 429);
        }

        $user = $this->find_user_by_mobile($normalized);
        if (!$user) {
            return $this->error_response(
                'user_not_found',
                'حساب کاربری با این شماره موبایل در سایت گلیور یافت نشد. لطفاً ابتدا از بخش ثبت‌نام سایت عضو شوید.',
                404
            );
        }

        if ($this->is_account_restricted($user->ID)) {
            return $this->error_response('account_restricted', 'حساب کاربری شما در سایت گلیور محدود یا غیرفعال شده است.', 403);
        }

        $otp = (string) random_int(100000, 999999);
        $otp_key = 'geliyor_app_otp_' . hash('sha256', $normalized['e164']);
        set_transient($otp_key, [
            'hash'     => wp_hash_password($otp),
            'user_id'  => (int) $user->ID,
            'attempts' => 0,
            'expires'  => time() + self::OTP_TTL_SECONDS,
        ], self::OTP_TTL_SECONDS + 30);

        $dispatched = $this->dispatch_digits_sms($normalized, $otp);
        if (is_wp_error($dispatched)) {
            delete_transient($otp_key);
            return $this->error_response(
                $dispatched->get_error_code(),
                $dispatched->get_error_message(),
                503
            );
        }

        return new WP_REST_Response([
            'ok'            => true,
            'message'       => 'کد تأیید پیامکی به شماره شما ارسال شد.',
            'expiresInSec'  => self::OTP_TTL_SECONDS,
            'resendWaitSec' => 60,
        ], 200);
    }

    public function handle_otp_verify(WP_REST_Request $request): WP_REST_Response {
        $raw_mobile = sanitize_text_field((string) $request->get_param('mobile'));
        $otp_code   = preg_replace('/\D+/', '', $this->persian_to_english_digits((string) $request->get_param('code')));
        $normalized = $this->normalize_mobile($raw_mobile);

        if ($normalized === null || strlen($otp_code) < 4) {
            return $this->error_response('invalid_otp', 'شماره موبایل یا کد تأیید نامعتبر است.', 400);
        }

        if (!$this->consume_rate_limit('otp_ver_' . $this->client_ip() . '_' . $normalized['e164'], 10, 600)) {
            return $this->error_response('rate_limited', 'تلاش‌های ناموفق زیاد بود. لطفاً دقایقی دیگر دوباره امتحان کنید.', 429);
        }

        $otp_key = 'geliyor_app_otp_' . hash('sha256', $normalized['e164']);
        $record  = get_transient($otp_key);
        if (!is_array($record) || empty($record['expires']) || time() > (int) $record['expires']) {
            delete_transient($otp_key);
            return $this->error_response('otp_expired', 'کد تأیید منقضی شده است. لطفاً درخواست کد جدید بدهید.', 401);
        }

        $attempts = (int) ($record['attempts'] ?? 0) + 1;
        if ($attempts > 5) {
            delete_transient($otp_key);
            return $this->error_response('rate_limited', 'حداکثر تعداد بررسی کد تمام شد. لطفاً کد جدید دریافت کنید.', 429);
        }

        if (!wp_check_password($otp_code, (string) $record['hash'])) {
            $record['attempts'] = $attempts;
            set_transient($otp_key, $record, max(10, (int) $record['expires'] - time()));
            return $this->error_response('invalid_otp', 'کد تأیید واردشده نادرست است.', 401);
        }

        delete_transient($otp_key);
        $user = get_user_by('id', (int) $record['user_id']);
        if (!$user) {
            return $this->error_response('user_not_found', 'حساب کاربری یافت نشد.', 404);
        }
        if ($this->is_account_restricted($user->ID)) {
            return $this->error_response('account_restricted', 'دسترسی حساب کاربری شما محدود شده است.', 403);
        }

        $this->append_activity($user->ID, 'ورود به اپلیکیشن با کد تأیید موبایل');
        return $this->issue_session_response($user, 'otp');
    }

    public function handle_password_login(WP_REST_Request $request): WP_REST_Response {
        $identifier = trim(sanitize_text_field((string) $request->get_param('identifier')));
        $password   = (string) $request->get_param('password');

        if ($identifier === '' || $password === '') {
            return $this->error_response('invalid_credentials', 'نام کاربری/شماره موبایل و رمز عبور الزامی است.', 400);
        }

        if (!$this->consume_rate_limit('pwd_login_' . $this->client_ip() . '_' . strtolower($identifier), 8, 600)) {
            return $this->error_response('rate_limited', 'تعداد تلاش‌های ورود بیش از حد مجاز است. لطفاً چند دقیقه صبر کنید.', 429);
        }

        $login_user = null;
        $normalized = $this->normalize_mobile($identifier);
        if ($normalized !== null) {
            $login_user = $this->find_user_by_mobile($normalized);
        } elseif (is_email($identifier)) {
            $login_user = get_user_by('email', $identifier);
        } else {
            $login_user = get_user_by('login', $identifier);
        }

        $username = $login_user ? $login_user->user_login : $identifier;
        $auth_user = wp_authenticate($username, $password);

        if (is_wp_error($auth_user)) {
            return $this->error_response('invalid_credentials', 'نام کاربری، شماره موبایل یا رمز عبور نادرست است.', 401);
        }
        if ($this->is_account_restricted($auth_user->ID)) {
            return $this->error_response('account_restricted', 'حساب کاربری شما محدود یا مسدود شده است.', 403);
        }

        $this->append_activity($auth_user->ID, 'ورود به اپلیکیشن با رمز عبور');
        return $this->issue_session_response($auth_user, 'password');
    }

    public function handle_refresh(WP_REST_Request $request): WP_REST_Response {
        $refresh_token = trim((string) $request->get_param('refreshToken'));
        if ($refresh_token === '' || strpos($refresh_token, '.') === false) {
            return $this->error_response('invalid_token', 'نشست کاربری نامعتبر است. لطفاً دوباره وارد شوید.', 401);
        }

        [$user_id_raw, $opaque] = explode('.', $refresh_token, 2);
        $user_id = (int) $user_id_raw;
        $user = $user_id > 0 ? get_user_by('id', $user_id) : null;
        if (!$user || $this->is_account_restricted($user->ID)) {
            return $this->error_response('invalid_token', 'نشست کاربری منقضی یا لغو شده است.', 401);
        }

        $stored = get_user_meta($user->ID, self::META_REFRESH_TOKENS, true);
        if (!is_array($stored) || empty($stored)) {
            return $this->error_response('token_expired', 'لطفاً دوباره وارد حساب کاربری خود شوید.', 401);
        }

        $now = time();
        $matched_idx = null;
        $kept = [];
        foreach ($stored as $entry) {
            if (!is_array($entry) || (int) ($entry['exp'] ?? 0) < $now) {
                continue;
            }
            if ($matched_idx === null && !empty($entry['hash']) && wp_check_password($opaque, (string) $entry['hash'])) {
                $matched_idx = count($kept);
            } else {
                $kept[] = $entry;
            }
        }

        if ($matched_idx === null) {
            update_user_meta($user->ID, self::META_REFRESH_TOKENS, $kept);
            return $this->error_response('token_expired', 'نشست کاربری منقضی شده است. لطفاً مجدداً وارد شوید.', 401);
        }

        update_user_meta($user->ID, self::META_REFRESH_TOKENS, $kept);
        return $this->issue_session_response($user, 'refresh');
    }

    public function handle_logout(WP_REST_Request $request): WP_REST_Response {
        $user_id = $this->authenticate_bearer_header($request);
        $refresh_token = trim((string) $request->get_param('refreshToken'));
        $all_devices = (bool) $request->get_param('allDevices');

        if ($user_id > 0) {
            if ($all_devices) {
                $ver = (int) get_user_meta($user_id, self::META_TOKEN_VERSION, true);
                update_user_meta($user_id, self::META_TOKEN_VERSION, $ver + 1);
                delete_user_meta($user_id, self::META_REFRESH_TOKENS);
            } elseif ($refresh_token !== '' && strpos($refresh_token, '.') !== false) {
                [, $opaque] = explode('.', $refresh_token, 2);
                $stored = get_user_meta($user_id, self::META_REFRESH_TOKENS, true);
                if (is_array($stored)) {
                    $filtered = array_values(array_filter($stored, function ($entry) use ($opaque) {
                        return is_array($entry) && !empty($entry['hash']) && !wp_check_password($opaque, (string) $entry['hash']);
                    }));
                    update_user_meta($user_id, self::META_REFRESH_TOKENS, $filtered);
                }
            }
            $this->append_activity($user_id, 'خروج از حساب کاربری اپلیکیشن');
        }

        return new WP_REST_Response(['ok' => true, 'message' => 'خروج با موفقیت انجام شد.'], 200);
    }

    public function handle_sso_exchange(WP_REST_Request $request): WP_REST_Response {
        $user_id = get_current_user_id();
        $raw_target = esc_url_raw((string) $request->get_param('targetUrl'));
        $target_url = $this->sanitize_internal_target_url($raw_target);

        $ticket = bin2hex(random_bytes(24));
        set_transient('geliyor_app_sso_' . hash('sha256', $ticket), [
            'user_id'    => $user_id,
            'target_url' => $target_url,
            'exp'        => time() + 60,
        ], 70);

        return new WP_REST_Response([
            'ok'         => true,
            'ticket'     => $ticket,
            'consumeUrl' => rest_url(self::REST_NAMESPACE . '/auth/sso-consume'),
            'targetUrl'  => $target_url,
            'expiresIn'  => 60,
        ], 200);
    }

    public function handle_sso_consume(WP_REST_Request $request) {
        $ticket = sanitize_text_field((string) $request->get_param('ticket'));
        if ($ticket === '') {
            return $this->error_response('invalid_sso', 'کد انتقال نشست نامعتبر است.', 400);
        }

        $key = 'geliyor_app_sso_' . hash('sha256', $ticket);
        $data = get_transient($key);
        delete_transient($key);

        if (!is_array($data) || empty($data['user_id']) || time() > (int) ($data['exp'] ?? 0)) {
            return $this->error_response('expired_sso', 'نشست انتقال منقضی شده است. لطفاً دوباره تلاش کنید.', 401);
        }

        $user_id = (int) $data['user_id'];
        if ($this->is_account_restricted($user_id)) {
            return $this->error_response('account_restricted', 'حساب کاربری غیرفعال است.', 403);
        }

        wp_clear_auth_cookie();
        wp_set_current_user($user_id);
        wp_set_auth_cookie($user_id, true, is_ssl());

        $redirect = $this->sanitize_internal_target_url((string) ($data['target_url'] ?? ''));
        wp_safe_redirect($redirect);
        exit;
    }

    public function handle_get_me(): WP_REST_Response {
        $user = wp_get_current_user();
        return new WP_REST_Response([
            'ok'      => true,
            'profile' => $this->build_profile_payload($user),
        ], 200);
    }

    public function handle_update_me(WP_REST_Request $request): WP_REST_Response {
        $user = wp_get_current_user();
        $first_name   = sanitize_text_field((string) $request->get_param('firstName'));
        $last_name    = sanitize_text_field((string) $request->get_param('lastName'));
        $display_name = sanitize_text_field((string) $request->get_param('displayName'));
        $email        = sanitize_email((string) $request->get_param('email'));

        $update_args = ['ID' => $user->ID];
        if ($first_name !== '') {
            $update_args['first_name'] = $first_name;
            update_user_meta($user->ID, 'billing_first_name', $first_name);
        }
        if ($last_name !== '') {
            $update_args['last_name'] = $last_name;
            update_user_meta($user->ID, 'billing_last_name', $last_name);
        }
        if ($display_name !== '') {
            $update_args['display_name'] = $display_name;
        }
        if ($email !== '') {
            if (!is_email($email)) {
                return $this->error_response('invalid_email', 'فرمت ایمیل واردشده صحیح نیست.', 400);
            }
            $existing_owner = email_exists($email);
            if ($existing_owner && (int) $existing_owner !== (int) $user->ID) {
                return $this->error_response('duplicate_email', 'این ایمیل قبلاً برای حساب دیگری ثبت شده است.', 409);
            }
            $update_args['user_email'] = $email;
            update_user_meta($user->ID, 'billing_email', $email);
        }

        $res = wp_update_user($update_args);
        if (is_wp_error($res)) {
            return $this->error_response('update_failed', $res->get_error_message(), 400);
        }

        $this->append_activity($user->ID, 'بروزرسانی اطلاعات پروفایل کاربری');
        $fresh_user = get_user_by('id', $user->ID);
        return new WP_REST_Response([
            'ok'      => true,
            'message' => 'اطلاعات پروفایل با موفقیت ذخیره شد.',
            'profile' => $this->build_profile_payload($fresh_user),
        ], 200);
    }

    public function handle_get_courses(): WP_REST_Response {
        if (!function_exists('wc_get_orders')) {
            return $this->error_response('woo_missing', 'ووکامرس روی سرور فعال نیست.', 500);
        }

        $user_id = get_current_user_id();
        $orders = wc_get_orders([
            'customer_id' => $user_id,
            'limit'       => 100,
            'orderby'     => 'date',
            'order'       => 'DESC',
        ]);

        $courses_by_product = [];
        $order_summaries = [];

        foreach ($orders as $order) {
            if (!$order instanceof WC_Order) {
                continue;
            }
            $status = $order->get_status();
            $date_created = $order->get_date_created();
            $date_formatted = $date_created ? wp_date('Y/m/d', $date_created->getTimestamp()) : '';
            $item_titles = [];

            foreach ($order->get_items() as $item) {
                if (!$item instanceof WC_Order_Item_Product) {
                    continue;
                }
                $product = $item->get_product();
                $product_id = $item->get_product_id();
                $title = $item->get_name();
                $item_titles[] = $title;

                if (!$product_id) {
                    continue;
                }
                if (!$this->is_course_product($product_id, $product)) {
                    continue;
                }

                $access = $this->evaluate_course_access($order, $status, $product_id, $user_id);
                $existing_priority = $courses_by_product[$product_id]['_priority'] ?? -1;
                if ($access['priority'] < $existing_priority) {
                    continue;
                }

                $image_url = '';
                $short_desc = '';
                $course_url = '';
                if ($product instanceof WC_Product) {
                    $thumb_id = $product->get_image_id();
                    $image_url = $thumb_id ? (string) wp_get_attachment_image_url($thumb_id, 'medium_large') : '';
                    $short_desc = wp_strip_all_tags($product->get_short_description() ?: $product->get_description());
                    if ($access['status'] === 'active') {
                        $course_url = $this->resolve_course_content_url($product_id, $product, $order);
                    }
                }

                $courses_by_product[$product_id] = [
                    '_priority'       => $access['priority'],
                    'courseId'        => (string) $product_id,
                    'productId'       => (int) $product_id,
                    'title'           => $title,
                    'shortDescription'=> mb_substr(trim($short_desc), 0, 180),
                    'thumbnailUrl'    => $image_url,
                    'purchaseDate'    => $date_formatted,
                    'orderId'         => (int) $order->get_id(),
                    'orderNumber'     => (string) $order->get_order_number(),
                    'paymentStatus'   => $status,
                    'paymentStatusFa' => $this->translate_order_status($status),
                    'accessStatus'    => $access['status'],
                    'accessReasonFa'  => $access['reasonFa'],
                    'courseUrl'       => $course_url,
                    'orderDetailUrl'  => $order->get_view_order_url(),
                    'priceFormatted'  => html_entity_decode(wp_strip_all_tags($order->get_formatted_line_subtotal($item))),
                ];
            }

            $order_summaries[] = [
                'orderId'         => (int) $order->get_id(),
                'orderNumber'     => (string) $order->get_order_number(),
                'createdAt'       => $date_formatted,
                'status'          => $status,
                'statusFa'        => $this->translate_order_status($status),
                'paymentMethodFa' => (string) $order->get_payment_method_title(),
                'totalFormatted'  => html_entity_decode(wp_strip_all_tags($order->get_formatted_order_total())),
                'itemTitles'      => $item_titles,
                'isPaid'          => (bool) $order->is_paid(),
            ];
        }

        $courses = array_values(array_map(function ($row) {
            unset($row['_priority']);
            return $row;
        }, $courses_by_product));

        return new WP_REST_Response([
            'ok'      => true,
            'courses' => $courses,
            'orders'  => $order_summaries,
        ], 200);
    }

    public function handle_get_orders(): WP_REST_Response {
        return $this->handle_get_courses();
    }

    public function require_authenticated_user(WP_REST_Request $request): bool {
        $user_id = $this->authenticate_bearer_header($request);
        if ($user_id <= 0 || $this->is_account_restricted($user_id)) {
            return false;
        }
        wp_set_current_user($user_id);
        return true;
    }

    private function authenticate_bearer_header(WP_REST_Request $request): int {
        $header = (string) $request->get_header('authorization');
        if ($header === '' && !empty($_SERVER['HTTP_AUTHORIZATION'])) {
            $header = (string) $_SERVER['HTTP_AUTHORIZATION'];
        }
        if (stripos($header, 'Bearer ') !== 0) {
            return 0;
        }

        $token = trim(substr($header, 7));
        $parts = explode('.', $token);
        if (count($parts) !== 3) {
            return 0;
        }

        [$h64, $p64, $s64] = $parts;
        $expected_sig = $this->base64url_encode(hash_hmac('sha256', $h64 . '.' . $p64, $this->get_signing_secret(), true));
        if (!hash_equals($expected_sig, $s64)) {
            return 0;
        }

        $payload = json_decode($this->base64url_decode($p64), true);
        if (!is_array($payload) || empty($payload['sub']) || empty($payload['exp'])) {
            return 0;
        }
        if (time() > (int) $payload['exp']) {
            return 0;
        }

        $user_id = (int) $payload['sub'];
        $expected_ver = (int) get_user_meta($user_id, self::META_TOKEN_VERSION, true);
        if ((int) ($payload['ver'] ?? 0) !== $expected_ver) {
            return 0;
        }

        return $user_id;
    }

    private function issue_session_response(WP_User $user, string $login_method): WP_REST_Response {
        $now = time();
        $exp = $now + self::ACCESS_TTL_SECONDS;
        $ver = (int) get_user_meta($user->ID, self::META_TOKEN_VERSION, true);

        $header_b64  = $this->base64url_encode(wp_json_encode(['alg' => 'HS256', 'typ' => 'JWT']));
        $payload_b64 = $this->base64url_encode(wp_json_encode([
            'sub' => (int) $user->ID,
            'iat' => $now,
            'exp' => $exp,
            'ver' => $ver,
            'jti' => bin2hex(random_bytes(8)),
        ]));
        $sig_b64 = $this->base64url_encode(hash_hmac('sha256', $header_b64 . '.' . $payload_b64, $this->get_signing_secret(), true));
        $access_token = $header_b64 . '.' . $payload_b64 . '.' . $sig_b64;

        $opaque_refresh = bin2hex(random_bytes(32));
        $refresh_token  = $user->ID . '.' . $opaque_refresh;
        $stored = get_user_meta($user->ID, self::META_REFRESH_TOKENS, true);
        $stored = is_array($stored) ? array_values(array_filter($stored, function ($entry) use ($now) {
            return is_array($entry) && (int) ($entry['exp'] ?? 0) >= $now;
        })) : [];
        $stored[] = [
            'hash' => wp_hash_password($opaque_refresh),
            'exp'  => $now + self::REFRESH_TTL_SECONDS,
        ];
        if (count($stored) > 5) {
            $stored = array_slice($stored, -5);
        }
        update_user_meta($user->ID, self::META_REFRESH_TOKENS, $stored);

        return new WP_REST_Response([
            'ok'               => true,
            'accessToken'      => $access_token,
            'refreshToken'     => $refresh_token,
            'expiresAtEpochSec'=> $exp,
            'loginMethod'      => $login_method,
            'profile'          => $this->build_profile_payload($user),
        ], 200);
    }

    private function build_profile_payload(WP_User $user): array {
        $mobile = (string) get_user_meta($user->ID, 'digits_phone', true);
        if ($mobile === '') {
            $cc = (string) get_user_meta($user->ID, 'digt_countrycode', true);
            $no = (string) get_user_meta($user->ID, 'digits_phone_no', true);
            $mobile = trim($cc . $no);
        }
        if ($mobile === '') {
            $mobile = (string) get_user_meta($user->ID, 'billing_phone', true);
        }

        $first = (string) $user->first_name ?: (string) get_user_meta($user->ID, 'billing_first_name', true);
        $last  = (string) $user->last_name ?: (string) get_user_meta($user->ID, 'billing_last_name', true);
        $activity = get_user_meta($user->ID, self::META_ACTIVITY_LOG, true);
        if (!is_array($activity)) {
            $activity = [];
        }

        $notifications = apply_filters('geliyor_app_user_notifications', [], $user->ID);
        if (!is_array($notifications)) {
            $notifications = [];
        }

        return [
            'userId'                   => (int) $user->ID,
            'username'                 => (string) $user->user_login,
            'displayName'              => (string) ($user->display_name ?: trim($first . ' ' . $last) ?: $user->user_login),
            'firstName'                => $first,
            'lastName'                 => $last,
            'mobile'                   => $mobile,
            'email'                    => (string) $user->user_email,
            'avatarUrl'                => (string) get_avatar_url($user->ID, ['size' => 256]),
            'registeredAt'             => wp_date('Y/m/d', strtotime($user->user_registered)),
            'accountStatus'            => $this->is_account_restricted($user->ID) ? 'restricted' : 'active',
            'accountStatusFa'          => $this->is_account_restricted($user->ID) ? 'محدود' : 'فعال',
            'unreadNotificationsCount' => count($notifications),
            'notifications'            => array_values($notifications),
            'recentActivities'         => array_values($activity),
        ];
    }

    private function evaluate_course_access(WC_Order $order, string $status, int $product_id, int $user_id): array {
        $custom = apply_filters('geliyor_app_course_access_override', null, $order, $product_id, $user_id);
        if (is_array($custom) && isset($custom['status'], $custom['reasonFa'])) {
            $prio = $custom['status'] === 'active' ? 3 : ($custom['status'] === 'pending' ? 2 : 1);
            return ['status' => $custom['status'], 'reasonFa' => $custom['reasonFa'], 'priority' => $prio];
        }

        if ($status === 'completed' || ($status === 'processing' && $order->is_paid())) {
            $has_bought = function_exists('wc_customer_bought_product')
                ? wc_customer_bought_product($order->get_billing_email(), $user_id, $product_id)
                : true;
            if ($has_bought && $order->get_total_refunded() < $order->get_total()) {
                return [
                    'status'   => 'active',
                    'reasonFa' => 'دسترسی کامل به محتوای دوره فعال است',
                    'priority' => 3,
                ];
            }
        }

        if (in_array($status, ['pending', 'on-hold'], true)) {
            return [
                'status'   => 'pending',
                'reasonFa' => 'در انتظار تکمیل پرداخت یا تأیید سفارش',
                'priority' => 2,
            ];
        }

        return [
            'status'   => 'inactive',
            'reasonFa' => 'سفارش لغو، ناموفق یا مسترد شده و دسترسی غیرفعال است',
            'priority' => 1,
        ];
    }

    private function is_course_product(int $product_id, $product): bool {
        $cats = wp_get_post_terms($product_id, 'product_cat', ['fields' => 'slugs']);
        $course_slugs = apply_filters('geliyor_app_course_category_slugs', [
            'course-divination',
            'learn-omen',
            'educational-pamphlets',
            'horoscope-file',
        ]);
        if (is_array($cats) && array_intersect($cats, $course_slugs)) {
            return true;
        }
        $lesson_url = get_post_meta($product_id, '_cms_lesson_url', true);
        if (!empty($lesson_url)) {
            return true;
        }
        return (bool) apply_filters('geliyor_app_is_course_product', $product instanceof WC_Product && ($product->is_virtual() || $product->is_downloadable()), $product_id, $product);
    }

    private function resolve_course_content_url(int $product_id, WC_Product $product, WC_Order $order): string {
        foreach (['_cms_lesson_url', '_geliyor_course_url', '_course_url'] as $meta_key) {
            $val = trim((string) get_post_meta($product_id, $meta_key, true));
            if ($val !== '' && wp_http_validate_url($val)) {
                return $val;
            }
        }
        $lesson_id = (int) get_post_meta($product_id, '_cms_lesson_id', true);
        if ($lesson_id > 0 && ($lesson_link = get_permalink($lesson_id))) {
            return $lesson_link;
        }
        $downloads = $order->get_downloadable_items();
        foreach ($downloads as $dl) {
            if ((int) ($dl['product_id'] ?? 0) === $product_id && !empty($dl['download_url'])) {
                return (string) $dl['download_url'];
            }
        }
        $filtered = (string) apply_filters('geliyor_app_course_content_url', '', $product_id, $product, $order);
        if ($filtered !== '') {
            return $filtered;
        }
        return home_url('/my_account/purchased-products/');
    }

    private function dispatch_digits_sms(array $normalized, string $otp) {
        $custom = apply_filters('geliyor_app_send_otp_sms', null, $normalized['countrycode'], $normalized['national'], $otp);
        if ($custom === true) {
            return true;
        }
        if (is_wp_error($custom)) {
            return $custom;
        }
        if (function_exists('digits_send_sms')) {
            $sent = digits_send_sms($normalized['countrycode'], $normalized['national'], $otp);
            if ($sent) {
                return true;
            }
        }
        if (function_exists('digit_send_otp')) {
            $res = digit_send_otp($normalized['countrycode'], $normalized['national'], $otp, '', '');
            if ($res) {
                return true;
            }
        }
        return new WP_Error(
            'sms_gateway_unavailable',
            'ارسال مستقیم پیامک از درگاه Digits نیاز به اتصال هوک پیامک در سایت دارد.'
        );
    }

    private function find_user_by_mobile(array $normalized): ?WP_User {
        $candidates = array_unique([
            $normalized['e164'],
            $normalized['local0'],
            $normalized['national'],
        ]);
        foreach (['digits_phone', 'digits_phone_no', 'billing_phone'] as $meta_key) {
            $users = get_users([
                'meta_key'     => $meta_key,
                'meta_value'   => $candidates,
                'meta_compare' => 'IN',
                'number'       => 2,
            ]);
            if (!empty($users)) {
                return $users[0];
            }
        }
        foreach ($candidates as $login) {
            $u = get_user_by('login', $login);
            if ($u) {
                return $u;
            }
        }
        return null;
    }

    private function normalize_mobile(string $raw): ?array {
        $digits = preg_replace('/\D+/', '', $this->persian_to_english_digits($raw));
        if (strlen($digits) === 12 && strpos($digits, '98') === 0) {
            $national = substr($digits, 2);
        } elseif (strlen($digits) === 11 && strpos($digits, '09') === 0) {
            $national = substr($digits, 1);
        } elseif (strlen($digits) === 10 && strpos($digits, '9') === 0) {
            $national = $digits;
        } else {
            return null;
        }
        return [
            'countrycode' => '+98',
            'national'    => $national,
            'local0'      => '0' . $national,
            'e164'        => '+98' . $national,
        ];
    }

    private function persian_to_english_digits(string $text): string {
        return strtr($text, [
            '۰' => '0', '۱' => '1', '۲' => '2', '۳' => '3', '۴' => '4',
            '۵' => '5', '۶' => '6', '۷' => '7', '۸' => '8', '۹' => '9',
            '٠' => '0', '١' => '1', '٢' => '2', '٣' => '3', '٤' => '4',
            '٥' => '5', '٦' => '6', '٧' => '7', '٨' => '8', '٩' => '9',
        ]);
    }

    private function translate_order_status(string $status): string {
        $map = [
            'completed'  => 'تکمیل شده (پرداخت موفق)',
            'processing' => 'در حال پردازش (پرداخت موفق)',
            'on-hold'    => 'در انتظار تأیید پرداخت',
            'pending'    => 'در انتظار پرداخت',
            'cancelled'  => 'لغو شده',
            'refunded'   => 'مسترد شده',
            'failed'     => 'پرداخت ناموفق',
        ];
        return $map[$status] ?? $status;
    }

    private function sanitize_internal_target_url(string $url): string {
        $fallback = home_url('/my_account/purchased-products/');
        if ($url === '') {
            return $fallback;
        }
        $home_host = wp_parse_url(home_url(), PHP_URL_HOST);
        $target_host = wp_parse_url($url, PHP_URL_HOST);
        $scheme = wp_parse_url($url, PHP_URL_SCHEME);
        if (!$target_host || strcasecmp($home_host, $target_host) !== 0 || !in_array($scheme, ['https', 'http'], true)) {
            return $fallback;
        }
        return $url;
    }

    private function is_account_restricted(int $user_id): bool {
        return (bool) get_user_meta($user_id, 'geliyor_account_disabled', true);
    }

    private function append_activity(int $user_id, string $title): void {
        $log = get_user_meta($user_id, self::META_ACTIVITY_LOG, true);
        if (!is_array($log)) {
            $log = [];
        }
        array_unshift($log, [
            'title'     => $title,
            'timestamp' => wp_date('Y/m/d • H:i'),
        ]);
        update_user_meta($user_id, self::META_ACTIVITY_LOG, array_slice($log, 0, 15));
    }

    private function consume_rate_limit(string $key, int $limit, int $window_sec): bool {
        $tkey  = 'geliyor_rl_' . hash('sha256', $key);
        $count = (int) get_transient($tkey);
        if ($count >= $limit) {
            return false;
        }
        set_transient($tkey, $count + 1, $window_sec);
        return true;
    }

    private function client_ip(): string {
        return sanitize_text_field((string) ($_SERVER['REMOTE_ADDR'] ?? '0.0.0.0'));
    }

    private function error_response(string $code, string $message, int $status): WP_REST_Response {
        return new WP_REST_Response([
            'ok'      => false,
            'code'    => $code,
            'message' => $message,
        ], $status);
    }

    private function base64url_encode(string $data): string {
        return rtrim(strtr(base64_encode($data), '+/', '-_'), '=');
    }

    private function base64url_decode(string $data): string {
        $pad = strlen($data) % 4;
        if ($pad > 0) {
            $data .= str_repeat('=', 4 - $pad);
        }
        return (string) base64_decode(strtr($data, '-_', '+/'));
    }
}

GeliYor_App_Bridge::instance();
