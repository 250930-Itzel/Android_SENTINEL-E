package com.example.sentinel_e.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.os.Bundle
import android.text.InputType
import android.view.GestureDetector
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.widget.PopupMenu
import androidx.fragment.app.Fragment
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.example.sentinel_e.R
import com.example.sentinel_e.databinding.FragmentFigmaFrameBinding

class FigmaFrameFragment : Fragment() {

    private var _binding: FragmentFigmaFrameBinding? = null
    private val binding get() = requireNotNull(_binding)
    private var sourceBitmap: Bitmap? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFigmaFrameBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val imageName = requireArguments().getString(ARG_IMAGE_RESOURCE)
            ?: error("Missing Figma frame resource")
        val imageResId = resources.getIdentifier(imageName, "drawable", requireContext().packageName)
        check(imageResId != 0) { "Figma frame resource not found: $imageName" }

        val screenKey = imageName.removeSuffix("_frame")
        val isPhone = resources.configuration.smallestScreenWidthDp < PHONE_BREAKPOINT_DP
        binding.figmaFrameImage.setImageResource(imageResId)
        binding.figmaFrameImage.contentDescription = contentDescription()

        if (isPhone) {
            binding.figmaFrameImage.visibility = View.GONE
            binding.mobileFrameLayout.visibility = View.VISIBLE
            binding.mobileTitle.text = screenTitle(screenKey)
            binding.mobileLogo.setImageResource(R.drawable.sentinel_e_logo)
            if (screenKey == "create_account") {
                binding.mobileMenuButton.contentDescription = "Volver"
                binding.mobileMenuButton.setImageResource(android.R.drawable.ic_media_previous)
                binding.mobileMenuButton.setOnClickListener { findNavController().popBackStack() }
                configureCreateAccountMobile()
            } else {
                binding.mobileMenuButton.setImageResource(R.drawable.ic_menu_mobile)
                binding.mobileMenuButton.contentDescription = "Abrir menú de navegación"
                binding.mobileMenuButton.setOnClickListener { showNavigationMenu(it) }
                configureMobileContent(imageResId, screenKey)
            }
        } else {
            binding.mobileFrameLayout.visibility = View.GONE
            binding.figmaFrameImage.visibility = View.VISIBLE
            configureDesktopTapNavigation(screenKey)
        }
    }

    private fun contentDescription(): String =
        requireArguments().getString(ARG_CONTENT_DESCRIPTION)
            ?: getString(R.string.sentinel_e_design_frame)

    private fun configureMobileContent(imageResId: Int, screenKey: String) {
        val source = BitmapFactory.decodeResource(resources, imageResId)
            ?: error("Could not decode Figma frame: $screenKey")
        sourceBitmap = source
        binding.mobileFrameImage.contentDescription = contentDescription()
        binding.mobileFrameContent.removeAllViews()

        val cards = mobileCards(screenKey)
        if (cards == null) {
            val content = crop(source, CONTENT_LEFT, CONTENT_TOP, source.width - CONTENT_LEFT,
                source.height - CONTENT_TOP)
            binding.mobileFrameImage.layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            binding.mobileFrameImage.adjustViewBounds = true
            binding.mobileFrameImage.scaleType = ImageView.ScaleType.FIT_CENTER
            binding.mobileFrameImage.setImageBitmap(content)
            configureMobileImageTap(screenKey, content)
        } else {
            binding.mobileFrameImage.visibility = View.GONE
            cards.forEach { card ->
                val cardImage = ImageView(requireContext()).apply {
                    layoutParams = LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                    ).also { it.bottomMargin = dp(8) }
                    adjustViewBounds = true
                    scaleType = ImageView.ScaleType.FIT_CENTER
                    contentDescription = card.description
                    setImageBitmap(crop(source, card.left, card.top, card.width, card.height))
                    card.destinationId?.let { id -> setOnClickListener { navigate(id) } }
                }
                binding.mobileFrameContent.addView(cardImage)
            }
        }
    }

    private fun configureCreateAccountMobile() {
        binding.mobileFrameContent.removeAllViews()
        val card = MaterialCardView(requireContext()).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).also {
                it.leftMargin = dp(4)
                it.rightMargin = dp(4)
                it.bottomMargin = dp(16)
            }
            radius = dp(20).toFloat()
            setCardBackgroundColor(Color.parseColor("#F7F9FC"))
            strokeColor = Color.parseColor("#242424")
            strokeWidth = dp(1)
            cardElevation = 0f
        }
        val content = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(20), dp(18), dp(20))
        }
        val heading = TextView(requireContext()).apply {
            text = "Crear Cuenta"
            setTextColor(Color.BLACK)
            textSize = 24f
            typeface = resources.getFont(R.font.montserrat)
            gravity = android.view.Gravity.CENTER
        }
        content.addView(heading, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ))
        val subtitle = TextView(requireContext()).apply {
            text = "Regístrate para acceder a todas las funciones y recibir asistencia en situaciones de emergencia"
            setTextColor(Color.parseColor("#333333"))
            textSize = 13f
            gravity = android.view.Gravity.CENTER
            setPadding(0, dp(4), 0, dp(12))
        }
        content.addView(subtitle)

        listOf(
            "CURP" to InputType.TYPE_CLASS_TEXT,
            "Fecha de Nacimiento" to (InputType.TYPE_CLASS_DATETIME or InputType.TYPE_DATETIME_VARIATION_DATE),
            "Nombre(s)" to (InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_WORDS),
            "Apellido Paterno" to (InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_WORDS),
            "Apellido Materno" to (InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_WORDS),
            "Número Telefónico" to InputType.TYPE_CLASS_PHONE,
            "Correo Electrónico" to (InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS)
        ).forEach { (label, inputType) ->
            content.addView(createAccountField(label, inputType))
        }

        val submit = MaterialButton(requireContext()).apply {
            text = "Crear Cuenta"
            isAllCaps = false
            textSize = 15f
            setTextColor(Color.WHITE)
            backgroundTintList = android.content.res.ColorStateList.valueOf(Color.parseColor("#1E5AA8"))
            cornerRadius = dp(8)
            minHeight = dp(50)
        }
        content.addView(submit, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ).also { it.topMargin = dp(12) })
        card.addView(content)
        binding.mobileFrameContent.addView(card)
    }

    private fun createAccountField(label: String, inputType: Int): TextInputLayout {
        val field = TextInputLayout(requireContext()).apply {
            hint = label
            boxBackgroundMode = TextInputLayout.BOX_BACKGROUND_OUTLINE
            boxStrokeColor = Color.parseColor("#656565")
            setBoxCornerRadii(dp(9).toFloat(), dp(9).toFloat(), dp(9).toFloat(), dp(9).toFloat())
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).also { it.topMargin = dp(8) }
        }
        val input = TextInputEditText(requireContext()).apply {
            this.inputType = inputType
            textSize = 14f
            minHeight = dp(52)
            maxLines = 1
            setTextColor(Color.parseColor("#263746"))
        }
        field.addView(input)
        return field
    }

    private fun configureMobileImageTap(screenKey: String, bitmap: Bitmap) {
        val detector = GestureDetector(requireContext(), object : GestureDetector.SimpleOnGestureListener() {
            override fun onDown(e: MotionEvent): Boolean = true

            override fun onSingleTapUp(e: MotionEvent): Boolean {
                val scale = binding.mobileFrameImage.width.toFloat() / bitmap.width
                if (scale <= 0f) return false
                val x = CONTENT_LEFT + e.x / scale
                val y = CONTENT_TOP + e.y / scale
                routeFor(screenKey, x, y)?.let(::navigate)
                return true
            }
        })
        binding.mobileFrameImage.setOnTouchListener { _, event -> detector.onTouchEvent(event) }
    }

    private fun configureDesktopTapNavigation(screenKey: String) {
        binding.figmaFrameImage.setOnTouchListener { image, event ->
            if (event.action == MotionEvent.ACTION_UP) {
                val drawable = binding.figmaFrameImage.drawable
                if (drawable != null && image.width > 0 && image.height > 0) {
                    val scale = minOf(
                        image.width.toFloat() / drawable.intrinsicWidth,
                        image.height.toFloat() / drawable.intrinsicHeight
                    )
                    val offsetX = (image.width - drawable.intrinsicWidth * scale) / 2f
                    val offsetY = (image.height - drawable.intrinsicHeight * scale) / 2f
                    val x = (event.x - offsetX) / scale
                    val y = (event.y - offsetY) / scale
                    routeFor(screenKey, x, y)?.let(::navigate)
                }
            }
            true
        }
    }

    private fun mobileCards(screenKey: String): List<MobileCard>? = when (screenKey) {
        "emergency_types" -> listOf(
            MobileCard(440, 124, 958, 114, description = "Recordatorio de seguridad"),
            MobileCard(455, 261, 439, 235, R.id.highRiverFragment, "Río Alto"),
            MobileCard(927, 261, 438, 235, R.id.landslideFragment, "Derrumbes"),
            MobileCard(455, 512, 439, 237, R.id.lightningStormFragment, "Tormentas eléctricas"),
            MobileCard(927, 512, 438, 237, R.id.floodsFragment, "Inundaciones"),
            MobileCard(455, 764, 439, 236, R.id.wildfiresFragment, "Incendios")
        )
        "emergency_teams" -> listOf(
            MobileCard(440, 147, 465, 249, R.id.redCrossFragment, "Cruz Roja"),
            MobileCard(936, 147, 464, 250, R.id.firefightersFragment, "Bomberos"),
            MobileCard(440, 435, 465, 251, R.id.policeFragment, "Policía"),
            MobileCard(936, 435, 464, 251, R.id.civilProtectionFragment, "Protección Civil"),
            MobileCard(440, 731, 465, 252, R.id.medicalServicesFragment, "Servicios Médicos")
        )
        "more_information" -> listOf(
            MobileCard(442, 239, 465, 199, R.id.userGuideFragment, "Modo de uso"),
            MobileCard(942, 239, 465, 199, R.id.termsConditionsFragment, "Términos y condiciones"),
            MobileCard(442, 524, 465, 200, R.id.emergencyTeamsFragment, "Equipos de emergencia"),
            MobileCard(942, 524, 465, 200, R.id.emergencyTypesFragment, "Tipos de emergencia"),
            MobileCard(502, 787, 835, 147, description = "Recordatorio de emergencia")
        )
        "menu" -> listOf(
            MobileCard(450, 177, 331, 191, R.id.emergencyTypesFragment, "Nivel de riesgo"),
            MobileCard(450, 436, 331, 192, description = "Clima actual"),
            MobileCard(450, 696, 331, 194, R.id.gpsFragment, "Mi ubicación"),
            MobileCard(850, 134, 560, 846, R.id.gpsFragment, "Mapa de la zona")
        )
        "lightning_storm" -> listOf(
            MobileCard(408, 124, 327, 220, description = "Nivel actual del río"),
            MobileCard(736, 124, 332, 220, description = "Tendencia de la tormenta"),
            MobileCard(1070, 124, 358, 488, description = "Qué es y cómo actuar"),
            MobileCard(408, 350, 660, 260, description = "Recomendaciones importantes"),
            MobileCard(408, 618, 389, 394, description = "Niveles de riesgo"),
            MobileCard(802, 618, 626, 394, description = "Mapa de riesgo")
        )
        "profile" -> listOf(
            MobileCard(437, 145, 282, 490, description = "Perfil y estado de cuenta"),
            MobileCard(719, 145, 688, 490, description = "Información personal"),
            MobileCard(434, 664, 458, 239, description = "Información médica"),
            MobileCard(948, 664, 459, 239, description = "Contacto de emergencia"),
            MobileCard(413, 930, 218, 53, R.id.editProfileFragment, "Editar perfil"),
            MobileCard(642, 930, 323, 53, R.id.updateInformationFragment, "Actualizar información"),
            MobileCard(1174, 930, 232, 53, R.id.loginFragment, "Cerrar sesión")
        )
        else -> null
    }

    private fun crop(bitmap: Bitmap, left: Int, top: Int, width: Int, height: Int): Bitmap {
        val safeLeft = left.coerceIn(0, bitmap.width - 1)
        val safeTop = top.coerceIn(0, bitmap.height - 1)
        val safeWidth = width.coerceAtMost(bitmap.width - safeLeft)
        val safeHeight = height.coerceAtMost(bitmap.height - safeTop)
        return Bitmap.createBitmap(bitmap, safeLeft, safeTop, safeWidth, safeHeight)
    }

    private fun showNavigationMenu(anchor: View) {
        val menu = PopupMenu(requireContext(), anchor)
        val destinations = listOf(
            "Inicio" to R.id.menuFragment,
            "Ubicación" to R.id.gpsFragment,
            "Emergencia (SOS)" to R.id.emergencyCallFragment,
            "Perfil" to R.id.profileFragment,
            "Información" to R.id.moreInformationFragment,
            "Chatbot" to R.id.chatbotFragment,
            "Equipos de emergencia" to R.id.emergencyTeamsFragment,
            "Tipos de emergencia" to R.id.emergencyTypesFragment,
            "Ajustes" to R.id.settingsFragment,
            "Protección Civil" to R.id.civilProtectionFragment,
            "Derrumbes" to R.id.landslideFragment,
            "Río Alto" to R.id.highRiverFragment,
            "Servicios Médicos" to R.id.medicalServicesFragment,
            "Inundaciones" to R.id.floodsFragment,
            "Incendios" to R.id.wildfiresFragment,
            "Tormenta Eléctrica" to R.id.lightningStormFragment,
            "Policía" to R.id.policeFragment,
            "Bomberos" to R.id.firefightersFragment,
            "Cruz Roja" to R.id.redCrossFragment,
            "Editar perfil" to R.id.editProfileFragment,
            "Actualizar información" to R.id.updateInformationFragment,
            "Modo de uso" to R.id.userGuideFragment,
            "Términos y condiciones" to R.id.termsConditionsFragment
        )
        destinations.forEachIndexed { index, item -> menu.menu.add(0, item.second, index, item.first) }
        menu.setOnMenuItemClickListener { item ->
            navigate(item.itemId)
            true
        }
        menu.show()
    }

    private fun screenTitle(screenKey: String): String = when (screenKey) {
        "menu" -> "Sierra Norte de Puebla"
        "gps" -> "Ubicación"
        "emergency_call" -> "Emergencia (SOS)"
        "profile" -> "Perfil"
        "more_information" -> "Información"
        "chatbot" -> "Chatbot"
        "emergency_teams" -> "Equipos de emergencia"
        "emergency_types" -> "Tipos de emergencia"
        "settings" -> "Ajustes"
        "civil_protection" -> "Protección Civil"
        "landslide" -> "Derrumbes"
        "high_river" -> "Río Alto"
        "medical_services" -> "Servicios Médicos"
        "floods" -> "Inundaciones"
        "wildfires" -> "Incendios"
        "lightning_storm" -> "Tormenta Eléctrica"
        "police" -> "Policía"
        "firefighters" -> "Bomberos"
        "red_cross" -> "Cruz Roja"
        "terms_conditions" -> "Términos y condiciones"
        "edit_profile" -> "Editar perfil"
        "update_information" -> "Actualizar información"
        "user_guide" -> "Modo de uso"
        else -> "SENTINEL-E"
    }

    private fun navigate(destinationId: Int) {
        val controller = findNavController()
        if (controller.currentDestination?.id == destinationId) return
        if (destinationId == R.id.loginFragment) {
            controller.navigate(
                destinationId,
                null,
                NavOptions.Builder().setPopUpTo(R.id.nav_graph, true).build()
            )
        } else {
            controller.navigate(destinationId)
        }
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    private fun routeFor(screenKey: String, x: Float, y: Float): Int? {
        if (screenKey == "emergency_types" && x >= 400f) {
            return when {
                x in 440f..900f && y in 250f..505f -> R.id.highRiverFragment
                x in 920f..1380f && y in 250f..505f -> R.id.landslideFragment
                x in 440f..900f && y in 505f..760f -> R.id.lightningStormFragment
                x in 920f..1380f && y in 505f..760f -> R.id.floodsFragment
                x in 440f..900f && y in 760f..1024f -> R.id.wildfiresFragment
                else -> null
            }
        }
        if (screenKey == "more_information" && x >= 400f) {
            return when {
                x in 430f..920f && y in 220f..455f -> R.id.userGuideFragment
                x in 930f..1410f && y in 220f..455f -> R.id.termsConditionsFragment
                x in 430f..920f && y in 500f..750f -> R.id.emergencyTeamsFragment
                x in 930f..1410f && y in 500f..750f -> R.id.emergencyTypesFragment
                else -> null
            }
        }
        if (screenKey == "emergency_teams" && x >= 400f) {
            return when {
                x in 430f..920f && y in 130f..410f -> R.id.redCrossFragment
                x in 925f..1410f && y in 130f..410f -> R.id.firefightersFragment
                x in 430f..920f && y in 420f..700f -> R.id.policeFragment
                x in 925f..1410f && y in 420f..700f -> R.id.civilProtectionFragment
                x in 430f..920f && y in 710f..1024f -> R.id.medicalServicesFragment
                else -> null
            }
        }
        if (screenKey == "profile" && y >= 920f) {
            return when {
                x in 400f..635f -> R.id.editProfileFragment
                x in 635f..980f -> R.id.updateInformationFragment
                x in 1150f..1440f -> R.id.loginFragment
                else -> null
            }
        }
        if (screenKey == "settings" && x >= 400f) {
            return when {
                y in 470f..550f -> R.id.profileFragment
                y in 550f..635f -> R.id.loginFragment
                y in 945f..990f -> R.id.termsConditionsFragment
                else -> null
            }
        }
        if (x >= 400f) return null
        return when (y) {
            in 0f..270f -> R.id.menuFragment
            in 270f..352f -> R.id.gpsFragment
            in 352f..432f -> R.id.emergencyCallFragment
            in 432f..512f -> R.id.profileFragment
            in 512f..592f -> R.id.moreInformationFragment
            in 592f..672f -> R.id.chatbotFragment
            in 746f..826f -> R.id.emergencyTeamsFragment
            in 826f..906f -> R.id.emergencyTypesFragment
            in 906f..990f -> R.id.settingsFragment
            else -> null
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        sourceBitmap = null
        _binding = null
    }

    private data class MobileCard(
        val left: Int,
        val top: Int,
        val width: Int,
        val height: Int,
        val destinationId: Int? = null,
        val description: String
    )

    companion object {
        const val ARG_IMAGE_RESOURCE = "imageResourceName"
        const val ARG_CONTENT_DESCRIPTION = "contentDescription"
        private const val PHONE_BREAKPOINT_DP = 600
        private const val CONTENT_LEFT = 400
        private const val CONTENT_TOP = 112
    }
}
