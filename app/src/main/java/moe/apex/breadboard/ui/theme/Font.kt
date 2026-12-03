@file:Suppress("ObjectPropertyName")

package moe.apex.breadboard.ui.theme

import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import moe.apex.breadboard.R

private val _GoogleSansFlex = FontFamily(
    fonts = (100..1000 step 100).map { weight ->
        Font(
            resId = R.font.google_sans_flex,
            weight = FontWeight(weight),
            variationSettings = FontVariation.Settings(
                FontVariation.weight(weight)
            )
        )
    }
)

private val _GoogleSansFlexWide = FontFamily(
    Font(
        resId = R.font.google_sans_flex,
        weight = FontWeight(800),
        variationSettings = FontVariation.Settings(
            FontVariation.weight(800),
            FontVariation.width(120f)
        )
    )
)

internal val FontFamily.Companion.GoogleSansFlex: FontFamily
    get() = _GoogleSansFlex

internal val FontFamily.Companion.GoogleSansFlexWide: FontFamily
    get() = _GoogleSansFlexWide
