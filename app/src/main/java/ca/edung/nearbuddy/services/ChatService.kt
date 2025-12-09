package ca.edung.nearbuddy.services

import ca.edung.nearbuddy.exceptions.UserNotLoggedInException
import ca.edung.nearbuddy.models.ChatMessage
import ca.edung.nearbuddy.models.ChatRoom
import ca.edung.nearbuddy.repositories.IAuthRepository
import ca.edung.nearbuddy.repositories.IChatRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject


interface IChatService {
    suspend fun sendMessage(receiverId: String, messageText: String): ChatMessage
    fun getMessagesFlow(chatId: String): Flow<List<ChatMessage>>
    fun getChatRoomsFlow(userId: String): Flow<List<ChatRoom>>
    fun getChatId(userId1: String, userId2: String): String
    suspend fun chatExists(userId1: String, userId2: String): Boolean
}

class ChatService @Inject constructor(
    private val chatRepository: IChatRepository,
    private val authRepository: IAuthRepository
) : IChatService {

    override fun getChatId(userId1: String, userId2: String): String {
        return if (userId1 < userId2) "${userId1}_${userId2}" else "${userId2}_${userId1}"
    }

    override suspend fun sendMessage(receiverId: String, messageText: String): ChatMessage {
        val currentUser = authRepository.getCurrentUser()
            ?: throw UserNotLoggedInException()
        
        val senderId = currentUser.id
        val chatId = getChatId(senderId, receiverId)
        val messageId = chatRepository.generateNewMessageId(chatId)
        
        val timestamp = System.currentTimeMillis()
        val message = ChatMessage(
            id = messageId,
            chatId = chatId,
            senderId = senderId,
            receiverId = receiverId,
            text = messageText,
            timestamp = timestamp
        )
        
        val participants = listOf(senderId, receiverId)
        val chatData = mapOf(
            "participants" to participants,
            "lastMessage" to messageText,
            "lastMessageTimestamp" to timestamp
        )
        
        chatRepository.sendMessage(chatId, chatData, messageId, message.toMap())
        return message
    }

    override fun getMessagesFlow(chatId: String): Flow<List<ChatMessage>> {
        return chatRepository.getMessagesFlow(chatId)
    }

    override fun getChatRoomsFlow(userId: String): Flow<List<ChatRoom>> {
        return chatRepository.getChatRoomsFlow(userId)
    }

    override suspend fun chatExists(userId1: String, userId2: String): Boolean {
        val chatId = getChatId(userId1, userId2)
        return chatRepository.chatExists(chatId)
    }
}
