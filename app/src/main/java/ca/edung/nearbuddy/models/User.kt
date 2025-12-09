package ca.edung.nearbuddy.models

import android.os.Parcelable
import ca.edung.nearbuddy.constants.Country
import ca.edung.nearbuddy.constants.Presence
import ca.edung.nearbuddy.constants.Status
import kotlinx.parcelize.Parcelize

@Parcelize
data class User (
    val id: String,
    val firstName: String,
    val lastName: String,
    val userName: String?,
    val prefersToShowUserName: Boolean,
    val email: String,
    val country: Country?,
    val status: Status,
    val presence: Presence,
    val profilePhoto: String?,
    val lat: Double,
    val lng: Double
) : Parcelable {

    val displayName: String
        get() = if (prefersToShowUserName && !userName.isNullOrEmpty()) {
            userName
        } else {
            "$firstName $lastName"
        }

    fun toMap(): Map<String, Any?> {
        return mapOf(
            "id" to id,
            "firstName" to firstName,
            "lastName" to lastName,
            "userName" to userName,
            "prefersToShowUserName" to prefersToShowUserName,
            "email" to email,
            "country" to country?.value,
            "status" to status.value,
            "presence" to presence.value,
            "profilePhoto" to profilePhoto,
            "lat" to lat,
            "lng" to lng
        )
    }

    companion object {
        fun fromMap(map: Map<String, Any?>): User {
            val statusValue = map["status"] as? String
            val presenceValue = map["presence"] as? String
            
            return User(
                id = map["id"] as? String ?: "",
                firstName = map["firstName"] as? String ?: "",
                lastName = map["lastName"] as? String ?: "",
                userName = map["userName"] as? String,
                prefersToShowUserName = map["prefersToShowUserName"] as? Boolean ?: false,
                email = map["email"] as? String ?: "",
                country = (map["country"] as? String)?.let { 
                    Country.entries.firstOrNull { c -> c.value == it } 
                },
                status = statusValue?.let { value ->
                    Status.entries.firstOrNull { it.value == value }
                } ?: Status.JUST_HANGING_OUT,
                presence = presenceValue?.let { value ->
                    Presence.entries.firstOrNull { it.value == value }
                } ?: Presence.OFFLINE,
                profilePhoto = map["profilePhoto"] as? String,
                lat = map["lat"] as? Double ?: 0.0,
                lng = map["lng"] as? Double ?: 0.0
            )
        }
    }
}