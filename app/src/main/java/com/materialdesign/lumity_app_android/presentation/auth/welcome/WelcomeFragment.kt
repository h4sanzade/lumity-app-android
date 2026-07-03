package com.materialdesign.lumity_app_android.presentation.auth.welcome

import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.browser.customtabs.CustomTabsIntent
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.google.android.material.snackbar.Snackbar
import com.materialdesign.lumity_app_android.R
import com.materialdesign.lumity_app_android.core.util.AppUrls
import com.materialdesign.lumity_app_android.databinding.FragmentWelcomeBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class WelcomeFragment : Fragment() {

    private var binding: FragmentWelcomeBinding? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        binding = FragmentWelcomeBinding.inflate(inflater, container, false)
        return requireNotNull(binding).root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val current = requireNotNull(binding)

        current.loginButton.setOnClickListener {
            findNavController().navigate(WelcomeFragmentDirections.actionWelcomeFragmentToLoginFragment())
        }
        current.createAccountButton.setOnClickListener {
            findNavController().navigate(WelcomeFragmentDirections.actionWelcomeFragmentToRegisterFragment())
        }
        current.googleButton.setOnClickListener {
            // Real Google sign-in needs an OAuth client configured against the backend; wiring
            // a fake success path here would be worse than being explicit that it's pending.
            Snackbar.make(current.root, R.string.error_google_sign_in_unavailable, Snackbar.LENGTH_SHORT).show()
        }
        current.termsLink.setOnClickListener { openInCustomTab(AppUrls.TERMS_OF_SERVICE) }
        current.privacyLink.setOnClickListener { openInCustomTab(AppUrls.PRIVACY_POLICY) }
    }

    private fun openInCustomTab(url: String) {
        CustomTabsIntent.Builder().build().launchUrl(requireContext(), Uri.parse(url))
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding = null
    }
}
