package ca.edung.nearbuddy.repositories

import ca.edung.nearbuddy.models.ChatMessage
import ca.edung.nearbuddy.models.ChatRoom
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import javax.inject.Inject
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

interface IChatRepository {
    suspend fun sendMessage(chatId: String, chatData: Map<String, Any>, messageId: String, messageData: Map<String, Any>)
    fun getMessagesFlow(chatId: String): Flow<List<ChatMessage>>
    fun getChatRoomsFlow(userId: String): Flow<List<ChatRoom>>
    suspend fun chatExists(chatId: String): Boolean
    fun generateNewMessageId(chatId: String): String
}



class ChatRepository @Inject constructor(
    private val firebaseAuth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) : IChatRepository {

    override fun generateNewMessageId(chatId: String): String {
        return firestore.collection("chats").document(chatId).collection("messages").document().id
    }

    override suspend fun sendMessage(chatId: String, chatData: Map<String, Any>, messageId: String, messageData: Map<String, Any>) {
        val chatRef = firestore.collection("chats").document(chatId)
        val messageRef = chatRef.collection("messages").document(messageId)

        // First update/create chat document, then create message
        chatRef.set(chatData, SetOptions.merge()).await()
        messageRef.set(messageData).await()
    }

    override fun getMessagesFlow(chatId: String): Flow<List<ChatMessage>> = callbackFlow {
        val registration = firestore.collection("chats")
            .document(chatId)
            .collection("messages")
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshots, e ->
                if (e != null) {
                    close(e)
                    return@addSnapshotListener
                }

                if (snapshots != null) {
                    val messages = snapshots.documents.mapNotNull { doc ->
                       doc.data?.let { ChatMessage.fromMap(it) }
                    }
                    trySend(messages)
                }
            }
        
        awaitClose { registration.remove() }
    }

    override fun getChatRoomsFlow(userId: String): Flow<List<ChatRoom>> = callbackFlow {
        val registration = firestore.collection("chats")
            .whereArrayContains("participants", userId)
            .addSnapshotListener { chatSnapshots, e ->
                if (e != null) {
                    close(e)
                    return@addSnapshotListener
                }

                if (chatSnapshots != null) {
                    val chatRooms = mutableListOf<ChatRoom>()
                    for (chatDoc in chatSnapshots.documents) {
                        val chatId = chatDoc.id
                        val participants = chatDoc.get("participants") as? List<*> ?: continue
                        val participantStrings = participants.mapNotNull { it?.toString() }
                        val otherUserId = participantStrings.firstOrNull { it != userId } ?: continue

                        val lastMessage = chatDoc.getString("lastMessage") ?: ""
                        val lastMessageTimestamp = (chatDoc.get("lastMessageTimestamp") as? Number)?.toLong() ?: 0L

                        chatRooms.add(
                            ChatRoom(
                                chatId = chatId,
                                otherUserId = otherUserId,
                                lastMessage = lastMessage,
                                lastMessageTimestamp = lastMessageTimestamp
                            )
                        )
                    }
                    trySend(chatRooms.sortedByDescending { it.lastMessageTimestamp })
                }
            }
            
        awaitClose { registration.remove() }
    }

    override suspend fun chatExists(chatId: String): Boolean {
        val snapshot = firestore.collection("chats").document(chatId)
            .collection("messages")
            .limit(1)
            .get()
            .await()
        return !snapshot.isEmpty
    }
}
