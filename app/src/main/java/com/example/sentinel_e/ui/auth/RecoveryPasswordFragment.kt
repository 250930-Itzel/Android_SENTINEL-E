package com.example.sentinel_e.ui.auth

import android.graphics.Color
import android.os.Bundle
import android.util.Patterns
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.sentinel_e.data.UserDatabase
import com.example.sentinel_e.databinding.FragmentRecoveryPasswordBinding

class RecoveryPasswordFragment : Fragment() {

    private var _binding: FragmentRecoveryPasswordBinding? = null
    private val binding get() = requireNotNull(_binding)
    private var previousStatusBarColor: Int? = null
    private var previousNavigationBarColor: Int? = null
    private var previousLightStatusBar = false
    private var previousLightNavigationBar = false
    private var resetUserId: Long? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRecoveryPasswordBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        configureSystemBars()
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { root, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            val params = root.layoutParams as? ViewGroup.MarginLayoutParams
            if (params != null && (params.topMargin != -bars.top || params.bottomMargin != -bars.bottom ||
                    params.leftMargin != -bars.left || params.rightMargin != -bars.right)
            ) {
                params.setMargins(-bars.left, -bars.top, -bars.right, -bars.bottom)
                root.layoutParams = params
            }
            insets
        }
        ViewCompat.requestApplyInsets(binding.root)

        binding.sendRecoveryCodeButton.setOnClickListener { recoverByEmail() }
        binding.recoverByPhoneButton.setOnClickListener { recoverByPhone() }
        binding.savePasswordButton.setOnClickListener { savePassword() }
    }

    private fun recoverByEmail() {
        val email = binding.recoveryEmailInput.text?.toString()?.trim().orEmpty()
        binding.recoveryEmailLayout.error = when {
            !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> "Ingresa un correo válido"
            else -> null
        }
        if (binding.recoveryEmailLayout.error != null) {
            hideReset()
            return
        }
        val userId = UserDatabase(requireContext()).use { it.findUserIdByEmail(email) }
        if (userId == null) {
            binding.recoveryEmailLayout.error = "No hay una cuenta con ese correo"
            hideReset()
        } else {
            showReset(userId)
        }
    }

    private fun recoverByPhone() {
        if (binding.recoveryPhoneLayout.visibility != View.VISIBLE) {
            binding.recoveryPhoneLayout.visibility = View.VISIBLE
            binding.recoveryPhoneInput.requestFocus()
            return
        }
        val phone = binding.recoveryPhoneInput.text?.toString()?.trim().orEmpty()
        binding.recoveryPhoneLayout.error = if (phone.isBlank()) "Ingresa tu teléfono" else null
        if (phone.isBlank()) {
            hideReset()
            return
        }
        val userId = UserDatabase(requireContext()).use { it.findUserIdByPhone(phone) }
        if (userId == null) {
            binding.recoveryPhoneLayout.error = "No hay una cuenta con ese teléfono"
            hideReset()
        } else {
            showReset(userId)
        }
    }

    private fun showReset(userId: Long) {
        resetUserId = userId
        binding.resetSection.visibility = View.VISIBLE
        binding.root.post { binding.root.fullScroll(View.FOCUS_DOWN) }
    }

    private fun hideReset() {
        resetUserId = null
        binding.resetSection.visibility = View.GONE
    }

    private fun savePassword() {
        val userId = resetUserId ?: return
        val password = binding.newPasswordInput.text?.toString().orEmpty()
        val confirmation = binding.confirmPasswordInput.text?.toString().orEmpty()
        binding.newPasswordLayout.error = if (password.length < 8) "Usa al menos 8 caracteres" else null
        binding.confirmPasswordLayout.error = when {
            confirmation != password -> "Las contraseñas no coinciden"
            else -> null
        }
        if (binding.newPasswordLayout.error != null || binding.confirmPasswordLayout.error != null) return

        val updated = UserDatabase(requireContext()).use { it.updatePassword(userId, password) }
        if (updated) {
            Toast.makeText(requireContext(), "Contraseña actualizada. Ya puedes iniciar sesión.", Toast.LENGTH_LONG).show()
            findNavController().navigateUp()
        } else {
            Toast.makeText(requireContext(), "No se pudo actualizar la contraseña", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroyView() {
        restoreSystemBars()
        super.onDestroyView()
        _binding = null
    }

    private fun configureSystemBars() {
        val window = requireActivity().window
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        previousStatusBarColor = window.statusBarColor
        previousNavigationBarColor = window.navigationBarColor
        previousLightStatusBar = controller.isAppearanceLightStatusBars
        previousLightNavigationBar = controller.isAppearanceLightNavigationBars

        window.statusBarColor = Color.TRANSPARENT
        window.navigationBarColor = Color.TRANSPARENT
        controller.isAppearanceLightStatusBars = true
        controller.isAppearanceLightNavigationBars = true
        WindowCompat.setDecorFitsSystemWindows(window, false)
    }

    private fun restoreSystemBars() {
        val activity = activity ?: return
        val window = activity.window
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        previousStatusBarColor?.let { window.statusBarColor = it }
        previousNavigationBarColor?.let { window.navigationBarColor = it }
        controller.isAppearanceLightStatusBars = previousLightStatusBar
        controller.isAppearanceLightNavigationBars = previousLightNavigationBar
        WindowCompat.setDecorFitsSystemWindows(window, true)
        previousStatusBarColor = null
        previousNavigationBarColor = null
    }
}
