package com.materialdesign.lumity_app_android.presentation.auth.forgotpassword

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.widget.doOnTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.google.android.material.snackbar.Snackbar
import com.materialdesign.lumity_app_android.R
import com.materialdesign.lumity_app_android.databinding.FragmentForgotPasswordEmailBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class ForgotPasswordEmailFragment : Fragment() {

    private var binding: FragmentForgotPasswordEmailBinding? = null
    private val viewModel: ForgotPasswordEmailViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        binding = FragmentForgotPasswordEmailBinding.inflate(inflater, container, false)
        return requireNotNull(binding).root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val current = requireNotNull(binding)

        current.emailEditText.doOnTextChanged { text, _, _, _ ->
            viewModel.onEmailChanged(text?.toString().orEmpty())
        }
        current.continueButton.setOnClickListener { viewModel.onContinueClicked() }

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
                        is ForgotPasswordEmailEvent.ShowError -> Snackbar.make(
                            requireNotNull(binding).root,
                            event.messageRes,
                            Snackbar.LENGTH_LONG,
                        ).show()
                        is ForgotPasswordEmailEvent.NavigateToOtp -> findNavController().navigate(
                            ForgotPasswordEmailFragmentDirections
                                .actionForgotPasswordEmailFragmentToForgotPasswordOtpFragment(event.email),
                        )
                    }
                }
            }
        }
    }

    private fun render(state: ForgotPasswordEmailUiState) {
        val current = requireNotNull(binding)
        if (current.emailEditText.text?.toString() != state.email) {
            current.emailEditText.setText(state.email)
        }
        current.emailInputLayout.error = state.emailError?.let { getString(it) }
        current.emailEditText.isEnabled = state.isFormEnabled
        current.continueButton.isEnabled = state.isFormEnabled
        current.continueButton.text = if (state.isLoading) "" else getString(R.string.action_continue)
        current.continueProgressIndicator.visibility = if (state.isLoading) View.VISIBLE else View.GONE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding = null
    }
}
