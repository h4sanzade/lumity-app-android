package com.materialdesign.lumity_app_android.presentation.auth.forgotpassword

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.widget.doOnTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.google.android.material.snackbar.Snackbar
import com.materialdesign.lumity_app_android.R
import com.materialdesign.lumity_app_android.databinding.FragmentForgotPasswordNewPasswordBinding
import com.materialdesign.lumity_app_android.presentation.common.toPresentation
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class ForgotPasswordNewPasswordFragment : Fragment() {

    private var binding: FragmentForgotPasswordNewPasswordBinding? = null
    private val viewModel: ForgotPasswordNewPasswordViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        binding = FragmentForgotPasswordNewPasswordBinding.inflate(inflater, container, false)
        return requireNotNull(binding).root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val current = requireNotNull(binding)

        current.passwordEditText.doOnTextChanged { text, _, _, _ ->
            viewModel.onPasswordChanged(text?.toString().orEmpty())
        }
        current.confirmPasswordEditText.doOnTextChanged { text, _, _, _ ->
            viewModel.onConfirmPasswordChanged(text?.toString().orEmpty())
        }
        current.resetButton.setOnClickListener { viewModel.onResetClicked() }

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
                        is ForgotPasswordNewPasswordEvent.ShowError -> Snackbar.make(
                            requireNotNull(binding).root,
                            event.messageRes,
                            Snackbar.LENGTH_LONG,
                        ).show()
                        ForgotPasswordNewPasswordEvent.NavigateToSuccess -> findNavController().navigate(
                            ForgotPasswordNewPasswordFragmentDirections
                                .actionForgotPasswordNewPasswordFragmentToForgotPasswordSuccessFragment(),
                        )
                    }
                }
            }
        }
    }

    private fun render(state: ForgotPasswordNewPasswordUiState) {
        val current = requireNotNull(binding)

        if (current.passwordEditText.text?.toString() != state.password) {
            current.passwordEditText.setText(state.password)
        }
        if (current.confirmPasswordEditText.text?.toString() != state.confirmPassword) {
            current.confirmPasswordEditText.setText(state.confirmPassword)
        }
        current.passwordInputLayout.error = state.passwordError?.let { getString(it) }
        current.confirmPasswordInputLayout.error = state.confirmPasswordError?.let { getString(it) }

        val presentation = state.passwordStrength.toPresentation()
        current.passwordStrengthLabel.text = getString(presentation.labelRes)
        current.passwordStrengthLabel.setTextColor(ContextCompat.getColor(requireContext(), presentation.colorRes))
        current.passwordStrengthBar.progressTintList =
            ContextCompat.getColorStateList(requireContext(), presentation.colorRes)
        current.passwordStrengthBar.progress = presentation.progress

        current.passwordEditText.isEnabled = state.isFormEnabled
        current.confirmPasswordEditText.isEnabled = state.isFormEnabled
        current.resetButton.isEnabled = state.isFormEnabled
        current.resetButton.text = if (state.isLoading) "" else getString(R.string.action_reset_password)
        current.resetProgressIndicator.visibility = if (state.isLoading) View.VISIBLE else View.GONE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding = null
    }
}
