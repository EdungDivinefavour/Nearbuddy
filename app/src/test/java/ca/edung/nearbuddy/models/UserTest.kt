package ca.edung.nearbuddy.models

import ca.edung.nearbuddy.constants.Country
import ca.edung.nearbuddy.constants.Presence
import ca.edung.nearbuddy.constants.Status
import org.junit.Assert.*
import org.junit.Test

class UserTest {

    @Test
    fun `toMap and fromMap are inverse operations`() {
        val user = User(
            id = "user123",
            firstName = "John",
            lastName = "Doe",
            userName = "johndoe",
            prefersToShowUserName = true,
            email = "john@example.com",
            country = Country.CANADA,
            status = Status.JUST_HANGING_OUT,
            presence = Presence.ONLINE,
            profilePhoto = "https://example.com/photo.jpg",
            lat = 43.65,
            lng = -79.38
        )

        val map = user.toMap()
        val restoredUser = User.fromMap(map)

        assertEquals(user.id, restoredUser.id)
        assertEquals(user.firstName, restoredUser.firstName)
        assertEquals(user.email, restoredUser.email)
        assertEquals(user.country, restoredUser.country)
    }

    @Test
    fun `fromMap handles missing and invalid fields with defaults`() {
        val mapWithMissing = mapOf(
            "id" to "user123",
            "firstName" to "John",
            "email" to "john@example.com",
            "status" to Status.JUST_HANGING_OUT.value,
            "presence" to Presence.ONLINE.value
        )
        val user1 = User.fromMap(mapWithMissing)
        assertNull(user1.userName)
        assertEquals(0.0, user1.lat, 0.01)

        val mapWithInvalid = mapOf(
            "id" to "user123",
            "firstName" to "John",
            "email" to "john@example.com",
            "status" to "INVALID_STATUS",
            "presence" to "INVALID_PRESENCE"
        )
        val user2 = User.fromMap(mapWithInvalid)
        assertEquals(Status.JUST_HANGING_OUT, user2.status)
        assertEquals(Presence.OFFLINE, user2.presence)
    }
}

