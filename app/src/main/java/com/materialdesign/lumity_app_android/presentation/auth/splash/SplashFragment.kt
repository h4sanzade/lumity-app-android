package com.materialdesign.lumity_app_android.presentation.auth.splash

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.materialdesign.lumity_app_android.databinding.FragmentSplashBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class SplashFragment : Fragment() {

    private var binding: FragmentSplashBinding? = null
    private val viewModel: SplashViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        binding = FragmentSplashBinding.inflate(inflater, container, false)
        return requireNotNull(binding).root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        playLogoEntrance()
        observeDestination()
    }

    private fun playLogoEntrance() {
        val current = requireNotNull(binding)
        current.splashLogo.animate().alpha(1f).setDuration(LOGO_FADE_MS).start()
        current.splashWordmark.animate()
            .alpha(1f)
            .setDuration(LOGO_FADE_MS)
            .setStartDelay(WORDMARK_FADE_DELAY_MS)
            .start()
    }

    private fun observeDestination() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.destination.collect { destination ->
                    when (destination) {
                        SplashDestination.Welcome -> findNavController().navigate(
                            SplashFragmentDirections.actionSplashFragmentToWelcomeFragment(),
                        )
                        SplashDestination.Home -> findNavController().navigate(
                            SplashFragmentDirections.actionSplashFragmentToHomeFragment(),
                        )
                        null -> Unit
                    }
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding = null
    }

    private companion object {
        const val LOGO_FADE_MS = 500L
        const val WORDMARK_FADE_DELAY_MS = 150L
    }
}
