package ca.edung.nearbuddy.features.home.map

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import ca.edung.nearbuddy.databinding.FragmentMapBinding
import androidx.fragment.app.Fragment
import ca.edung.nearbuddy.R
import ca.edung.nearbuddy.features.userdetails.UserDetailsActivity
import ca.edung.nearbuddy.models.User
import ca.edung.nearbuddy.services.LocationService
import ca.edung.nearbuddy.services.UserService
import ca.edung.nearbuddy.utils.ImageUtils
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.*
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MapFragment : Fragment(), OnMapReadyCallback {
    private var _binding: FragmentMapBinding? = null
    private val binding get() = _binding!!

    private lateinit var mMap: GoogleMap

    private val locationService by lazy { LocationService(requireActivity()) }
    @Inject
    lateinit var userService: UserService
    private val markers = mutableMapOf<String, Marker>()
    private val pinAnimator = PinAnimator()
    private val users = mutableListOf<User>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMapBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val mapFragment = childFragmentManager
            .findFragmentById(R.id.map_fragment) as SupportMapFragment
        mapFragment.getMapAsync(this)
    }

    override fun onMapReady(googleMap: GoogleMap) {
        mMap = googleMap
        val context = context ?: return
        mMap.setInfoWindowAdapter(InfoWindowAdapter(context, users))
        
        mMap.setOnInfoWindowClickListener { marker ->
            // This handles clicks on the info window (including the button area)
            // The button is just visual - clicking anywhere on the info window opens the profile
            val userId = marker.tag as? String
            val user = users.find { it.id == userId }
            user?.let {
                val intent = Intent(context, UserDetailsActivity::class.java)
                intent.putExtra("user", it)
                context.startActivity(intent)
            }
        }

        locationService.getLocation { location ->
            if (location == null) {
                locationService.requestLocationPermission()
            }

            else {
                userService.listenForUsersNearLocation(location.latitude, location.longitude, MAP_FETCH_RADIUS) { nearbyUsers ->
                    if (!isAdded) return@listenForUsersNearLocation
                    
                    users.clear()
                    users.addAll(nearbyUsers)

                    updateMarkers(users)

                    if (isAdded && ::mMap.isInitialized) {
                        mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(location, ZOOM_LEVEL))
                        pinAnimator.startRadarPulse(location, mMap)
                    }
                }

            }
        }
    }

    private fun updateMarkers(users: List<User>) {
        val context = context ?: return
        if (!isAdded) return
        
        val existingIds = markers.keys.toMutableSet()

        users.forEach { user ->
            val position = LatLng(user.lat, user.lng)
            val icon = ImageUtils.getCountryFlagBitmapDescriptor(user.country, context)

            if (markers.containsKey(user.id)) {
                markers[user.id]?.position = position
                markers[user.id]?.setIcon(icon)
            } else {
                val marker = mMap.addMarker(
                    MarkerOptions()
                        .position(position)
                        .icon(icon) // set the flag icon here
                )
                marker?.tag = user.id
                if (marker != null) markers[user.id] = marker
            }
            existingIds.remove(user.id)
        }

        existingIds.forEach { id ->
            markers[id]?.remove()
            markers.remove(id)
        }

        if (users.isNotEmpty() && markers.size == users.size) {
            val first = users.first()
            mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(LatLng(first.lat, first.lng), 10f))
        }
    }


    override fun onDestroyView() {
        super.onDestroyView()
        pinAnimator.dispose()
        userService.stopListening()
        _binding = null
    }

    companion object {
        private const val ZOOM_LEVEL = 16.5f
        private const val MAP_FETCH_RADIUS = 50.0
    }
}
