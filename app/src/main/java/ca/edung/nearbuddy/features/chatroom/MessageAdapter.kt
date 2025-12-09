package ca.edung.nearbuddy.features.chatroom

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import ca.edung.nearbuddy.databinding.ItemMessageReceivedBinding
import ca.edung.nearbuddy.databinding.ItemMessageSentBinding
import ca.edung.nearbuddy.models.ChatMessage

class MessageAdapter(
    private val messages: List<ChatMessage>,
    private val currentUserId: String
) : RecyclerView.Adapter<MessageAdapter.ViewHolder>() {

    override fun getItemViewType(position: Int): Int {
        return if (messages[position].senderId == currentUserId) 1 else 0
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return if (viewType == 1) {
            val binding = ItemMessageSentBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            ViewHolder.Sent(binding)
        } else {
            val binding = ItemMessageReceivedBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            ViewHolder.Received(binding)
        }
    }

    override fun getItemCount() = messages.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val message = messages[position]
        val timeFormat = java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault())
        val timeString = timeFormat.format(java.util.Date(message.timestamp))
        
        when (holder) {
            is ViewHolder.Sent -> {
                holder.binding.txtMessage.text = message.text
                holder.binding.txtTimestamp.text = timeString
            }
            is ViewHolder.Received -> {
                holder.binding.txtMessage.text = message.text
                holder.binding.txtTimestamp.text = timeString
            }
        }
    }

    sealed class ViewHolder(binding: ViewGroup) : RecyclerView.ViewHolder(binding) {
        class Sent(val binding: ItemMessageSentBinding) : ViewHolder(binding.root)
        class Received(val binding: ItemMessageReceivedBinding) : ViewHolder(binding.root)
    }
}
