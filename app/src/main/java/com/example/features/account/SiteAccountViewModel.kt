package com.example.features.account

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.SiteAccountState
import com.example.data.repository.GeliYorAccountRepository
import com.example.data.repository.SiteRepoResult
import com.example.data.repository.WebViewLaunchRequest
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class SiteLoginUiState(
    val mobileInput: String = "",
    val otpCodeInput: String = "",
    val otpSent: Boolean = false,
    val resendSecondsRemaining: Int = 0,
    val identifierInput: String = "",
    val passwordInput: String = "",
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val infoMessage: String? = null,
)

class SiteAccountViewModel(
    private val repository: GeliYorAccountRepository,
    appContext: Context? = null,
) : ViewModel() {

    private val _accountState = MutableStateFlow<SiteAccountState>(SiteAccountState.Loading)
    val accountState: StateFlow<SiteAccountState> = _accountState.asStateFlow()

    private val _loginUiState = MutableStateFlow(SiteLoginUiState())
    val loginUiState: StateFlow<SiteLoginUiState> = _loginUiState.asStateFlow()

    private val _uiFeedback = MutableStateFlow<String?>(null)
    val uiFeedback: StateFlow<String?> = _uiFeedback.asStateFlow()

    private var countdownJob: Job? = null
    private val connectivityManager: ConnectivityManager? =
        appContext?.applicationContext?.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
    private var networkCallback: ConnectivityManager.NetworkCallback? = null

    init {
        initialize()
        registerAutoReconnectSync()
    }

    private fun registerAutoReconnectSync() {
        val cm = connectivityManager ?: return
        val cb = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                val cur = _accountState.value
                if (cur is SiteAccountState.Authenticated && cur.isOfflineCached && !cur.isSyncing) {
                    syncAccount()
                } else if (cur is SiteAccountState.SignedOut && !cur.bridgeStatus.isAvailable && !cur.isCheckingBridge) {
                    recheckBridge()
                }
            }
        }
        val request = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()
        runCatching {
            cm.registerNetworkCallback(request, cb)
            networkCallback = cb
        }
    }

    override fun onCleared() {
        networkCallback?.let { cb ->
            runCatching { connectivityManager?.unregisterNetworkCallback(cb) }
        }
        networkCallback = null
        super.onCleared()
    }

    fun initialize() {
        viewModelScope.launch {
            _accountState.value = SiteAccountState.Loading
            _accountState.value = repository.loadInitialAccountState()
        }
    }

    fun recheckBridge() {
        val current = _accountState.value
        viewModelScope.launch {
            if (current is SiteAccountState.SignedOut) {
                _accountState.value = current.copy(isCheckingBridge = true)
                val status = repository.checkBridgeStatus()
                _accountState.value = current.copy(
                    bridgeStatus = status,
                    isCheckingBridge = false,
                )
            }
        }
    }

    fun onMobileChanged(value: String) {
        _loginUiState.value = _loginUiState.value.copy(
            mobileInput = value,
            errorMessage = null,
        )
    }

    fun onOtpCodeChanged(value: String) {
        _loginUiState.value = _loginUiState.value.copy(
            otpCodeInput = value.take(8),
            errorMessage = null,
        )
    }

    fun onResetOtpStep() {
        countdownJob?.cancel()
        _loginUiState.value = _loginUiState.value.copy(
            otpSent = false,
            otpCodeInput = "",
            resendSecondsRemaining = 0,
            errorMessage = null,
            infoMessage = null,
        )
    }

    fun onIdentifierChanged(value: String) {
        _loginUiState.value = _loginUiState.value.copy(
            identifierInput = value,
            errorMessage = null,
        )
    }

    fun onPasswordChanged(value: String) {
        _loginUiState.value = _loginUiState.value.copy(
            passwordInput = value,
            errorMessage = null,
        )
    }

    fun requestOtp() {
        val mobile = _loginUiState.value.mobileInput
        viewModelScope.launch {
            _loginUiState.value = _loginUiState.value.copy(
                isSubmitting = true,
                errorMessage = null,
                infoMessage = null,
            )
            when (val res = repository.requestOtp(mobile)) {
                is SiteRepoResult.Success -> {
                    _loginUiState.value = _loginUiState.value.copy(
                        isSubmitting = false,
                        otpSent = true,
                        infoMessage = res.message ?: "کد تأیید پیامکی ارسال شد.",
                    )
                    startResendCountdown(res.data.resendWaitSec.coerceIn(15, 180))
                }
                is SiteRepoResult.Failure -> {
                    _loginUiState.value = _loginUiState.value.copy(
                        isSubmitting = false,
                        errorMessage = res.message,
                    )
                }
            }
        }
    }

    fun verifyOtp(onSuccess: () -> Unit) {
        val state = _loginUiState.value
        viewModelScope.launch {
            _loginUiState.value = state.copy(isSubmitting = true, errorMessage = null)
            when (val res = repository.verifyOtp(state.mobileInput, state.otpCodeInput)) {
                is SiteRepoResult.Success -> {
                    countdownJob?.cancel()
                    _accountState.value = res.data
                    // Clear sensitive in-memory input immediately
                    _loginUiState.value = SiteLoginUiState()
                    _uiFeedback.value = "خوش آمدید، ${res.data.profile.displayName} ✨"
                    onSuccess()
                }
                is SiteRepoResult.Failure -> {
                    _loginUiState.value = _loginUiState.value.copy(
                        isSubmitting = false,
                        errorMessage = res.message,
                    )
                }
            }
        }
    }

    fun loginWithPassword(onSuccess: () -> Unit) {
        val state = _loginUiState.value
        viewModelScope.launch {
            _loginUiState.value = state.copy(isSubmitting = true, errorMessage = null)
            when (val res = repository.loginWithPassword(state.identifierInput, state.passwordInput)) {
                is SiteRepoResult.Success -> {
                    _accountState.value = res.data
                    // Clear password from memory immediately
                    _loginUiState.value = SiteLoginUiState()
                    _uiFeedback.value = "ورود به حساب کاربری گلیور با موفقیت انجام شد ✨"
                    onSuccess()
                }
                is SiteRepoResult.Failure -> {
                    _loginUiState.value = _loginUiState.value.copy(
                        isSubmitting = false,
                        errorMessage = res.message,
                    )
                }
            }
        }
    }

    fun syncAccount() {
        val current = _accountState.value
        viewModelScope.launch {
            if (current is SiteAccountState.Authenticated) {
                _accountState.value = current.copy(isSyncing = true, syncErrorMessage = null)
            }
            when (val res = repository.syncAccount()) {
                is SiteRepoResult.Success -> {
                    _accountState.value = res.data
                    res.message?.let { _uiFeedback.value = it }
                }
                is SiteRepoResult.Failure -> {
                    if (res.requiresReauth) {
                        _accountState.value = SiteAccountState.SignedOut(
                            bridgeStatus = repository.checkBridgeStatus(),
                            lastInfoMessage = res.message,
                        )
                    } else if (current is SiteAccountState.Authenticated) {
                        _accountState.value = current.copy(
                            isSyncing = false,
                            syncErrorMessage = res.message,
                        )
                    }
                    _uiFeedback.value = res.message
                }
            }
        }
    }

    fun syncAfterWebPortalInteraction() {
        viewModelScope.launch {
            val synced = repository.syncFromWebViewPortalIfLoggedIn()
            if (synced != null) {
                _accountState.value = synced
                _uiFeedback.value = "نشست حساب کاربری سایت گلیور همگام‌سازی شد ✨"
            }
        }
    }

    fun updateProfile(
        firstName: String,
        lastName: String,
        displayName: String,
        email: String,
        onComplete: (Boolean, String) -> Unit,
    ) {
        if (!GeliYorAccountRepository.isValidEmail(email)) {
            onComplete(false, "فرمت ایمیل واردشده صحیح نیست.")
            return
        }
        viewModelScope.launch {
            when (val res = repository.updateProfile(firstName, lastName, displayName, email)) {
                is SiteRepoResult.Success -> {
                    val cur = _accountState.value
                    if (cur is SiteAccountState.Authenticated) {
                        _accountState.value = cur.copy(profile = res.data)
                    }
                    val msg = res.message ?: "اطلاعات پروفایل به‌روزرسانی شد."
                    _uiFeedback.value = msg
                    onComplete(true, msg)
                }
                is SiteRepoResult.Failure -> {
                    onComplete(false, res.message)
                }
            }
        }
    }

    fun toggleFavoriteCourse(courseId: String) {
        val current = _accountState.value as? SiteAccountState.Authenticated ?: return
        viewModelScope.launch {
            val updatedFavs = repository.toggleFavoriteCourse(courseId)
            _accountState.value = current.copy(
                courses = current.courses.map { it.copy(isFavorite = it.courseId in updatedFavs) }
            )
        }
    }

    fun prepareWebLaunch(
        url: String,
        title: String,
        courseId: String = "",
        onReady: (WebViewLaunchRequest) -> Unit,
    ) {
        viewModelScope.launch {
            if (courseId.isNotBlank() && url.startsWith("https://")) {
                val rec = repository.recordLastViewedCourse(courseId, title, url)
                val cur = _accountState.value
                if (rec != null && cur is SiteAccountState.Authenticated) {
                    _accountState.value = cur.copy(lastViewedCourse = rec)
                }
            }
            val req = repository.prepareWebViewLaunch(url, title)
            onReady(req)
        }
    }

    fun logout(allDevices: Boolean = false) {
        viewModelScope.launch {
            countdownJob?.cancel()
            _loginUiState.value = SiteLoginUiState()
            val signedOut = repository.logout(allDevices = allDevices)
            _accountState.value = signedOut
            _uiFeedback.value = signedOut.lastInfoMessage ?: "از حساب کاربری خارج شدید."
        }
    }

    fun clearFeedback() {
        _uiFeedback.value = null
    }

    private fun startResendCountdown(seconds: Int) {
        countdownJob?.cancel()
        countdownJob = viewModelScope.launch {
            var remaining = seconds
            while (remaining > 0) {
                _loginUiState.value = _loginUiState.value.copy(resendSecondsRemaining = remaining)
                delay(1000L)
                remaining--
            }
            _loginUiState.value = _loginUiState.value.copy(resendSecondsRemaining = 0)
        }
    }

    companion object {
        fun create(context: Context): SiteAccountViewModel =
            SiteAccountViewModel(
                repository = GeliYorAccountRepository(context.applicationContext),
                appContext = context.applicationContext,
            )
    }
}
