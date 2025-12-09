package ca.edung.nearbuddy.features.home.users

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import ca.edung.nearbuddy.databinding.FragmentUserListBinding
import androidx.recyclerview.widget.LinearLayoutManager
import ca.edung.nearbuddy.R
import ca.edung.nearbuddy.services.LocationService
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class UserListFragment : Fragment() {
    private val locationService by lazy { LocationService(requireActivity()) }
    private val viewModel: UserListViewModel by viewModels()
    private var _binding: FragmentUserListBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var adapter: UserListAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentUserListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.userListRecyclerView.layoutManager = LinearLayoutManager(requireContext())

        adapter = UserListAdapter(mutableListOf())
        binding.userListRecyclerView.adapter = adapter

        observeViewModel()

        locationService.getLocation { location ->
            if (location == null) {
                locationService.requestLocationPermission()
            } else {
                viewModel.startListeningForUsers(location.latitude, location.longitude, FETCH_RADIUS)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        viewModel.stopListening()
        _binding = null
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    when (state) {
                        is UserListUiState.Loading -> {}
                        is UserListUiState.Success -> {
                            adapter.updateUsers(state.users)
                            if (!isAdded) return@collect
                            val greeting = if (state.greeting.isNotBlank()) {
                                getString(R.string.home_greeting, state.greeting)
                            } else {
                                getString(R.string.home_greeting_generic)
                            }
                            binding.greetingTextView.text = greeting
                        }
                        is UserListUiState.Error -> {}
                    }
                }
            }
        }
    }

    companion object {
        private const val FETCH_RADIUS = 50.0
    }
}
