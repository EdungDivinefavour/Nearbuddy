package ca.edung.nearbuddy.features.home.profile

import android.Manifest
import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.Spinner
import android.widget.TextView
import androidx.appcompat.widget.SwitchCompat
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import ca.edung.nearbuddy.databinding.FragmentProfileBinding
import androidx.fragment.app.Fragment
import ca.edung.nearbuddy.R
import ca.edung.nearbuddy.constants.Country
import ca.edung.nearbuddy.constants.Presence
import ca.edung.nearbuddy.constants.Status
import ca.edung.nearbuddy.features.landing.LandingActivity
import ca.edung.nearbuddy.models.User
import ca.edung.nearbuddy.utils.ValidationUtils
import com.bumptech.glide.Glide
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.launch
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ProfileFragment : Fragment() {
    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ProfileViewModel by viewModels()
    private var currentUser: User? = null

    private val imagePickerLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val imageUri: Uri? = result.data?.data
            when {
                imageUri != null -> uploadProfilePhoto(imageUri)
                else -> {
                    val uri = cameraImageUri
                    if (uri != null) {
                        uploadProfilePhoto(uri)
                    }
                }
            }
        }
    }

    private val cameraPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            launchCamera()
        } else {
            Toast.makeText(requireContext(), getString(R.string.permission_camera_required), Toast.LENGTH_SHORT).show()
        }
    }

    private var cameraImageUri: Uri? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.presenceToggle.setOnCheckedChangeListener { _, isChecked ->
            binding.presenceToggleLabel.text = if (isChecked) getString(R.string.online) else getString(R.string.offline)
        }

        setupCountrySpinner()
        setupStatusSpinner()
        observeViewModel()

        binding.saveButton.setOnClickListener {
            saveProfile()
        }

        binding.logoutButton.setOnClickListener {
            lifecycleScope.launch {
                try {
                    viewModel.logout()
                    val intent = Intent(requireContext(), LandingActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                    activity?.finish()
                } catch (e: Exception) {
                    Toast.makeText(requireContext(), getString(R.string.error_logging_out, e.message ?: getString(R.string.error_unknown)), Toast.LENGTH_SHORT).show()
                }
            }
        }

        binding.editPhotoButton.setOnClickListener {
            showImageSourceDialog()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private var previousState: ProfileUiState? = null
    
    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.uiState.collect { state ->
                        when (state) {
                            is ProfileUiState.Loading -> {}
                            is ProfileUiState.Success -> {
                                val wasSaving = previousState is ProfileUiState.Saving
                                val wasUploading = previousState is ProfileUiState.UploadingPhoto
                                
                                if (currentUser == null) {
                                    currentUser = state.user
                                    displayUser(state.user)
                                } else {
                                    currentUser = state.user
                                    displayUser(state.user)
                                    
                                    if (wasSaving) {
                                        Toast.makeText(requireContext(), getString(R.string.success_profile_updated), Toast.LENGTH_SHORT).show()
                                    } else if (wasUploading) {
                                        Toast.makeText(requireContext(), getString(R.string.success_profile_photo_updated), Toast.LENGTH_SHORT).show()
                                    }
                                }
                                
                                binding.saveProgressBar.visibility = View.GONE
                                binding.saveButton.text = getString(R.string.save)
                                binding.saveButton.isEnabled = true
                                binding.editPhotoButton.isEnabled = true
                            }
                            is ProfileUiState.Saving -> {
                                binding.saveButton.text = ""
                                binding.saveButton.isEnabled = false
                                binding.saveProgressBar.visibility = View.VISIBLE
                            }
                            is ProfileUiState.UploadingPhoto -> {
                                binding.editPhotoButton.isEnabled = false
                                binding.saveProgressBar.visibility = View.VISIBLE
                            }
                            is ProfileUiState.Error -> {
                                binding.saveProgressBar.visibility = View.GONE
                                binding.saveButton.text = getString(R.string.save)
                                binding.saveButton.isEnabled = true
                                binding.editPhotoButton.isEnabled = true
                                
                                when (state) {
                                    is ProfileUiState.Error.FailedToLoad -> {
                                        Toast.makeText(requireContext(), getString(R.string.error_loading_profile, getString(R.string.error_unknown)), Toast.LENGTH_SHORT).show()
                                    }
                                    is ProfileUiState.Error.FailedToUpdate -> {
                                        Toast.makeText(requireContext(), getString(R.string.error_updating_profile, state.message), Toast.LENGTH_SHORT).show()
                                    }
                                    is ProfileUiState.Error.FailedToUploadPhoto -> {
                                        Toast.makeText(requireContext(), getString(R.string.error_updating_profile, state.message), Toast.LENGTH_SHORT).show()
                                    }
                                }
                            }
                        }
                        previousState = state
                    }
                }
            }
        }
    }

    private fun setupCountrySpinner() {
        val allowedCountries = listOf(
            Country.NIGERIA,
            Country.CANADA,
            Country.GHANA,
            Country.INDIA
        )
        val countryNames = allowedCountries.map { it.value }
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, countryNames)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.countrySpinner.adapter = adapter
    }

    private fun setupStatusSpinner() {
        val statuses = Status.values().map { it.value }
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, statuses)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.statusSpinner.adapter = adapter
    }

    private fun displayUser(user: User) {
        binding.firstNameInput.setText(user.firstName)
        binding.lastNameInput.setText(user.lastName)
        binding.usernameInput.setText(user.userName ?: "")
        binding.preferUsernameCheckbox.isChecked = user.prefersToShowUserName

        val allowedCountries = listOf(Country.NIGERIA, Country.CANADA, Country.GHANA, Country.INDIA)
        val countryIndex = allowedCountries.indexOfFirst { it == user.country }
        if (countryIndex >= 0) {
            binding.countrySpinner.setSelection(countryIndex)
        }

        val statusIndex = Status.values().indexOfFirst { it == user.status }
        if (statusIndex >= 0) {
            binding.statusSpinner.setSelection(statusIndex)
        }

        binding.presenceToggle.isChecked = user.presence == Presence.ONLINE
        binding.presenceToggleLabel.text = if (user.presence == Presence.ONLINE) getString(R.string.online) else getString(R.string.offline)

        loadProfilePhoto(user.profilePhoto)
    }

    private fun loadProfilePhoto(photoUrl: String?) {
        if (!photoUrl.isNullOrEmpty()) {
            Glide.with(this)
                .load(photoUrl)
                .placeholder(R.drawable.baseline_account_circle_24)
                .circleCrop()
                .into(binding.profilePhoto)
        } else {
            binding.profilePhoto.setImageResource(R.drawable.baseline_account_circle_24)
        }
    }

    private fun saveProfile() {
        val user = currentUser ?: return

        val firstName = binding.firstNameInput.text.toString().trim()
        val lastName = binding.lastNameInput.text.toString().trim()
        val username = binding.usernameInput.text.toString().trim()
        val prefersUsername = binding.preferUsernameCheckbox.isChecked
        val allowedCountries = listOf(Country.NIGERIA, Country.CANADA, Country.GHANA, Country.INDIA)
        val selectedCountry = allowedCountries[binding.countrySpinner.selectedItemPosition]
        val selectedStatus = Status.entries[binding.statusSpinner.selectedItemPosition]
        val presence = if (binding.presenceToggle.isChecked) Presence.ONLINE else Presence.OFFLINE

        val validation = viewModel.validateProfileInputs(firstName, lastName)
        if (validation is ValidationUtils.ValidationResult.Error) {
            when {
                !ValidationUtils.isValidName(firstName) -> binding.firstNameInput.error = validation.message
                !ValidationUtils.isValidName(lastName) -> binding.lastNameInput.error = validation.message
                else -> binding.firstNameInput.error = validation.message
            }
            return
        }

        binding.firstNameInput.error = null
        binding.lastNameInput.error = null

        viewModel.updateProfile(
            currentUser = user,
            firstName = firstName,
            lastName = lastName,
            username = username,
            prefersUsername = prefersUsername,
            country = selectedCountry,
            status = selectedStatus,
            presence = presence
        )
    }

    private fun showImageSourceDialog() {
        val options = arrayOf(getString(R.string.camera), getString(R.string.gallery))
        AlertDialog.Builder(requireContext())
            .setTitle(getString(R.string.select_image_source))
            .setItems(options) { _, which ->
                when (which) {
                    0 -> openCamera()
                    1 -> openGallery()
                }
            }
            .show()
    }

    private fun openCamera() {
        val context = context ?: return
        val permission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.CAMERA
        } else {
            Manifest.permission.CAMERA
        }
        
        when {
            ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED -> {
                launchCamera()
            }
            else -> {
                cameraPermissionLauncher.launch(permission)
            }
        }
    }

    private fun launchCamera() {
        val photoFile = java.io.File(requireContext().cacheDir, "profile_photo_${System.currentTimeMillis()}.jpg")
        cameraImageUri = FileProvider.getUriForFile(
            requireContext(),
            "${requireContext().packageName}.fileprovider",
            photoFile
        )
        
        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE).apply {
            putExtra(MediaStore.EXTRA_OUTPUT, cameraImageUri)
            addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
        }
        
        imagePickerLauncher.launch(intent)
    }

    private fun openGallery() {
        val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        imagePickerLauncher.launch(intent)
    }

    private fun uploadProfilePhoto(imageUri: Uri) {
        val user = currentUser ?: return
        viewModel.uploadProfilePhoto(imageUri, user)
    }
}


