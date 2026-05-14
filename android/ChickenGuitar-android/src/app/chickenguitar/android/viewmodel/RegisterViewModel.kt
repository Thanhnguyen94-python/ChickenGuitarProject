package app.chickenguitar.android.viewmodel

import android.app.Application
import android.provider.Settings
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import app.chickenguitar.android.repository.AuthRepository

sealed class RegisterUiEvent {
    data class ShowToast(val message: String) : RegisterUiEvent()
    object NavigateToLogin : RegisterUiEvent()
}

data class RegisterUiState(
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isPasswordVisible: Boolean = false,
    val isConfirmPasswordVisible: Boolean = false
)

class RegisterViewModel(application: Application) : AndroidViewModel(application) {

    private val authRepository = AuthRepository(getApplication())
    private val deviceId = Settings.Secure.getString(
        application.contentResolver,
        Settings.Secure.ANDROID_ID
    )
    private val deviceName = "${android.os.Build.MANUFACTURER} ${android.os.Build.MODEL}"

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    private val _event = MutableSharedFlow<RegisterUiEvent>()
    val event: SharedFlow<RegisterUiEvent> = _event.asSharedFlow()

    fun updateEmail(email: String) {
        _uiState.update { it.copy(email = email, errorMessage = null) }
    }

    fun updatePassword(password: String) {
        _uiState.update { it.copy(password = password, errorMessage = null) }
    }

    fun updateConfirmPassword(confirmPassword: String) {
        _uiState.update { it.copy(confirmPassword = confirmPassword, errorMessage = null) }
    }

    fun togglePasswordVisibility() {
        _uiState.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
    }

    fun toggleConfirmPasswordVisibility() {
        _uiState.update { it.copy(isConfirmPasswordVisible = !it.isConfirmPasswordVisible) }
    }

    fun register() {
        val state = _uiState.value
        when {
            state.email.isBlank() -> {
                _uiState.update { it.copy(errorMessage = "Vui lòng nhập email") }
                return
            }
            state.password.isBlank() -> {
                _uiState.update { it.copy(errorMessage = "Vui lòng nhập mật khẩu") }
                return
            }
            state.confirmPassword.isBlank() -> {
                _uiState.update { it.copy(errorMessage = "Vui lòng xác nhận mật khẩu") }
                return
            }
            state.password != state.confirmPassword -> {
                _uiState.update { it.copy(errorMessage = "Mật khẩu không khớp") }
                return
            }
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            // Kiểm tra thiết bị đã dùng trial chưa
            val deviceRegistered = authRepository.isDeviceRegisteredForTrial(deviceId)
            if (deviceRegistered) {
                _uiState.update { it.copy(isLoading = false, errorMessage = "Thiết bị này đã được đăng ký trước đó. Mỗi thiết bị chỉ đăng ký một lần.") }
                _event.emit(RegisterUiEvent.ShowToast("Mỗi thiết bị chỉ đăng ký dùng thử một lần"))
                return@launch
            }

            // Đăng ký Firebase
            val registerResult = authRepository.registerWithEmail(state.email, state.password)
            if (registerResult.isFailure) {
                val errorMsg = registerResult.exceptionOrNull()?.message ?: "Đăng ký thất bại"
                _uiState.update { it.copy(isLoading = false, errorMessage = errorMsg) }
                return@launch
            }

            // Gửi email xác thực
            val emailResult = authRepository.sendEmailVerification()
            if (emailResult.isFailure) {
                _uiState.update { it.copy(isLoading = false, errorMessage = "Không thể gửi email xác thực. Vui lòng thử lại.") }
                authRepository.signOut()
                return@launch
            }

            // Lưu user và device vào Firestore
            val saveResult = authRepository.saveUserAndDevice(state.email, deviceId, deviceName)
            if (saveResult.isFailure) {
                _uiState.update { it.copy(isLoading = false, errorMessage = "Lưu dữ liệu thất bại: ${saveResult.exceptionOrNull()?.message}") }
                authRepository.signOut()
                return@launch
            }

            // Thành công
            _uiState.update { it.copy(isLoading = false) }
            _event.emit(RegisterUiEvent.ShowToast("Đăng ký thành công! Vui lòng xác thực email để đăng nhập."))
            authRepository.signOut()
            _event.emit(RegisterUiEvent.NavigateToLogin)
        }
    }

    fun navigateToLogin() {
        viewModelScope.launch {
            _event.emit(RegisterUiEvent.NavigateToLogin)
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}