package moe.apex.breadboard.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// Set of Material typography styles to start with
private val DefaultTypography = Typography(
    bodyLarge = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.2.sp
    ),
    bodyMedium = Typography().bodyMedium.copy(
        fontSize = 15.sp,
        lineHeight = 17.sp
    ),
    bodySmall = Typography().bodySmall.copy(
        fontSize = 14.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.2.sp
    ),
    labelSmall = Typography().labelSmall.copy(
        fontWeight = FontWeight.Black,
        fontSize = 10.sp,
        lineHeight = 10.sp
    ),
    labelMedium = Typography().labelMedium.copy(
        fontSize = 13.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.sp
    ),
    titleMedium = Typography().titleMedium.copy(
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
    ),
    headlineMedium = Typography().headlineMedium.copy(
        fontFamily = FontFamily.GoogleSansFlexWide,
        fontWeight = FontWeight.Normal,
        fontSize = 30.sp
    ),
    headlineSmall = Typography().headlineSmall.copy(
        fontWeight = FontWeight.Bold
    ),
    titleLarge = Typography().titleLarge.copy(
        fontFamily = FontFamily.GoogleSansFlexWide,
        fontWeight = FontWeight.Normal,
    )
)

val Typography.searchField: TextStyle
    get() = bodyLarge.copy(fontSize = 16.sp)

val Typography.prefTitle: TextStyle
    get() = bodyLarge.copy(
        fontSize = 16.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.sp,
        fontWeight = FontWeight.Medium
    )

val SystemTypography = DefaultTypography
val GoogleSansFlexTypography = DefaultTypography.copy(
    displayLarge = DefaultTypography.displayLarge.copy(fontFamily = FontFamily.GoogleSansFlex),
    displayMedium = DefaultTypography.displayMedium.copy(fontFamily = FontFamily.GoogleSansFlex),
    displaySmall = DefaultTypography.displaySmall.copy(fontFamily = FontFamily.GoogleSansFlex),
    //headlineLarge = DefaultTypography.headlineLarge.copy(fontFamily = FontFamily.GoogleSansFlex),
    //headlineMedium = DefaultTypography.headlineMedium.copy(fontFamily = FontFamily.GoogleSansFlex),
    //headlineSmall = DefaultTypography.headlineSmall.copy(fontFamily = FontFamily.GoogleSansFlex),
    //titleLarge = DefaultTypography.titleLarge.copy(fontFamily = FontFamily.GoogleSansFlex),
    titleMedium = DefaultTypography.titleMedium.copy(fontFamily = FontFamily.GoogleSansFlex),
    titleSmall = DefaultTypography.titleSmall.copy(fontFamily = FontFamily.GoogleSansFlex),
    bodyLarge = DefaultTypography.bodyLarge.copy(fontFamily = FontFamily.GoogleSansFlex),
    bodyMedium = DefaultTypography.bodyMedium.copy(fontFamily = FontFamily.GoogleSansFlex),
    bodySmall = DefaultTypography.bodySmall.copy(fontFamily = FontFamily.GoogleSansFlex),
    labelLarge = DefaultTypography.labelLarge.copy(fontFamily = FontFamily.GoogleSansFlex),
    labelMedium = DefaultTypography.labelMedium.copy(fontFamily = FontFamily.GoogleSansFlex),
    //labelSmall = DefaultTypography.labelSmall.copy(fontFamily = FontFamily.GoogleSansFlex)
)
