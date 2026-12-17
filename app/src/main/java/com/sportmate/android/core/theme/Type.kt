package com.sportmate.android.core.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.sportmate.android.R

private const val DISPLAY_LARGE_SIZE_SP = 48
private const val DISPLAY_LARGE_LINE_HEIGHT_SP = 54

private const val DISPLAY_MEDIUM_SIZE_SP = 40
private const val DISPLAY_MEDIUM_LINE_HEIGHT_SP = 46

private const val DISPLAY_SMALL_SIZE_SP = 34
private const val DISPLAY_SMALL_LINE_HEIGHT_SP = 40

private const val HEADLINE_LARGE_SIZE_SP = 30
private const val HEADLINE_LARGE_LINE_HEIGHT_SP = 36

private const val HEADLINE_MEDIUM_SIZE_SP = 26
private const val HEADLINE_MEDIUM_LINE_HEIGHT_SP = 32

private const val HEADLINE_SMALL_SIZE_SP = 22
private const val HEADLINE_SMALL_LINE_HEIGHT_SP = 28

private const val TITLE_LARGE_SIZE_SP = 20
private const val TITLE_LARGE_LINE_HEIGHT_SP = 26

private const val TITLE_MEDIUM_SIZE_SP = 16
private const val TITLE_MEDIUM_LINE_HEIGHT_SP = 22

private const val TITLE_SMALL_SIZE_SP = 14
private const val TITLE_SMALL_LINE_HEIGHT_SP = 20

private const val BODY_LARGE_SIZE_SP = 16
private const val BODY_LARGE_LINE_HEIGHT_SP = 24

private const val BODY_MEDIUM_SIZE_SP = 14
private const val BODY_MEDIUM_LINE_HEIGHT_SP = 20

private const val BODY_SMALL_SIZE_SP = 12
private const val BODY_SMALL_LINE_HEIGHT_SP = 18

private const val LABEL_LARGE_SIZE_SP = 14
private const val LABEL_LARGE_LINE_HEIGHT_SP = 20

private const val LABEL_MEDIUM_SIZE_SP = 12
private const val LABEL_MEDIUM_LINE_HEIGHT_SP = 16

private const val LABEL_SMALL_SIZE_SP = 11
private const val LABEL_SMALL_LINE_HEIGHT_SP = 16

private val headingFamily = FontFamily(
    Font(
        resId = R.font.manrope_semibold,
        weight = FontWeight.SemiBold,
    ),
    Font(
        resId = R.font.manrope_bold,
        weight = FontWeight.Bold,
    ),
    Font(
        resId = R.font.manrope_extrabold,
        weight = FontWeight.ExtraBold,
    ),
)

private val bodyFamily = FontFamily(
    Font(
        resId = R.font.inter_regular,
        weight = FontWeight.Normal,
    ),
    Font(
        resId = R.font.inter_medium,
        weight = FontWeight.Medium,
    ),
    Font(
        resId = R.font.inter_semibold,
        weight = FontWeight.SemiBold,
    ),
)

internal val SportMateTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = headingFamily,
        fontWeight = FontWeight.ExtraBold,
        fontSize = DISPLAY_LARGE_SIZE_SP.sp,
        lineHeight = DISPLAY_LARGE_LINE_HEIGHT_SP.sp,
    ),
    displayMedium = TextStyle(
        fontFamily = headingFamily,
        fontWeight = FontWeight.Bold,
        fontSize = DISPLAY_MEDIUM_SIZE_SP.sp,
        lineHeight = DISPLAY_MEDIUM_LINE_HEIGHT_SP.sp,
    ),
    displaySmall = TextStyle(
        fontFamily = headingFamily,
        fontWeight = FontWeight.Bold,
        fontSize = DISPLAY_SMALL_SIZE_SP.sp,
        lineHeight = DISPLAY_SMALL_LINE_HEIGHT_SP.sp,
    ),
    headlineLarge = TextStyle(
        fontFamily = headingFamily,
        fontWeight = FontWeight.Bold,
        fontSize = HEADLINE_LARGE_SIZE_SP.sp,
        lineHeight = HEADLINE_LARGE_LINE_HEIGHT_SP.sp,
    ),
    headlineMedium = TextStyle(
        fontFamily = headingFamily,
        fontWeight = FontWeight.Bold,
        fontSize = HEADLINE_MEDIUM_SIZE_SP.sp,
        lineHeight = HEADLINE_MEDIUM_LINE_HEIGHT_SP.sp,
    ),
    headlineSmall = TextStyle(
        fontFamily = headingFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = HEADLINE_SMALL_SIZE_SP.sp,
        lineHeight = HEADLINE_SMALL_LINE_HEIGHT_SP.sp,
    ),
    titleLarge = TextStyle(
        fontFamily = headingFamily,
        fontWeight = FontWeight.Bold,
        fontSize = TITLE_LARGE_SIZE_SP.sp,
        lineHeight = TITLE_LARGE_LINE_HEIGHT_SP.sp,
    ),
    titleMedium = TextStyle(
        fontFamily = headingFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = TITLE_MEDIUM_SIZE_SP.sp,
        lineHeight = TITLE_MEDIUM_LINE_HEIGHT_SP.sp,
    ),
    titleSmall = TextStyle(
        fontFamily = headingFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = TITLE_SMALL_SIZE_SP.sp,
        lineHeight = TITLE_SMALL_LINE_HEIGHT_SP.sp,
    ),
    bodyLarge = TextStyle(
        fontFamily = bodyFamily,
        fontWeight = FontWeight.Normal,
        fontSize = BODY_LARGE_SIZE_SP.sp,
        lineHeight = BODY_LARGE_LINE_HEIGHT_SP.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = bodyFamily,
        fontWeight = FontWeight.Normal,
        fontSize = BODY_MEDIUM_SIZE_SP.sp,
        lineHeight = BODY_MEDIUM_LINE_HEIGHT_SP.sp,
    ),
    bodySmall = TextStyle(
        fontFamily = bodyFamily,
        fontWeight = FontWeight.Normal,
        fontSize = BODY_SMALL_SIZE_SP.sp,
        lineHeight = BODY_SMALL_LINE_HEIGHT_SP.sp,
    ),
    labelLarge = TextStyle(
        fontFamily = bodyFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = LABEL_LARGE_SIZE_SP.sp,
        lineHeight = LABEL_LARGE_LINE_HEIGHT_SP.sp,
    ),
    labelMedium = TextStyle(
        fontFamily = bodyFamily,
        fontWeight = FontWeight.Medium,
        fontSize = LABEL_MEDIUM_SIZE_SP.sp,
        lineHeight = LABEL_MEDIUM_LINE_HEIGHT_SP.sp,
    ),
    labelSmall = TextStyle(
        fontFamily = bodyFamily,
        fontWeight = FontWeight.Medium,
        fontSize = LABEL_SMALL_SIZE_SP.sp,
        lineHeight = LABEL_SMALL_LINE_HEIGHT_SP.sp,
    ),
)
