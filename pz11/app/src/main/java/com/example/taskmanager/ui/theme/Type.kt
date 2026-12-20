package com.example.taskmanager.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.example.taskmanager.R

/** Шрифт Ubuntu (файлы лежат в res/font) - не входит в набор стандартных шрифтов Android. */
val UbuntuFamily = FontFamily(
    Font(R.font.ubuntu_regular, FontWeight.Normal),
    Font(R.font.ubuntu_medium, FontWeight.Medium),
    Font(R.font.ubuntu_bold, FontWeight.Bold)
)

private val base = Typography()

val AppTypography = Typography(
    displayLarge = base.displayLarge.copy(fontFamily = UbuntuFamily),
    displayMedium = base.displayMedium.copy(fontFamily = UbuntuFamily),
    displaySmall = base.displaySmall.copy(fontFamily = UbuntuFamily),
    headlineLarge = base.headlineLarge.copy(fontFamily = UbuntuFamily),
    headlineMedium = base.headlineMedium.copy(fontFamily = UbuntuFamily),
    headlineSmall = base.headlineSmall.copy(fontFamily = UbuntuFamily),
    titleLarge = base.titleLarge.copy(fontFamily = UbuntuFamily),
    titleMedium = base.titleMedium.copy(fontFamily = UbuntuFamily),
    titleSmall = base.titleSmall.copy(fontFamily = UbuntuFamily),
    bodyLarge = base.bodyLarge.copy(fontFamily = UbuntuFamily),
    bodyMedium = base.bodyMedium.copy(fontFamily = UbuntuFamily),
    bodySmall = base.bodySmall.copy(fontFamily = UbuntuFamily),
    labelLarge = base.labelLarge.copy(fontFamily = UbuntuFamily),
    labelMedium = base.labelMedium.copy(fontFamily = UbuntuFamily),
    labelSmall = base.labelSmall.copy(fontFamily = UbuntuFamily)
)
