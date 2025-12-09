package ca.edung.nearbuddy.features.home

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import ca.edung.nearbuddy.R
import ca.edung.nearbuddy.databinding.ActivityHomeBinding
import ca.edung.nearbuddy.services.LocationService
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class HomeActivity : AppCompatActivity() {
    private lateinit var binding: ActivityHomeBinding
    private lateinit var locationService: LocationService
    private val viewModel: HomeViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        locationService = LocationService(this)
        locationService.requestLocationPermission()

        locationService.startLocationUpdates { lat, lng ->
            viewModel.updateLocation(lat, lng)
        }

        binding.viewPager.adapter = ViewPagerAdapter(this)
        binding.viewPager.isUserInputEnabled = false

        binding.bottomNav.setOnItemSelectedListener { item ->
            val index = when (item.itemId) {
                R.id.nav_user_list -> 0
                R.id.nav_map -> 1
                R.id.nav_chat_list -> 2
                R.id.nav_profile -> 3
                else -> 0
            }

            binding.viewPager.currentItem = index
            true
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        locationService.stopLocationUpdates()
    }
}