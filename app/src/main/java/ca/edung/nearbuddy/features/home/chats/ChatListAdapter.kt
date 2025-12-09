package ca.edung.nearbuddy.features.home.chats

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import ca.edung.nearbuddy.databinding.ItemChatRoomBinding
import ca.edung.nearbuddy.R
import ca.edung.nearbuddy.models.ChatRoom
import java.text.DateFormat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

class ChatListAdapter(
    private val chatRooms: List<ChatRoom>,
    private val getUserDisplayName: suspend (String) -> String?,
    private val onClick: (ChatRoom) -> Unit,
    private val coroutineScope: CoroutineScope
) : RecyclerView.Adapter<ChatListAdapter.ViewHolder>() {

    private val userCache = mutableMapOf<String, String>()

    class ViewHolder(val binding: ItemChatRoomBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemChatRoomBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun getItemCount() = chatRooms.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val room = chatRooms[position]
        
        holder.binding.txtLastMessage.text = if (room.lastMessage.isNotEmpty()) {
            room.lastMessage
        } else {
            holder.binding.root.context.getString(R.string.chat_no_messages_yet)
        }
        holder.binding.txtTime.text = if (room.lastMessageTimestamp > 0) {
            DateFormat.getTimeInstance().format(java.util.Date(room.lastMessageTimestamp))
        } else {
            ""
        }
        
        if (userCache.containsKey(room.otherUserId)) {
            holder.binding.txtUserName.text = userCache[room.otherUserId]
        } else {
            holder.binding.txtUserName.text = room.otherUserId
            coroutineScope.launch {
                val displayName = getUserDisplayName(room.otherUserId)
                if (displayName != null) {
                    userCache[room.otherUserId] = displayName
                    if (holder.bindingAdapterPosition != RecyclerView.NO_POSITION && 
                        holder.bindingAdapterPosition < chatRooms.size &&
                        chatRooms[holder.bindingAdapterPosition].otherUserId == room.otherUserId) {
                        holder.binding.txtUserName.text = displayName
                    }
                }
            }
        }
        
        holder.binding.root.setOnClickListener { onClick(room) }
    }
}
