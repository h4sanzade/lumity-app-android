package com.materialdesign.lumity_app_android.core.ui

import android.content.Context
import android.text.Editable
import android.text.InputFilter
import android.util.AttributeSet
import android.view.LayoutInflater
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.core.widget.doAfterTextChanged
import com.materialdesign.lumity_app_android.R
import com.materialdesign.lumity_app_android.databinding.ViewOtpInputBinding

/**
 * Single reusable OTP entry component: [cellCount] digit boxes, auto-advance, paste support,
 * and auto-submit on completion. Used identically by email verification and the forgot-password
 * reset flow - do not re-implement this in either screen, extend this view instead.
 */
class OtpInputView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
) : LinearLayout(context, attrs) {

    private val binding = ViewOtpInputBinding.inflate(LayoutInflater.from(context), this, true)
    private val cellCount: Int
    private val cells = mutableListOf<TextView>()

    /** Invoked exactly once per completed code, with the full [cellCount]-digit string. */
    var onCodeComplete: ((String) -> Unit)? = null

    /** Invoked on every keystroke (including deletions) with the digits entered so far - use
     * this to drive a manual submit button's enabled state; use [onCodeComplete] for auto-submit. */
    var onCodeChanged: ((String) -> Unit)? = null

    init {
        orientation = VERTICAL
        val typedArray = context.obtainStyledAttributes(attrs, R.styleable.OtpInputView)
        cellCount = typedArray.getInt(R.styleable.OtpInputView_otpCellCount, DEFAULT_CELL_COUNT)
        typedArray.recycle()

        buildCells()
        configureHiddenInput()
        setOnClickListener { focusInput() }
    }

    /** A ViewGroup's enabled state doesn't cascade to children automatically - without this
     * override, disabling the compound view during a verify/submit call would leave the
     * underlying hidden EditText still focusable and editable. */
    override fun setEnabled(enabled: Boolean) {
        super.setEnabled(enabled)
        binding.otpHiddenInput.isEnabled = enabled
    }

    /** Current raw digits entered so far (length may be less than [cellCount]). */
    fun code(): String = binding.otpHiddenInput.text?.toString().orEmpty()

    fun clearCode() {
        binding.otpHiddenInput.setText("")
        setError(null)
        focusInput()
    }

    fun focusInput() {
        binding.otpHiddenInput.requestFocus()
        insetsController()?.show(WindowInsetsCompat.Type.ime())
    }

    /** Shows [message] under the cells and outlines every cell in the danger color, or clears
     * the error state entirely when [message] is null. */
    fun setError(message: String?) {
        binding.otpErrorText.text = message.orEmpty()
        binding.otpErrorText.visibility = if (message.isNullOrBlank()) GONE else VISIBLE
        renderCells(code())
    }

    private fun buildCells() {
        val cellSize = resources.getDimensionPixelSize(R.dimen.otp_cell_size)
        val cellSpacing = resources.getDimensionPixelSize(R.dimen.spacing_sm)
        repeat(cellCount) { index ->
            val cell = TextView(context).apply {
                layoutParams = LayoutParams(cellSize, LayoutParams.MATCH_PARENT).apply {
                    marginStart = if (index == 0) 0 else cellSpacing
                }
                gravity = android.view.Gravity.CENTER
                setTextAppearance(R.style.TextAppearance_Lumity_Title)
                background = androidx.core.content.ContextCompat.getDrawable(
                    context,
                    R.drawable.bg_otp_cell,
                )
            }
            cells += cell
            binding.otpCellContainer.addView(cell)
        }
    }

    private fun configureHiddenInput() {
        binding.otpHiddenInput.filters = arrayOf(
            InputFilter.LengthFilter(cellCount),
            InputFilter { source, _, _, _, _, _ -> source.filter { it.isDigit() } },
        )
        binding.otpHiddenInput.doAfterTextChanged { editable: Editable? ->
            val text = editable?.toString().orEmpty()
            renderCells(text)
            if (binding.otpErrorText.visibility == VISIBLE) {
                setError(null)
            }
            onCodeChanged?.invoke(text)
            if (text.length == cellCount) {
                clearInputFocus()
                onCodeComplete?.invoke(text)
            }
        }
    }

    private fun renderCells(text: String) {
        val hasError = binding.otpErrorText.visibility == VISIBLE
        cells.forEachIndexed { index, cell ->
            cell.text = text.getOrNull(index)?.toString().orEmpty()
            cell.background = androidx.core.content.ContextCompat.getDrawable(
                context,
                when {
                    hasError -> R.drawable.bg_otp_cell_error
                    index == text.length -> R.drawable.bg_otp_cell_active
                    else -> R.drawable.bg_otp_cell
                },
            )
        }
    }

    private fun clearInputFocus() {
        insetsController()?.hide(WindowInsetsCompat.Type.ime())
        binding.otpHiddenInput.clearFocus()
    }

    private fun insetsController(): WindowInsetsControllerCompat? {
        val activity = context as? android.app.Activity ?: return null
        return WindowInsetsControllerCompat(activity.window, binding.otpHiddenInput)
    }

    private companion object {
        const val DEFAULT_CELL_COUNT = 6
    }
}
