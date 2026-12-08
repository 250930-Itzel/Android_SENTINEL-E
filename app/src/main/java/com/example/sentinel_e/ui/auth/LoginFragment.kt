package com.example.sentinel_e.ui.auth

import android.os.Bundle
import android.graphics.Color
import android.text.method.HideReturnsTransformationMethod
import android.text.method.PasswordTransformationMethod
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.navigation.fragment.findNavController
import com.example.sentinel_e.databinding.FragmentLoginBinding
import com.example.sentinel_e.R
import com.example.sentinel_e.data.UserDatabase
import android.widget.Toast

class LoginFragment : Fragment() {

    private var _binding: FragmentLoginBinding? = null
    private val binding get() = requireNotNull(_binding)
    private var previousStatusBarColor: Int? = null
    private var previousNavigationBarColor: Int? = null
    private var previousLightStatusBar = false
    private var previousLightNavigationBar = false

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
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

        binding.forgotPassword.setOnClickListener {
            findNavController().navigate(R.id.action_loginFragment_to_recoveryPasswordFragment)
        }

        binding.registerLink.setOnClickListener {
            findNavController().navigate(R.id.action_loginFragment_to_createAccountFragment)
        }

        binding.loginButton.setOnClickListener {
            val username = binding.usernameInput.text?.toString()?.trim().orEmpty()
            val password = binding.passwordInput.text?.toString().orEmpty()

            binding.usernameLayout.error = if (username.isBlank()) "Ingresa tu usuario" else null
            binding.passwordLayout.error = if (password.isBlank()) "Ingresa tu contraseña" else null

            if (username.isNotBlank() && password.isNotBlank()) {
                val authenticated = UserDatabase(requireContext()).use { it.authenticate(username, password) }
                if (authenticated) {
                    findNavController().navigate(R.id.action_loginFragment_to_menuFragment)
                } else {
                    Toast.makeText(requireContext(), "Usuario o contraseña incorrectos", Toast.LENGTH_SHORT).show()
                }
            }
        }

        binding.usernameInput.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) binding.usernameLayout.error = null
        }
        binding.passwordInput.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) binding.passwordLayout.error = null
        }
        binding.passwordLayout.setEndIconOnClickListener {
            val input = binding.passwordInput
            val cursorPosition = input.selectionStart.coerceAtLeast(0)
            val currentlyHidden = input.transformationMethod is PasswordTransformationMethod
            input.transformationMethod = if (currentlyHidden) {
                HideReturnsTransformationMethod.getInstance()
            } else {
                PasswordTransformationMethod.getInstance()
            }
            input.setSelection(cursorPosition.coerceAtMost(input.length()))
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
