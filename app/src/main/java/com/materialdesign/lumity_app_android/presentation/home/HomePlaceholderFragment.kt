package com.materialdesign.lumity_app_android.presentation.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.materialdesign.lumity_app_android.databinding.FragmentHomePlaceholderBinding
import dagger.hilt.android.AndroidEntryPoint

/**
 * Stand-in destination for the not-yet-built Home/Feed feature (see CLAUDE.md §13, out of MVP
 * scope). Exists so Splash/Login/Verify have a real destination to land on.
 */
@AndroidEntryPoint
class HomePlaceholderFragment : Fragment() {

    private var binding: FragmentHomePlaceholderBinding? = null
    private val viewModel: HomeViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        binding = FragmentHomePlaceholderBinding.inflate(inflater, container, false)
        return requireNotNull(binding).root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        requireNotNull(binding).logoutButton.setOnClickListener {
            viewModel.logout()
            findNavController().navigate(HomePlaceholderFragmentDirections.actionHomeFragmentToWelcomeFragment())
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding = null
    }
}
