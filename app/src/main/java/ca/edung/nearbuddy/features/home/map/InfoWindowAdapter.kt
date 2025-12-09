package ca.edung.nearbuddy.features.home.map

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.model.Marker
import ca.edung.nearbuddy.databinding.ItemInfoWindowBinding
import ca.edung.nearbuddy.R
import ca.edung.nearbuddy.models.User
import ca.edung.nearbuddy.utils.ImageUtils
import com.bumptech.glide.Glide

class InfoWindowAdapter(
    private val context: Context,
    private val users: List<User>
) : GoogleMap.InfoWindowAdapter {

    override fun getInfoWindow(marker: Marker): View {
        val binding = ItemInfoWindowBinding.inflate(LayoutInflater.from(context))

        val user = users.find { it.id == marker.tag }

        user?.let {
            binding.userName.text = it.displayName
            binding.userCountry.text = it.country?.value ?: context.getString(R.string.user_country_unknown)
            binding.userStatus.text = it.status.value

            binding.userCountryFlag.setImageBitmap(ImageUtils.getCountryBitmap(user.country, context))

            if (!it.profilePhoto.isNullOrEmpty()) {
                Glide.with(context)
                    .load(it.profilePhoto)
                    .placeholder(R.drawable.baseline_account_circle_24)
                    .circleCrop()
                    .into(binding.userProfileImage)
            } else {
                binding.userProfileImage.setImageResource(R.drawable.baseline_account_circle_24)
            }

            binding.viewProfileButton.tag = it
        }

        return binding.root
    }

    override fun getInfoContents(marker: Marker): View? = null
}
