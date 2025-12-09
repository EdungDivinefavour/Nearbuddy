package ca.edung.nearbuddy.features.register

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.EditText
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import ca.edung.nearbuddy.R
import ca.edung.nearbuddy.features.login.LoginActivity

import android.widget.Button
import android.widget.ProgressBar
import android.widget.Toast
import androidx.activity.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import ca.edung.nearbuddy.databinding.ActivityRegisterBinding
import ca.edung.nearbuddy.utils.ValidationUtils
import ca.edung.nearbuddy.features.home.HomeActivity
import dagger.hilt.android.AndroidEntryPoint
import android.text.InputType
import kotlinx.coroutines.launch

@AndroidEntryPoint
class RegisterActivity : AppCompatActivity() {
    private val viewModel: RegisterViewModel by viewModels()
    private lateinit var binding: ActivityRegisterBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.firstNameInputField.inputLabel.text = getString(R.string.first_name)
        binding.firstNameInputField.inputEditText.hint = getString(R.string.enter_your_firstname)
        binding.firstNameInputField.inputEditText.inputType = InputType.TYPE_CLASS_TEXT

        binding.lastNameInputField.inputLabel.text = getString(R.string.last_name)
        binding.lastNameInputField.inputEditText.hint = getString(R.string.enter_your_lastname)
        
        binding.emailInputField.inputLabel.text = getString(R.string.email)
        binding.emailInputField.inputEditText.hint = getString(R.string.enter_your_email_address)
        
        binding.passwordInputField.inputLabel.text = getString(R.string.password)
        binding.passwordInputField.inputEditText.hint = getString(R.string.enter_your_password)

        binding.lastNameInputField.inputEditText.inputType = InputType.TYPE_CLASS_TEXT
        binding.emailInputField.inputEditText.inputType = InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
        binding.passwordInputField.inputEditText.inputType = InputType.TYPE_TEXT_VARIATION_PASSWORD or InputType.TYPE_CLASS_TEXT

        binding.registerButton.setOnClickListener {
            val firstName = binding.firstNameInputField.inputEditText.text.toString().trim()
            val lastName = binding.lastNameInputField.inputEditText.text.toString().trim()
            val email = binding.emailInputField.inputEditText.text.toString().trim()
            val password = binding.passwordInputField.inputEditText.text.toString()

            viewModel.register(firstName, lastName, email, password, 0.0, 0.0)
        }

        binding.registerLoginRedirectTV.setOnClickListener {
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
        }

        observeViewModel()
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    when (state) {
                        is RegisterUiState.Idle -> {
                            binding.registerProgressBar.visibility = View.GONE
                            binding.registerButton.text = getString(R.string.register)
                            binding.registerButton.isEnabled = true
                            binding.firstNameInputField.inputEditText.error = null
                            binding.lastNameInputField.inputEditText.error = null
                            binding.emailInputField.inputEditText.error = null
                            binding.passwordInputField.inputEditText.error = null
                        }
                        is RegisterUiState.Loading -> {
                            binding.registerButton.text = ""
                            binding.registerButton.isEnabled = false
                            binding.registerProgressBar.visibility = View.VISIBLE
                        }
                        is RegisterUiState.Success -> {
                            startActivity(Intent(this@RegisterActivity, HomeActivity::class.java))
                            finish()
                        }
                        is RegisterUiState.Error.ValidationError -> {
                            binding.registerProgressBar.visibility = View.GONE
                            binding.registerButton.text = getString(R.string.register)
                            binding.registerButton.isEnabled = true
                            binding.firstNameInputField.inputEditText.error = state.firstNameError
                            binding.lastNameInputField.inputEditText.error = state.lastNameError
                            binding.emailInputField.inputEditText.error = state.emailError
                            binding.passwordInputField.inputEditText.error = state.passwordError
                        }
                        is RegisterUiState.Error.RegistrationFailed -> {
                            binding.registerProgressBar.visibility = View.GONE
                            binding.registerButton.text = getString(R.string.register)
                            binding.registerButton.isEnabled = true
                            Toast.makeText(this@RegisterActivity, getString(R.string.error_registration, state.message), Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
        }
    }
}