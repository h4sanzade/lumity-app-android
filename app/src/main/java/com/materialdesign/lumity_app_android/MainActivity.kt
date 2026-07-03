package com.materialdesign.lumity_app_android

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.FragmentContainerView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.NavOptions
import androidx.navigation.fragment.NavHostFragment
import com.materialdesign.lumity_app_android.core.network.SessionExpiredNotifier
import com.materialdesign.lumity_app_android.databinding.ActivityMainBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Single-Activity host: every screen in the app, including the whole auth flow, is a
 * Fragment inside [androidx.navigation.fragment.NavHostFragment]. Screen-to-screen navigation
 * goes exclusively through the nav graph's actions - never a new Activity, never a manual
 * FragmentTransaction.
 */
@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    @Inject
    lateinit var sessionExpiredNotifier: SessionExpiredNotifier

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.rootContainer) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        observeSessionExpiry(binding.navHostFragment)
    }

    /** CLAUDE.md §3.3: if the refresh-token exchange fails, force logout. This is the one place
     * navigation targets a raw destination id instead of a Safe Args action - the event can
     * fire from any authenticated screen, not a single fixed source destination, so it can't be
     * modeled as one fragment's outgoing action the way every other transition in this app is. */
    private fun observeSessionExpiry(navHostContainer: FragmentContainerView) {
        val navController = (supportFragmentManager.findFragmentById(navHostContainer.id) as NavHostFragment)
            .navController
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                sessionExpiredNotifier.events.collect {
                    navController.navigate(
                        R.id.welcomeFragment,
                        null,
                        NavOptions.Builder().setPopUpTo(R.id.nav_graph, true).build(),
                    )
                }
            }
        }
    }
}
