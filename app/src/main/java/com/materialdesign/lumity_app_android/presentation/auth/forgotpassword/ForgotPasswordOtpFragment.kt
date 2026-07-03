package com.materialdesign.lumity_app_android.presentation.auth.forgotpassword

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
import com.google.android.material.snackbar.Snackbar
import com.materialdesign.lumity_app_android.R
import com.materialdesign.lumity_app_android.databinding.FragmentForgotPasswordOtpBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class ForgotPasswordOtpFragment : Fragment() {

    private var binding: FragmentForgotPasswordOtpBinding? = null
    private val viewModel: ForgotPasswordOtpViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        binding = FragmentForgotPasswordOtpBinding.inflate(inflater, container, false)
        return requireNotNull(binding).root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val current = requireNotNull(binding)

        current.otpInputView.onCodeChanged = { code -> viewModel.onCodeChanged(code) }
        current.otpInputView.onCodeComplete = { viewModel.onContinueClicked() }
        current.continueButton.setOnClickListener { viewModel.onContinueClicked() }
        current.resendLink.setOnClickListener { viewModel.onResendClicked() }
        current.changeEmailLink.setOnClickListener { findNavController().popBackStack() }

        observeUiState()
        observeEvents()
    }

    private fun observeUiState() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state -> render(state) }
            }
        }
    }

    private fun observeEvents() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.events.collect { event ->
                    when (event) {
                        is ForgotPasswordOtpEvent.ShowMessage -> Snackbar.make(
                            requireNotNull(binding).root,
                            event.messageRes,
                            Snackbar.LENGTH_SHORT,
                        ).show()
                        is ForgotPasswordOtpEvent.NavigateToNewPassword -> findNavController().navigate(
                            ForgotPasswordOtpFragmentDirections
                                .actionForgotPasswordOtpFragmentToForgotPasswordNewPasswordFragment(
                                    event.email,
                                    event.code,
                                ),
                        )
                    }
                }
            }
        }
    }

    private fun render(state: ForgotPasswordOtpUiState) {
        val current = requireNotNull(binding)
        current.otpSubtitle.text = getString(R.string.forgot_password_otp_subtitle, state.email)
        current.continueButton.isEnabled = state.canContinue
        current.resendLink.isEnabled = state.canResend
        current.resendLink.text = when {
            state.isResending -> getString(R.string.action_resend_code_sending)
            state.resendSecondsRemaining == 0 -> getString(R.string.action_resend_code)
            else -> getString(R.string.action_resend_code_countdown, state.resendSecondsRemaining)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding = null
    }
}
