package app.chickenguitar.android.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import app.chickenguitar.android.repository.AuthRepository

sealed class LoginUiEvent {
    data class ShowToast(val message: String) : LoginUiEvent()
    object NavigateToMain : LoginUiEvent()
    object NavigateToRegister : LoginUiEvent()
}

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isPasswordVisible: Boolean = false
)

class LoginViewModel(application: Application) : AndroidViewModel(application) {

    private val authRepository = AuthRepository(getApplication())

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    private val _event = MutableSharedFlow<LoginUiEvent>()
    val event: SharedFlow<LoginUiEvent> = _event.asSharedFlow()

    fun updateEmail(email: String) {
        _uiState.update { it.copy(email = email, errorMessage = null) }
    }

    fun updatePassword(password: String) {
        _uiState.update { it.copy(password = password, errorMessage = null) }
    }

    fun togglePasswordVisibility() {
        _uiState.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
    }

    fun loginWithEmail() {
        val state = _uiState.value
        if (state.email.isBlank() || state.password.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Vui lòng nhập email và mật khẩu") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = authRepository.signInWithEmail(state.email, state.password)
            _uiState.update { it.copy(isLoading = false) }

            result.onSuccess { user ->
                if (user.isEmailVerified) {
                    _event.emit(LoginUiEvent.NavigateToMain)
                } else {
                    _event.emit(LoginUiEvent.ShowToast("Vui lòng xác thực email trước khi đăng nhập"))
                    authRepository.signOut()
                }
            }.onFailure { exception ->
                val errorMsg = when (exception.message) {
                    "The email address is badly formatted." -> "Email không hợp lệ"
                    "There is no user record corresponding to this identifier." -> "Email chưa được đăng ký"
                    "The password is invalid or the user does not have a password." -> "Sai mật khẩu"
                    else -> exception.message ?: "Đăng nhập thất bại"
                }
                _uiState.update { it.copy(errorMessage = errorMsg) }
            }
        }
    }

    fun handleGoogleSignInIntent(data: android.content.Intent?) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val task = com.google.android.gms.auth.api.signin.GoogleSignIn.getSignedInAccountFromIntent(data)
                val account = task.getResult(com.google.android.gms.common.api.ApiException::class.java)
                val idToken = account.idToken
                if (idToken != null) {
                    val result = authRepository.signInWithGoogle(idToken)
                    _uiState.update { it.copy(isLoading = false) }
                    result.onSuccess { user ->
                        // Ensure user document and device info exist for Google sign-in users as well.
                        try {
                            val deviceId = android.provider.Settings.Secure.getString(
                                getApplication<android.app.Application>().contentResolver,
                                android.provider.Settings.Secure.ANDROID_ID
                            )
                            val deviceName = "${android.os.Build.MANUFACTURER} ${android.os.Build.MODEL}"
                            // Attempt to save/merge user document with device info. Ignore failure here.
                            authRepository.saveUserAndDevice(user.email ?: "", deviceId, deviceName)
                        } catch (_: Exception) {
                            // ignore
                        }
                        _event.emit(LoginUiEvent.NavigateToMain)
                    }.onFailure { e ->
                        _uiState.update { it.copy(errorMessage = e.message ?: "Google đăng nhập thất bại") }
                    }
                } else {
                    _uiState.update { it.copy(isLoading = false, errorMessage = "Không lấy được token từ Google") }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessage = e.message ?: "Google Sign-In failed") }
            }
        }
    }

    fun navigateToRegister() {
        viewModelScope.launch {
            _event.emit(LoginUiEvent.NavigateToRegister)
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
    fun getGoogleSignInIntent(): android.content.Intent {
        return authRepository.getGoogleSignInIntent()
    }

    /**
     * Yêu cầu gửi email đặt lại mật khẩu
     * // mục đích: xử lý logic forgot/reset password từ UI
     */
    fun requestPasswordReset(email: String) {
        if (email.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Vui lòng nhập email để đặt lại mật khẩu") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = authRepository.sendPasswordResetEmail(email)
            _uiState.update { it.copy(isLoading = false) }
            result.onSuccess {
                _event.emit(LoginUiEvent.ShowToast("Đã gửi email đặt lại mật khẩu. Vui lòng kiểm tra hộp thư."))
            }.onFailure { e ->
                _uiState.update { it.copy(errorMessage = e.message ?: "Gửi email đặt lại mật khẩu thất bại") }
            }
        }
    }
}