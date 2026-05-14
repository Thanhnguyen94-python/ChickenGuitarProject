package app.chickenguitar.android.activity

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.launch
import androidx.core.widget.addTextChangedListener
import app.chickenguitar.android.databinding.ActivityRegisterBinding
import app.chickenguitar.android.viewmodel.RegisterViewModel
import app.chickenguitar.android.viewmodel.RegisterUiEvent

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private val viewModel: RegisterViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupUI()
        observeState()
        observeEvents()
    }

    private fun setupUI() {
        binding.emailRegisterEditText.setText(viewModel.uiState.value.email)
        binding.passwordRegisterEditText.setText(viewModel.uiState.value.password)
        binding.confirmPasswordEditText.setText(viewModel.uiState.value.confirmPassword)

        binding.emailRegisterEditText.addTextChangedListener { text ->
            viewModel.updateEmail(text?.toString() ?: "")
        }
        binding.passwordRegisterEditText.addTextChangedListener { text ->
            viewModel.updatePassword(text?.toString() ?: "")
        }
        binding.confirmPasswordEditText.addTextChangedListener { text ->
            viewModel.updateConfirmPassword(text?.toString() ?: "")
        }

        binding.registerButton.setOnClickListener {
            viewModel.register()
        }

        binding.backToLoginTextView.setOnClickListener {
            viewModel.navigateToLogin()
        }
    }

    private fun observeState() {
        lifecycleScope.launch {
            repeatOnLifecycle(androidx.lifecycle.Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    binding.registerProgressBar.visibility = if (state.isLoading) View.VISIBLE else View.GONE
                    binding.registerButton.isEnabled = !state.isLoading

                    if (state.errorMessage != null) {
                        binding.statusRegisterTextView.text = state.errorMessage
                        binding.statusRegisterTextView.visibility = View.VISIBLE
                    } else {
                        binding.statusRegisterTextView.visibility = View.GONE
                    }
                }
            }
        }
    }

    private fun observeEvents() {
        lifecycleScope.launch {
            repeatOnLifecycle(androidx.lifecycle.Lifecycle.State.STARTED) {
                viewModel.event.collect { event ->
                    when (event) {
                        is RegisterUiEvent.ShowToast -> Toast.makeText(this@RegisterActivity, event.message, Toast.LENGTH_LONG).show()
                        RegisterUiEvent.NavigateToLogin -> finish()
                    }
                }
            }
        }
    }
}
