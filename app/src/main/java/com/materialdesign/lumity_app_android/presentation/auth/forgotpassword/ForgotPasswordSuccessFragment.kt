package com.materialdesign.lumity_app_android.presentation.auth.forgotpassword

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.materialdesign.lumity_app_android.databinding.FragmentForgotPasswordSuccessBinding

/** Terminal screen of the forgot-password sub-flow. "Back to login" pops the entire sub-flow
 * off the back stack (see the pop-only action in nav_graph.xml) rather than pushing a new
 * Login instance. */
class ForgotPasswordSuccessFragment : Fragment() {

    private var binding: FragmentForgotPasswordSuccessBinding? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        binding = FragmentForgotPasswordSuccessBinding.inflate(inflater, container, false)
        return requireNotNull(binding).root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        requireNotNull(binding).backToLoginButton.setOnClickListener {
            findNavController().navigate(
                ForgotPasswordSuccessFragmentDirections.actionForgotPasswordSuccessFragmentToLoginFragment(),
            )
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding = null
    }
}
