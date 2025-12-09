package ca.edung.nearbuddy.features.chatroom

import android.graphics.Color
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText
import android.widget.ImageButton
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import ca.edung.nearbuddy.R
import ca.edung.nearbuddy.models.ChatMessage
import ca.edung.nearbuddy.models.User
import ca.edung.nearbuddy.services.ChatService
import ca.edung.nearbuddy.services.UserService
import ca.edung.nearbuddy.repositories.IAuthRepository

import ca.edung.nearbuddy.databinding.ActivityChatRoomBinding
import androidx.activity.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.launch
import dagger.hilt.android.AndroidEntryPoint
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.core.graphics.drawable.toDrawable

@AndroidEntryPoint
class ChatRoomActivity : AppCompatActivity() {
    private lateinit var binding: ActivityChatRoomBinding
    private lateinit var adapter: MessageAdapter
    private val viewModel: ChatRoomViewModel by viewModels()

    private val messages = mutableListOf<ChatMessage>()

    private lateinit var chatId: String
    private lateinit var otherUserId: String
    private val senderId by lazy { viewModel.getCurrentUserId() ?: "" }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityChatRoomBinding.inflate(layoutInflater)
        setContentView(binding.root)

        chatId = intent.getStringExtra("chatId") ?: ""
        otherUserId = intent.getStringExtra("otherUserId") ?: ""

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowHomeEnabled(true)
        supportActionBar?.elevation = 0f
        supportActionBar?.setBackgroundDrawable(Color.WHITE.toDrawable())

        val otherUser = intent.getParcelableExtra<User>("otherUser")
        viewModel.getOtherUser(otherUserId, otherUser)
        observeViewModel()

        binding.recyclerViewMessages.layoutManager = LinearLayoutManager(this)
        adapter = MessageAdapter(messages, senderId)
        binding.recyclerViewMessages.adapter = adapter

        binding.editMessage.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                val hasText = s?.toString()?.trim()?.isNotEmpty() == true
                val color = if (hasText) {
                    ContextCompat.getColor(this@ChatRoomActivity, R.color.colorPrimary)
                } else {
                    ContextCompat.getColor(this@ChatRoomActivity, android.R.color.darker_gray)
                }
                binding.btnSend.setColorFilter(color)
            }
        })
        binding.btnSend.setColorFilter(ContextCompat.getColor(this, android.R.color.darker_gray))

        listenForMessages()

        binding.btnSend.setOnClickListener {
            val text = binding.editMessage.text.toString().trim()
            if (text.isNotEmpty()) {
                viewModel.sendMessage(otherUserId, text)
                binding.editMessage.text.clear()
            }
        }
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.uiState.collect { state ->
                        when (state) {
                            is ChatRoomUiState.Loading -> {}
                            is ChatRoomUiState.Success -> {
                                state.otherUser?.let { user ->
                                    viewModel.getDisplayName(user)?.let { displayName ->
                                        supportActionBar?.title = displayName
                                    }
                                }
                            }
                            is ChatRoomUiState.Error -> {
                                when (state) {
                                    is ChatRoomUiState.Error.FailedToSendMessage -> {
                                        Toast.makeText(this@ChatRoomActivity, getString(R.string.error_sending_message), Toast.LENGTH_SHORT).show()
                                    }
                                    else -> {}
                                }
                            }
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

    private fun listenForMessages() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.getMessagesFlow(chatId).collect { newMessages ->
                    messages.clear()
                    messages.addAll(newMessages)
                    adapter.notifyDataSetChanged()
                    if (messages.isNotEmpty()) {
                        binding.recyclerViewMessages.scrollToPosition(messages.size - 1)
                    }
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
    }
}
