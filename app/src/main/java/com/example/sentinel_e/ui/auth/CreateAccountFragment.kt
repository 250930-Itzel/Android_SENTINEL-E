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
import com.example.sentinel_e.databinding.FragmentCreateAccountBinding
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.ResolverStyle

class CreateAccountFragment : Fragment() {
    private var _binding: FragmentCreateAccountBinding? = null
    private val binding get() = requireNotNull(_binding)
    private var previousStatusBarColor: Int? = null
    private var previousNavigationBarColor: Int? = null
    private var previousLightStatusBar = false
    private var previousLightNavigationBar = false

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentCreateAccountBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.root.background = LoginBackgroundDrawable()
        configureSystemBars()
        WindowCompat.setDecorFitsSystemWindows(requireActivity().window, false)
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { root, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            root.setPadding(root.paddingLeft, bars.top, root.paddingRight, bars.bottom)
            insets
        }
        ViewCompat.requestApplyInsets(binding.root)
        binding.backToLogin.setOnClickListener { findNavController().navigateUp() }
        binding.registerButton.setOnClickListener {
            val username = binding.usernameInput.text?.toString()?.trim().orEmpty()
            val email = binding.emailInput.text?.toString()?.trim().orEmpty()
            val phone = binding.phoneInput.text?.toString()?.trim().orEmpty()
            val curp = binding.curpInput.text?.toString()?.trim()?.uppercase().orEmpty()
            val birthDate = binding.birthDateInput.text?.toString()?.trim().orEmpty()
            val givenNames = binding.givenNamesInput.text?.toString()?.trim().orEmpty()
            val paternalSurname = binding.paternalSurnameInput.text?.toString()?.trim().orEmpty()
            val maternalSurname = binding.maternalSurnameInput.text?.toString()?.trim().orEmpty()
            val password = binding.passwordInput.text?.toString().orEmpty()
            binding.usernameLayout.error = if (username.isBlank()) "Ingresa tu nombre de usuario" else null
            binding.emailLayout.error = if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) "Ingresa un correo válido" else null
            binding.phoneLayout.error = if (phone.isBlank()) "Ingresa tu teléfono" else null
            binding.passwordLayout.error = if (password.length < 8) "Usa al menos 8 caracteres" else null
            binding.curpLayout.error = if (!curp.matches(Regex("[A-Z0-9]{18}"))) "La CURP debe tener 18 caracteres" else null
            binding.birthDateLayout.error = if (!validDate(birthDate)) "Usa una fecha válida: DD/MM/AAAA" else null
            binding.givenNamesLayout.error = if (givenNames.isBlank()) "Ingresa tu(s) nombre(s)" else null
            binding.paternalSurnameLayout.error = if (paternalSurname.isBlank()) "Ingresa tu apellido paterno" else null
            binding.maternalSurnameLayout.error = if (maternalSurname.isBlank()) "Ingresa tu apellido materno" else null
            if (username.isBlank() || !Patterns.EMAIL_ADDRESS.matcher(email).matches() || phone.isBlank() || password.length < 8 || !curp.matches(Regex("[A-Z0-9]{18}")) || !validDate(birthDate) || givenNames.isBlank() || paternalSurname.isBlank() || maternalSurname.isBlank()) return@setOnClickListener

            val database = UserDatabase(requireContext())
            val created = database.use {
                when {
                    it.isUsernameTaken(username) -> {
                        binding.usernameLayout.error = "Ese nombre de usuario ya está registrado"
                        false
                    }
                    it.isCurpTaken(curp) -> {
                        binding.curpLayout.error = "Esa CURP ya está registrada"
                        false
                    }
                    else -> it.register(username, password, email, phone, curp, birthDate, givenNames, paternalSurname, maternalSurname)
                }
            }
            if (created) {
                Toast.makeText(requireContext(), "Cuenta creada. Ya puedes iniciar sesión.", Toast.LENGTH_LONG).show()
                findNavController().navigateUp()
            } else if (binding.usernameLayout.error == null && binding.curpLayout.error == null) {
                Toast.makeText(requireContext(), "No se pudo crear la cuenta", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun validDate(value: String): Boolean = try {
        LocalDate.parse(value, DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT))
        true
    } catch (_: Exception) { false }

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
        controller.isAppearanceLightStatusBars = false
        controller.isAppearanceLightNavigationBars = true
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
