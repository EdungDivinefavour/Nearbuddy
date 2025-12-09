package ca.edung.nearbuddy.features.home.chats

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import ca.edung.nearbuddy.databinding.FragmentChatListBinding
import androidx.recyclerview.widget.LinearLayoutManager
import ca.edung.nearbuddy.R
import ca.edung.nearbuddy.features.chatroom.ChatRoomActivity
import ca.edung.nearbuddy.models.ChatRoom
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.launch
import dagger.hilt.android.AndroidEntryPoint
import android.widget.Toast

@AndroidEntryPoint
class ChatListFragment : Fragment() {
    private var _binding: FragmentChatListBinding? = null
    private val binding get() = _binding!!
    private lateinit var adapter: ChatListAdapter
    
    private val viewModel: ChatListViewModel by viewModels()
    private val chatRooms = mutableListOf<ChatRoom>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentChatListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.recyclerViewChatList.layoutManager = LinearLayoutManager(requireContext())

        adapter = ChatListAdapter(chatRooms, viewModel::getUserDisplayName, { chatRoom ->
            val intent = Intent(requireContext(), ChatRoomActivity::class.java)
            intent.putExtra("chatId", chatRoom.chatId)
            intent.putExtra("otherUserId", chatRoom.otherUserId)
            startActivity(intent)
        }, viewLifecycleOwner.lifecycleScope)
        binding.recyclerViewChatList.adapter = adapter

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    when (state) {
                        is ChatListUiState.Loading -> {}
                        is ChatListUiState.Success -> {
                            chatRooms.clear()
                            chatRooms.addAll(state.chatRooms)
                            adapter.notifyDataSetChanged()

                            if (state.chatRooms.isEmpty()) {
                                binding.recyclerViewChatList.visibility = View.GONE
                                binding.emptyStateText.visibility = View.VISIBLE
                            } else {
                                binding.recyclerViewChatList.visibility = View.VISIBLE
                                binding.emptyStateText.visibility = View.GONE
                            }
                        }
                        is ChatListUiState.Error -> {
                            val errorMessage = when (state) {
                                is ChatListUiState.Error.UserNotLoggedIn -> getString(R.string.error_user_not_logged_in)
                                is ChatListUiState.Error.FailedToLoad -> getString(R.string.error_failed_to_load_chats)
                                is ChatListUiState.Error.Unknown -> state.message ?: getString(R.string.error_unknown)
                            }
                            Toast.makeText(requireContext(), errorMessage, Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
