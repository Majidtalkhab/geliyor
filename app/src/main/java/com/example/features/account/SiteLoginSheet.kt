package com.example.features.account

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Sms
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.core.ui.GlassMysticalCard
import com.example.core.ui.GoldGradientButton
import com.example.core.util.toPersianDigits
import com.example.data.model.SiteBridgeStatus
import com.example.data.repository.GeliYorAccountRepository
import com.example.ui.theme.DeepPurple
import com.example.ui.theme.ErrorRose
import com.example.ui.theme.Gold
import com.example.ui.theme.GoldBorderSubtle
import com.example.ui.theme.GoldLight
import com.example.ui.theme.MutedLavender
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.SoftPink
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.WhiteText

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SiteLoginBottomSheet(
    uiState: SiteLoginUiState,
    bridgeStatus: SiteBridgeStatus,
    isCheckingBridge: Boolean,
    onDismiss: () -> Unit,
    onRecheckBridge: () -> Unit,
    onMobileChanged: (String) -> Unit,
    onOtpChanged: (String) -> Unit,
    onResetOtp: () -> Unit,
    onRequestOtp: () -> Unit,
    onVerifyOtp: () -> Unit,
    onIdentifierChanged: (String) -> Unit,
    onPasswordChanged: (String) -> Unit,
    onPasswordLogin: () -> Unit,
    onOpenDirectSiteLogin: () -> Unit,
    onOpenSiteSignup: () -> Unit,
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = OTP (Digits), 1 = Password
    var showPassword by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = DeepPurple,
        contentColor = WhiteText,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "ورود به حساب سایت گلیور",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = GoldLight,
                    )
                    Text(
                        text = "با همان شماره موبایل یا اطلاعات حساب geliyor.ir وارد شوید",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedLavender,
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Outlined.Close, contentDescription = "بستن", tint = MutedLavender)
                }
            }

            if (!bridgeStatus.isAvailable) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(RoyalPurple.copy(alpha = 0.45f))
                        .padding(12.dp),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.Info, contentDescription = null, tint = GoldLight, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "وضعیت رابط API سایت گلیور",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = GoldLight,
                            )
                        }
                        Text(
                            text = bridgeStatus.statusMessageFa.ifBlank {
                                "افزونه رابط REST روی وردپرس هنوز فعال نیست؛ برای ورود فوری از دکمه «ورود مستقیم از سایت» زیر استفاده کنید."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = WhiteText,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            GoldGradientButton(
                                text = "ورود مستقیم در سایت (Digits)",
                                leadingIcon = Icons.Outlined.Language,
                                onClick = onOpenDirectSiteLogin,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("site_direct_web_login_button"),
                            )
                            IconButton(
                                onClick = onRecheckBridge,
                                enabled = !isCheckingBridge,
                                modifier = Modifier.size(48.dp),
                            ) {
                                if (isCheckingBridge) {
                                    CircularProgressIndicator(color = Gold, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                                } else {
                                    Icon(Icons.Outlined.Refresh, contentDescription = "بررسی مجدد API سایت", tint = GoldLight)
                                }
                            }
                        }
                    }
                }
            }

            // Login Method Selector
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                FilterChip(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    leadingIcon = { Icon(Icons.Outlined.Sms, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    label = { Text("کد تأیید پیامکی") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Gold,
                        selectedLabelColor = DeepPurple,
                        selectedLeadingIconColor = DeepPurple,
                        containerColor = SurfaceCard,
                        labelColor = MutedLavender,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("login_tab_otp"),
                )
                FilterChip(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    leadingIcon = { Icon(Icons.Outlined.Lock, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    label = { Text("نام کاربری و رمز") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Gold,
                        selectedLabelColor = DeepPurple,
                        selectedLeadingIconColor = DeepPurple,
                        containerColor = SurfaceCard,
                        labelColor = MutedLavender,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("login_tab_password"),
                )
            }

            if (selectedTab == 0) {
                OutlinedTextField(
                    value = uiState.mobileInput,
                    onValueChange = onMobileChanged,
                    enabled = !uiState.otpSent && !uiState.isSubmitting,
                    label = { Text("شماره موبایل (ثبت‌شده در سایت)") },
                    placeholder = { Text("مثلاً 09123456789") },
                    leadingIcon = { Icon(Icons.Outlined.PhoneAndroid, contentDescription = null, tint = Gold) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    colors = loginTextFieldColors(),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("otp_mobile_input"),
                )

                if (uiState.otpSent) {
                    OutlinedTextField(
                        value = uiState.otpCodeInput,
                        onValueChange = onOtpChanged,
                        enabled = !uiState.isSubmitting,
                        label = { Text("کد تأیید پیامکی") },
                        placeholder = { Text("کد ارسال‌شده را وارد کنید") },
                        leadingIcon = { Icon(Icons.Outlined.Sms, contentDescription = null, tint = GoldLight) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        colors = loginTextFieldColors(),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("otp_code_input"),
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        TextButton(onClick = onResetOtp, enabled = !uiState.isSubmitting) {
                            Text("تغییر شماره موبایل", color = SoftPink)
                        }
                        if (uiState.resendSecondsRemaining > 0) {
                            Text(
                                text = "ارسال مجدد تا ${uiState.resendSecondsRemaining.toPersianDigits()} ثانیه",
                                style = MaterialTheme.typography.labelMedium,
                                color = MutedLavender,
                            )
                        } else {
                            TextButton(onClick = onRequestOtp, enabled = !uiState.isSubmitting) {
                                Text("ارسال مجدد کد", color = GoldLight)
                            }
                        }
                    }

                    GoldGradientButton(
                        text = if (uiState.isSubmitting) "در حال بررسی کد..." else "تأیید و ورود به حساب",
                        onClick = onVerifyOtp,
                        enabled = !uiState.isSubmitting && uiState.otpCodeInput.isNotBlank(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("verify_otp_button"),
                    )
                } else {
                    GoldGradientButton(
                        text = if (uiState.isSubmitting) "در حال ارسال کد..." else "ارسال کد تأیید پیامکی",
                        onClick = onRequestOtp,
                        enabled = !uiState.isSubmitting &&
                            GeliYorAccountRepository.normalizeIranianMobile(uiState.mobileInput) != null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("send_otp_button"),
                    )
                }
            } else {
                OutlinedTextField(
                    value = uiState.identifierInput,
                    onValueChange = onIdentifierChanged,
                    enabled = !uiState.isSubmitting,
                    label = { Text("نام کاربری، شماره موبایل یا ایمیل") },
                    leadingIcon = { Icon(Icons.Outlined.PersonOutline, contentDescription = null, tint = Gold) },
                    singleLine = true,
                    colors = loginTextFieldColors(),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("password_identifier_input"),
                )

                OutlinedTextField(
                    value = uiState.passwordInput,
                    onValueChange = onPasswordChanged,
                    enabled = !uiState.isSubmitting,
                    label = { Text("رمز عبور") },
                    leadingIcon = { Icon(Icons.Outlined.Lock, contentDescription = null, tint = Gold) },
                    trailingIcon = {
                        IconButton(onClick = { showPassword = !showPassword }) {
                            Icon(
                                imageVector = if (showPassword) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                contentDescription = if (showPassword) "مخفی کردن رمز عبور" else "نمایش رمز عبور",
                                tint = MutedLavender,
                            )
                        }
                    },
                    visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    singleLine = true,
                    colors = loginTextFieldColors(),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("password_secret_input"),
                )

                GoldGradientButton(
                    text = if (uiState.isSubmitting) "در حال احراز هویت..." else "ورود با رمز عبور",
                    onClick = onPasswordLogin,
                    enabled = !uiState.isSubmitting &&
                        uiState.identifierInput.isNotBlank() &&
                        uiState.passwordInput.isNotEmpty(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("password_login_submit_button"),
                )
            }

            if (uiState.infoMessage != null) {
                Text(
                    text = uiState.infoMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = SuccessEmerald,
                )
            }

            if (uiState.errorMessage != null) {
                GlassMysticalCard(
                    borderColor = ErrorRose.copy(alpha = 0.6f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = uiState.errorMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = ErrorRose,
                        modifier = Modifier.padding(12.dp),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = onOpenDirectSiteLogin,
                    border = BorderStroke(1.dp, Gold.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Text("ورود از درگاه سایت", color = GoldLight)
                }
                OutlinedButton(
                    onClick = onOpenSiteSignup,
                    border = BorderStroke(1.dp, SoftPink.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Text("ثبت‌نام در سایت", color = SoftPink)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun loginTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = Gold,
    unfocusedBorderColor = GoldBorderSubtle,
    focusedTextColor = WhiteText,
    unfocusedTextColor = WhiteText,
    focusedLabelColor = GoldLight,
    unfocusedLabelColor = MutedLavender,
    cursorColor = Gold,
)
