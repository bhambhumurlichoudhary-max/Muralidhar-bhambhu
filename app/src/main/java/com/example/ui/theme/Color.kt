package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Clean Minimalism Color Palette
val MinimalBg = Color(0xFF0F0F0F)
val MinimalSurface = Color(0xFF161616)
val MinimalBorder = Color(0xFF2D2D2D)
val MinimalAccent = Color(0xFFD0BCFF)
val MinimalOnAccent = Color(0xFF381E72)
val MinimalOnSurface = Color(0xFFE6E1E5)
val MinimalMuted = Color(0xFF938F99)
val MinimalDarkMuted = Color(0xFF49454F)

// Maintain compat colors to avoid breaking UI declarations
val iOSBlack = Color(0xFF000000)
val iOSDarkGray = Color(0xFF0F0F0F) // Map to MinimalBg
val iOSSurface = Color(0xFF161616) // Map to MinimalSurface
val iOSSurfaceVariant = Color(0xFF2D2D2D) // Map to MinimalBorder
val iOSAmber = Color(0xFFD0BCFF) // Map premium accents to MinimalAccent
val iOSBlue = Color(0xFFD0BCFF)
val iOSGreen = Color(0xFF30D158)
val iOSGray = Color(0xFF938F99) // Map to MinimalMuted
val iOSWhite = Color(0xFFE6E1E5) // Map to MinimalOnSurface

// Light theme colors (mapped to complementary light minimalism)
val iOSLightBg = Color(0xFFF4F4F6)
val iOSLightSurface = Color(0xFFFFFFFF)
val iOSLightSurfaceVariant = Color(0xFFE5E5EA)
val iOSLightAccent = Color(0xFF6750A4)
