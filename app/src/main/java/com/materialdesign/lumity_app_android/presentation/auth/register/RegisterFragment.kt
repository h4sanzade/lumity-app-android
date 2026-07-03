package com.materialdesign.lumity_app_android.presentation.auth.register

import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.browser.customtabs.CustomTabsIntent
import androidx.core.content.ContextCompat
import androidx.core.view.children
import androidx.core.widget.doOnTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.google.android.material.chip.Chip
import com.google.android.material.snackbar.Snackbar
import com.materialdesign.lumity_app_android.R
import com.materialdesign.lumity_app_android.core.util.AppUrls
import com.materialdesign.lumity_app_android.core.validation.PasswordStrength
import com.materialdesign.lumity_app_android.databinding.FragmentRegisterBinding
import com.materialdesign.lumity_app_android.presentation.common.toPresentation
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class RegisterFragment : Fragment() {

    private var binding: FragmentRegisterBinding? = null
    private val viewModel: RegisterViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        binding = FragmentRegisterBinding.inflate(inflater, container, false)
        return requireNotNull(binding).root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRoleChips()
        setupCountryDropdown()
        bindInputs()
        bindNavigation()
        observeUiState()
        observeEvents()
    }

    private fun setupRoleChips() {
        val current = requireNotNull(binding)
        resources.getStringArray(R.array.role_options).forEach { role ->
            val chip = Chip(requireContext(), null, com.google.android.material.R.attr.chipStyle).apply {
                text = role
                isCheckable = true
                setEnsureMinTouchTargetSize(false)
                setOnCheckedChangeListener { _, checked -> viewModel.onRoleToggled(role, checked) }
            }
            chip.setTextAppearance(R.style.TextAppearance_Lumity_Caption)
            current.rolesChipGroup.addView(chip)
        }
    }

    private fun setupCountryDropdown() {
        val current = requireNotNull(binding)
        val countries = resources.getStringArray(R.array.country_options)
        current.countryDropdown.setAdapter(
            ArrayAdapter(requireContext(), android.R.layout.simple_list_item_1, countries),
        )
        current.countryDropdown.setOnItemClickListener { _, _, position, _ ->
            viewModel.onCountrySelected(countries[position])
        }
    }

    private fun bindInputs() {
        val current = requireNotNull(binding)
        current.firstNameEditText.doOnTextChanged { text, _, _, _ ->
            viewModel.onFirstNameChanged(text?.toString().orEmpty())
        }
        current.lastNameEditText.doOnTextChanged { text, _, _, _ ->
            viewModel.onLastNameChanged(text?.toString().orEmpty())
        }
        current.usernameEditText.doOnTextChanged { text, _, _, _ ->
            viewModel.onUsernameChanged(text?.toString().orEmpty())
        }
        current.emailEditText.doOnTextChanged { text, _, _, _ ->
            viewModel.onEmailChanged(text?.toString().orEmpty())
        }
        current.passwordEditText.doOnTextChanged { text, _, _, _ ->
            viewModel.onPasswordChanged(text?.toString().orEmpty())
        }
        current.confirmPasswordEditText.doOnTextChanged { text, _, _, _ ->
            viewModel.onConfirmPasswordChanged(text?.toString().orEmpty())
        }
        current.termsCheckbox.setOnCheckedChangeListener { _, checked ->
            viewModel.onTermsAcceptedChanged(checked)
        }
        current.registerButton.setOnClickListener { viewModel.onRegisterClicked() }
    }

    private fun bindNavigation() {
        val current = requireNotNull(binding)
        current.loginLink.setOnClickListener {
            findNavController().navigate(RegisterFragmentDirections.actionRegisterFragmentToLoginFragment())
        }
        current.registerTermsLink.setOnClickListener { openInCustomTab(AppUrls.TERMS_OF_SERVICE) }
        current.registerPrivacyLink.setOnClickListener { openInCustomTab(AppUrls.PRIVACY_POLICY) }
    }

    private fun openInCustomTab(url: String) {
        CustomTabsIntent.Builder().build().launchUrl(requireContext(), Uri.parse(url))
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
                        is RegisterEvent.ShowError -> Snackbar.make(
                            requireNotNull(binding).root,
                            event.messageRes,
                            Snackbar.LENGTH_LONG,
                        ).show()
                        is RegisterEvent.NavigateToVerify -> findNavController().navigate(
                            RegisterFragmentDirections.actionRegisterFragmentToVerifyFragment(event.email),
                        )
                    }
                }
            }
        }
    }

    private fun render(state: RegisterUiState) {
        renderTextFields(state)
        renderFieldErrors(state)
        renderUsernameStatus(state.usernameAvailability)
        renderPasswordStrength(state.passwordStrength)
        renderRoleChips(state.selectedRoles)
        renderFormEnabled(state.isFormEnabled)
        renderSubmitButton(state.isLoading)
    }

    private fun renderTextFields(state: RegisterUiState) {
        val current = requireNotNull(binding)
        setTextIfChanged(current.firstNameEditText, state.firstName)
        setTextIfChanged(current.lastNameEditText, state.lastName)
        setTextIfChanged(current.usernameEditText, state.username)
        setTextIfChanged(current.emailEditText, state.email)
        setTextIfChanged(current.passwordEditText, state.password)
        setTextIfChanged(current.confirmPasswordEditText, state.confirmPassword)
    }

    private fun renderFieldErrors(state: RegisterUiState) {
        val current = requireNotNull(binding)
        current.firstNameInputLayout.error = state.firstNameError?.let { getString(it) }
        current.lastNameInputLayout.error = state.lastNameError?.let { getString(it) }
        current.usernameInputLayout.error = state.usernameError?.let { getString(it) }
        current.emailInputLayout.error = state.emailError?.let { getString(it) }
        current.passwordInputLayout.error = state.passwordError?.let { getString(it) }
        current.confirmPasswordInputLayout.error = state.confirmPasswordError?.let { getString(it) }

        current.rolesErrorText.visibility = if (state.rolesError != null) View.VISIBLE else View.GONE
        current.rolesErrorText.text = state.rolesError?.let { getString(it) }

        current.termsErrorText.visibility = if (state.termsError != null) View.VISIBLE else View.GONE
        current.termsErrorText.text = state.termsError?.let { getString(it) }
    }

    private fun renderFormEnabled(enabled: Boolean) {
        val current = requireNotNull(binding)
        listOf(
            current.firstNameEditText, current.lastNameEditText, current.usernameEditText,
            current.emailEditText, current.countryDropdown, current.passwordEditText,
            current.confirmPasswordEditText, current.termsCheckbox, current.registerButton,
        ).forEach { it.isEnabled = enabled }
        current.rolesChipGroup.children.forEach { it.isEnabled = enabled }
    }

    private fun renderSubmitButton(isLoading: Boolean) {
        val current = requireNotNull(binding)
        current.registerButton.text = if (isLoading) "" else getString(R.string.action_create_account_submit)
        current.registerProgressIndicator.visibility = if (isLoading) View.VISIBLE else View.GONE
    }

    private fun setTextIfChanged(editText: com.google.android.material.textfield.TextInputEditText, value: String) {
        if (editText.text?.toString() != value) editText.setText(value)
    }

    private fun renderUsernameStatus(availability: UsernameAvailability) {
        val current = requireNotNull(binding)
        val (textRes, colorRes) = when (availability) {
            UsernameAvailability.IDLE -> null to R.color.text_secondary
            UsernameAvailability.CHECKING -> R.string.username_status_checking to R.color.text_secondary
            UsernameAvailability.AVAILABLE -> R.string.username_status_available to R.color.success
            UsernameAvailability.TAKEN -> R.string.username_status_taken to R.color.danger
            UsernameAvailability.ERROR -> R.string.username_status_error to R.color.warning
        }
        current.usernameStatusText.visibility = if (textRes == null) View.GONE else View.VISIBLE
        textRes?.let {
            current.usernameStatusText.text = getString(it)
            current.usernameStatusText.setTextColor(ContextCompat.getColor(requireContext(), colorRes))
        }
    }

    private fun renderPasswordStrength(strength: PasswordStrength) {
        val current = requireNotNull(binding)
        val presentation = strength.toPresentation()
        current.passwordStrengthLabel.text = getString(presentation.labelRes)
        current.passwordStrengthLabel.setTextColor(ContextCompat.getColor(requireContext(), presentation.colorRes))
        current.passwordStrengthBar.progressTintList =
            ContextCompat.getColorStateList(requireContext(), presentation.colorRes)
        current.passwordStrengthBar.progress = presentation.progress
    }

    private fun renderRoleChips(selectedRoles: Set<String>) {
        val current = requireNotNull(binding)
        current.rolesChipGroup.children.forEach { view ->
            val chip = view as? Chip ?: return@forEach
            val shouldBeChecked = chip.text.toString() in selectedRoles
            if (chip.isChecked != shouldBeChecked) chip.isChecked = shouldBeChecked
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding = null
    }
}
