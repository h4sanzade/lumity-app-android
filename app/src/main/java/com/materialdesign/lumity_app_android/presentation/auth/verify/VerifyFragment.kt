package com.materialdesign.lumity_app_android.presentation.auth.verify

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.OvershootInterpolator
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.google.android.material.snackbar.Snackbar
import com.materialdesign.lumity_app_android.R
import com.materialdesign.lumity_app_android.databinding.FragmentVerifyBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class VerifyFragment : Fragment() {

    private var binding: FragmentVerifyBinding? = null
    private val viewModel: VerifyViewModel by viewModels()
    private var successAnimationStarted = false

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        binding = FragmentVerifyBinding.inflate(inflater, container, false)
        return requireNotNull(binding).root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val current = requireNotNull(binding)

        current.otpInputView.onCodeChanged = { code -> viewModel.onCodeChanged(code) }
        current.otpInputView.onCodeComplete = { viewModel.onVerifyClicked() }
        current.verifyButton.setOnClickListener { viewModel.onVerifyClicked() }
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
                        is VerifyEvent.ShowMessage -> Snackbar.make(
                            requireNotNull(binding).root,
                            event.messageRes,
                            Snackbar.LENGTH_SHORT,
                        ).show()
                        VerifyEvent.NavigateHome -> findNavController().navigate(
                            VerifyFragmentDirections.actionVerifyFragmentToHomeFragment(),
                        )
                    }
                }
            }
        }
    }

    private fun render(state: VerifyUiState) {
        val current = requireNotNull(binding)

        current.verifySubtitle.text = getString(R.string.verify_subtitle, state.email)
        current.otpInputView.setError(state.otpError?.let { getString(it) })
        current.otpInputView.isEnabled = !state.isVerifying

        current.verifyButton.isEnabled = state.canSubmit
        current.verifyButton.text = if (state.isVerifying) "" else getString(R.string.action_verify)
        current.verifyProgressIndicator.visibility = if (state.isVerifying) View.VISIBLE else View.GONE

        current.resendLink.isEnabled = state.canResend
        current.resendLink.text = when {
            state.isResending -> getString(R.string.action_resend_code_sending)
            state.resendSecondsRemaining == 0 -> getString(R.string.action_resend_code)
            else -> getString(R.string.action_resend_code_countdown, state.resendSecondsRemaining)
        }

        if (state.showSuccess && !successAnimationStarted) {
            successAnimationStarted = true
            playSuccessAnimation()
        }
    }

    private fun playSuccessAnimation() {
        val current = requireNotNull(binding)
        current.verifyContent.animate().alpha(0f).setDuration(CONTENT_FADE_MS).withEndAction {
            current.verifyContent.visibility = View.GONE
        }.start()
        current.verifySuccessOverlay.visibility = View.VISIBLE
        current.successCheckmark.animate()
            .alpha(1f)
            .scaleX(1f)
            .scaleY(1f)
            .setDuration(CHECKMARK_ANIM_MS)
            .setInterpolator(OvershootInterpolator())
            .start()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding = null
    }

    private companion object {
        const val CONTENT_FADE_MS = 200L
        const val CHECKMARK_ANIM_MS = 450L
    }
}
