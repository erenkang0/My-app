package com.erenkang.momentum.ui.theme

import androidx.compose.ui.graphics.Color

/** Selectable accent colors for habits; mid-tone so they read on light and dark. */
val HabitColors = listOf(
    Color(0xFF7C6CF6), // lavanta
    Color(0xFF4D9DE0), // gök mavisi
    Color(0xFF2DC7A6), // turkuaz
    Color(0xFF6FBF73), // yeşil
    Color(0xFFE8B33C), // amber
    Color(0xFFF2854B), // turuncu
    Color(0xFFEC6A9C), // pembe
    Color(0xFFE05D5D), // mercan
)

fun habitColor(index: Int): Color = HabitColors[index.mod(HabitColors.size)]

// Fallback brand scheme (used when dynamic color is disabled).
val BrandPrimaryLight = Color(0xFF5B4CC4)
val BrandOnPrimaryLight = Color(0xFFFFFFFF)
val BrandPrimaryContainerLight = Color(0xFFE5DEFF)
val BrandOnPrimaryContainerLight = Color(0xFF17006B)
val BrandSurfaceLight = Color(0xFFFDF8FF)
val BrandOnSurfaceLight = Color(0xFF1C1B20)

val BrandPrimaryDark = Color(0xFFC7BFFF)
val BrandOnPrimaryDark = Color(0xFF2C2276)
val BrandPrimaryContainerDark = Color(0xFF433A8E)
val BrandOnPrimaryContainerDark = Color(0xFFE5DEFF)
val BrandSurfaceDark = Color(0xFF141318)
val BrandOnSurfaceDark = Color(0xFFE6E1E9)
