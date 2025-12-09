package ca.edung.nearbuddy.features.login

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import ca.edung.nearbuddy.R
import ca.edung.nearbuddy.features.forgotpassword.ForgotPasswordActivity
import ca.edung.nearbuddy.features.home.HomeActivity
import androidx.activity.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import ca.edung.nearbuddy.databinding.ActivityLoginBinding
import ca.edung.nearbuddy.utils.ValidationUtils
import dagger.hilt.android.AndroidEntryPoint
import android.text.InputType
import kotlinx.coroutines.launch

@AndroidEntryPoint
class LoginActivity : AppCompatActivity() {
    private val viewModel: LoginViewModel by viewModels()
    private lateinit var binding: ActivityLoginBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.emailInputField.inputLabel.text = getString(R.string.email)
        binding.emailInputField.inputEditText.hint = getString(R.string.enter_your_email_address)
        binding.passwordInputField.inputLabel.text = getString(R.string.password)
        binding.emailInputField.inputEditText.inputType = InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
        binding.passwordInputField.inputEditText.hint = getString(R.string.enter_your_password)
        binding.passwordInputField.inputEditText.inputType = InputType.TYPE_TEXT_VARIATION_PASSWORD or InputType.TYPE_CLASS_TEXT

        binding.loginButton.setOnClickListener {
            val email = binding.emailInputField.inputEditText.text.toString().trim()
            val password = binding.passwordInputField.inputEditText.text.toString()

            viewModel.login(email, password)
        }

        binding.loginForgotPasswordRedirectTV.setOnClickListener {
            val intent = Intent(this, ForgotPasswordActivity::class.java)
            startActivity(intent)
        }

        observeViewModel()
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    when (state) {
                        is LoginUiState.Idle -> {
                            binding.loginProgressBar.visibility = View.GONE
                            binding.loginButton.text = getString(R.string.login)
                            binding.loginButton.isEnabled = true
                            binding.emailInputField.inputEditText.error = null
                            binding.passwordInputField.inputEditText.error = null
                        }
                        is LoginUiState.Loading -> {
                            binding.loginButton.text = ""
                            binding.loginButton.isEnabled = false
                            binding.loginProgressBar.visibility = View.VISIBLE
                        }
                        is LoginUiState.Success -> {
                            startActivity(Intent(this@LoginActivity, HomeActivity::class.java))
                            finish()
                        }
                        is LoginUiState.Error.ValidationError -> {
                            binding.loginProgressBar.visibility = View.GONE
                            binding.loginButton.text = getString(R.string.login)
                            binding.loginButton.isEnabled = true
                            binding.emailInputField.inputEditText.error = state.emailError
                            binding.passwordInputField.inputEditText.error = state.passwordError
                        }
                        is LoginUiState.Error.LoginFailed -> {
                            binding.loginProgressBar.visibility = View.GONE
                            binding.loginButton.text = getString(R.string.login)
                            binding.loginButton.isEnabled = true
                            Toast.makeText(this@LoginActivity, getString(R.string.error_login, state.message), Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
        }
    }
}