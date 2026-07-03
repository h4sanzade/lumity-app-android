package com.materialdesign.lumity_app_android.presentation.auth.login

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
import com.materialdesign.lumity_app_android.databinding.FragmentLoginBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class LoginFragment : Fragment() {

    private var binding: FragmentLoginBinding? = null
    private val viewModel: LoginViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        binding = FragmentLoginBinding.inflate(inflater, container, false)
        return requireNotNull(binding).root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        bindInputs()
        bindNavigation()
        observeUiState()
        observeEvents()
    }

    private fun bindInputs() {
        val current = requireNotNull(binding)
        current.emailEditText.doOnTextChanged { text, _, _, _ ->
            viewModel.onEmailChanged(text?.toString().orEmpty())
        }
        current.passwordEditText.doOnTextChanged { text, _, _, _ ->
            viewModel.onPasswordChanged(text?.toString().orEmpty())
        }
        current.rememberMeCheckbox.setOnCheckedChangeListener { _, isChecked ->
            viewModel.onRememberMeChanged(isChecked)
        }
        current.loginButton.setOnClickListener { viewModel.onLoginClicked() }
    }

    private fun bindNavigation() {
        val current = requireNotNull(binding)
        current.forgotPasswordLink.setOnClickListener {
            findNavController().navigate(LoginFragmentDirections.actionLoginFragmentToForgotPasswordEmailFragment())
        }
        current.registerLink.setOnClickListener {
            findNavController().navigate(LoginFragmentDirections.actionLoginFragmentToRegisterFragment())
        }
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
                        is LoginEvent.ShowError -> requireNotNull(binding).root.let {
                            Snackbar.make(it, event.messageRes, Snackbar.LENGTH_LONG).show()
                        }
                        LoginEvent.NavigateHome -> findNavController().navigate(
                            LoginFragmentDirections.actionLoginFragmentToHomeFragment(),
                        )
                    }
                }
            }
        }
    }

    private fun render(state: LoginUiState) {
        val current = requireNotNull(binding)

        if (current.emailEditText.text?.toString() != state.email) {
            current.emailEditText.setText(state.email)
        }
        current.emailInputLayout.error = state.emailError?.let { getString(it) }

        if (current.passwordEditText.text?.toString() != state.password) {
            current.passwordEditText.setText(state.password)
        }
        current.passwordInputLayout.error = state.passwordError?.let { getString(it) }

        current.emailEditText.isEnabled = state.isFormEnabled
        current.passwordEditText.isEnabled = state.isFormEnabled
        current.rememberMeCheckbox.isEnabled = state.isFormEnabled
        current.forgotPasswordLink.isEnabled = state.isFormEnabled
        current.registerLink.isEnabled = state.isFormEnabled
        current.loginButton.isEnabled = state.isFormEnabled
        current.loginButton.text = if (state.isLoading) "" else getString(R.string.action_login)
        current.loginProgressIndicator.visibility = if (state.isLoading) View.VISIBLE else View.GONE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding = null
    }
}
