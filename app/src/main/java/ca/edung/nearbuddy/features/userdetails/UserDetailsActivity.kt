package ca.edung.nearbuddy.features.userdetails

import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.util.TypedValue
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import ca.edung.nearbuddy.R
import ca.edung.nearbuddy.databinding.ActivityUserDetailsBinding
import ca.edung.nearbuddy.features.chatroom.ChatRoomActivity
import ca.edung.nearbuddy.models.User
import ca.edung.nearbuddy.utils.ImageUtils
import com.bumptech.glide.Glide
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class UserDetailsActivity : AppCompatActivity() {
    private lateinit var binding: ActivityUserDetailsBinding
    private lateinit var user: User
    private val viewModel: UserDetailsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityUserDetailsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        user = intent.getParcelableExtra("user") ?: return

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowHomeEnabled(true)
        supportActionBar?.elevation = 0f
        supportActionBar?.title = ""
        supportActionBar?.setBackgroundDrawable(ColorDrawable(Color.WHITE))

        binding.rootLayout.post {
            val tv = TypedValue()
            if (theme.resolveAttribute(android.R.attr.actionBarSize, tv, true)) {
                val actionBarHeight = TypedValue.complexToDimensionPixelSize(tv.data, resources.displayMetrics)
                binding.rootLayout.setPadding(0, actionBarHeight, 0, binding.rootLayout.paddingBottom)
            }
        }

        setupStartChatButton()
        displayUserDetails(user)
        observeViewModel()
        checkChatExists()
    }

    override fun onResume() {
        super.onResume()
        checkChatExists()
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    state?.let {
                        when (it) {
                            is UserDetailsUiState.ChatExists -> {
                                binding.startChatButton.text = if (it.exists) {
                                    getString(R.string.chat_message_again)
                                } else {
                                    getString(R.string.chat_start_chat)
                                }
                            }
                            is UserDetailsUiState.Error -> {}
                        }
                    }
                }
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }

    private fun setupStartChatButton() {
        binding.startChatButton.setOnClickListener {
            val currentUserId = viewModel.getCurrentUserId() ?: return@setOnClickListener
            val chatId = viewModel.getChatId(currentUserId, user.id)
            val intent = Intent(this, ChatRoomActivity::class.java)
            intent.putExtra("chatId", chatId)
            intent.putExtra("otherUserId", user.id)
            intent.putExtra("otherUser", user)
            startActivity(intent)
        }
    }

    private fun checkChatExists() {
        val currentUserId = viewModel.getCurrentUserId() ?: return
        viewModel.checkChatExists(currentUserId, user.id)
    }

    private fun displayUserDetails(user: User) {
        binding.nameText.text = user.displayName
        binding.usernameText.visibility = View.GONE

        binding.countryText.text = user.country?.value ?: getString(R.string.user_country_not_specified)
        binding.statusText.text = user.status.value
        binding.presenceText.text = user.presence.value

        if (!user.profilePhoto.isNullOrEmpty()) {
            Glide.with(this)
                .load(user.profilePhoto)
                .placeholder(R.drawable.baseline_account_circle_24)
                .circleCrop()
                .into(binding.profilePhoto)
        } else {
            binding.profilePhoto.setImageResource(R.drawable.baseline_account_circle_24)
        }

        binding.countryFlag.setImageBitmap(ImageUtils.getCountryBitmap(user.country, this))
    }
}
