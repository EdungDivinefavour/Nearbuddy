package ca.edung.nearbuddy.features.forgotpassword

import android.os.Bundle
import android.text.InputType
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import ca.edung.nearbuddy.R
import ca.edung.nearbuddy.databinding.ActivityForgotPasswordBinding
import ca.edung.nearbuddy.utils.ValidationUtils
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class ForgotPasswordActivity : AppCompatActivity() {
    private val viewModel: ForgotPasswordViewModel by viewModels()
    private lateinit var binding: ActivityForgotPasswordBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityForgotPasswordBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.emailInputField.inputLabel.visibility = View.GONE
        binding.emailInputField.inputEditText.hint = getString(R.string.enter_your_email_address)
        binding.emailInputField.inputEditText.inputType =
            InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS

        binding.sendButton.setOnClickListener {
            val email = binding.emailInputField.inputEditText.text.toString().trim()
            if (email.isEmpty()) {
                binding.emailInputField.inputEditText.error =
                    getString(R.string.validation_email_required)
                return@setOnClickListener
            }
            if (!ValidationUtils.isValidEmail(email)) {
                binding.emailInputField.inputEditText.error =
                    getString(R.string.validation_email_invalid)
                return@setOnClickListener
            }

            viewModel.sendPasswordResetEmail(email)
        }

        observeViewModel()
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    when (state) {
                        is ForgotPasswordUiState.Idle -> {
                            binding.forgotProgressBar.visibility = View.GONE
                            binding.sendButton.text = getString(R.string.send)
                            binding.sendButton.isEnabled = true
                        }

                        is ForgotPasswordUiState.Loading -> {
                            binding.sendButton.text = ""
                            binding.sendButton.isEnabled = false
                            binding.forgotProgressBar.visibility = View.VISIBLE
                        }

                        is ForgotPasswordUiState.Success -> {
                            binding.forgotProgressBar.visibility = View.GONE
                            binding.sendButton.text = getString(R.string.send)
                            binding.sendButton.isEnabled = true
                            Toast.makeText(
                                this@ForgotPasswordActivity,
                                getString(
                                    R.string.success_password_reset_sent,
                                    binding.emailInputField.inputEditText.text.toString().trim()
                                ),
                                Toast.LENGTH_SHORT
                            ).show()
                        }

                        is ForgotPasswordUiState.Error.SendFailed -> {
                            binding.forgotProgressBar.visibility = View.GONE
                            binding.sendButton.text = getString(R.string.send)
                            binding.sendButton.isEnabled = true
                            Toast.makeText(
                                this@ForgotPasswordActivity,
                                getString(R.string.error_login, state.message),
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                }
            }
        }
    }
}