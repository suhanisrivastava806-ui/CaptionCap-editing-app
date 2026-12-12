package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.SubtitleAlignment
import com.example.model.SubtitleAnimation
import com.example.model.SubtitleBackgroundMode
import com.example.model.SubtitleCue
import com.example.model.SubtitleStyle
import com.example.model.TextEffectPreset
import com.example.ui.theme.StudioCrimson
import com.example.ui.theme.StudioElectricBlue
import com.example.ui.theme.StudioTileBorder

@Composable
fun SubtitleStylePreviewCard(
    style: SubtitleStyle,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val borderColor = if (isSelected) Color.White else StudioTileBorder.copy(alpha = 0.65f)
    val borderWidth = if (isSelected) 2.dp else 1.dp

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(78.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("subtitle_style_${style.id}"),
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFF15161B),
        border = BorderStroke(borderWidth, borderColor)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            val fontFamily = style.fontKey.fontFamily()
            val fontStyle = if (style.isItalic) FontStyle.Italic else FontStyle.Normal
            val prefix = if (style.isUppercase) style.previewPrefix.uppercase() else style.previewPrefix
            val accent = if (style.isUppercase) style.previewAccent.uppercase() else style.previewAccent

            val shadow = if (style.shadowRadius > 0f) {
                Shadow(
                    color = Color.Black.copy(alpha = 0.85f),
                    offset = Offset(1.5f, 2f),
                    blurRadius = style.shadowRadius
                )
            } else null

            val textBrush = style.gradientEndColor?.let { endCol ->
                Brush.linearGradient(listOf(style.textColor, endCol))
            }

            when {
                style.fullBoxPreview || style.backgroundMode == SubtitleBackgroundMode.FULL_PILL -> {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(style.cornerRadiusDp.dp))
                            .background(style.backgroundColor)
                            .padding(horizontal = 14.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = (prefix + accent).trim(),
                            fontFamily = fontFamily,
                            fontStyle = fontStyle,
                            fontWeight = FontWeight.Bold,
                            fontSize = (style.fontSizeSp - 2).coerceIn(14, 20).sp,
                            color = style.textColor,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                style.backgroundMode == SubtitleBackgroundMode.WORD_PILL_ONLY ||
                    style.backgroundMode == SubtitleBackgroundMode.BAR_PLUS_WORD_PILL -> {
                    val containerModifier = if (style.backgroundMode == SubtitleBackgroundMode.BAR_PLUS_WORD_PILL) {
                        Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(style.backgroundColor)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    } else Modifier

                    Row(
                        modifier = containerModifier,
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        if (prefix.isNotEmpty()) {
                            Text(
                                text = prefix,
                                fontFamily = fontFamily,
                                fontStyle = fontStyle,
                                fontWeight = FontWeight.Bold,
                                fontSize = (style.fontSizeSp - 2).coerceIn(13, 19).sp,
                                style = if (textBrush != null) TextStyle(brush = textBrush, shadow = shadow)
                                else TextStyle(color = style.textColor, shadow = shadow),
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(style.cornerRadiusDp.coerceAtMost(10).dp))
                                .background(style.highlightColor)
                                .padding(horizontal = 7.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = accent,
                                fontFamily = fontFamily,
                                fontStyle = fontStyle,
                                fontWeight = FontWeight.Bold,
                                fontSize = (style.fontSizeSp - 2).coerceIn(13, 19).sp,
                                color = style.highlightTextColor,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }

                else -> {
                    val rowBg = if (style.backgroundMode == SubtitleBackgroundMode.TRANSLUCENT_BAR) {
                        Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(style.backgroundColor)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    } else if (style.backgroundMode == SubtitleBackgroundMode.OUTLINE_BOX) {
                        Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .border(1.dp, style.highlightColor, RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    } else Modifier

                    Row(
                        modifier = rowBg,
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        if (prefix.isNotEmpty()) {
                            Text(
                                text = prefix,
                                fontFamily = fontFamily,
                                fontStyle = fontStyle,
                                fontWeight = FontWeight.Bold,
                                fontSize = (style.fontSizeSp - 2).coerceIn(13, 19).sp,
                                style = if (textBrush != null) TextStyle(brush = textBrush, shadow = shadow)
                                else TextStyle(color = style.textColor, shadow = shadow),
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box {
                                if (style.has3dExtrude) {
                                    Text(
                                        text = accent,
                                        fontFamily = fontFamily,
                                        fontStyle = fontStyle,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = (style.fontSizeSp - 1).coerceIn(14, 21).sp,
                                        color = style.strokeColor,
                                        maxLines = 1,
                                        softWrap = false,
                                        modifier = Modifier.offset(x = 2.dp, y = 2.dp)
                                    )
                                }
                                if (style.strokeWidth > 1.5f) {
                                    Text(
                                        text = accent,
                                        fontFamily = fontFamily,
                                        fontStyle = fontStyle,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = (style.fontSizeSp - 1).coerceIn(14, 21).sp,
                                        color = style.strokeColor,
                                        style = TextStyle(
                                            drawStyle = Stroke(
                                                width = style.strokeWidth,
                                                join = StrokeJoin.Round
                                            )
                                        ),
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                                Text(
                                    text = accent,
                                    fontFamily = fontFamily,
                                    fontStyle = fontStyle,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = (style.fontSizeSp - 1).coerceIn(14, 21).sp,
                                    style = if (textBrush != null && style.singleWordPreview) {
                                        TextStyle(brush = textBrush, shadow = shadow)
                                    } else {
                                        TextStyle(
                                            color = if (style.singleWordPreview) style.textColor else style.highlightColor,
                                            shadow = shadow
                                        )
                                    },
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                            if (style.animation == SubtitleAnimation.UNDERLINE_SWEEP) {
                                Box(
                                    modifier = Modifier
                                        .padding(top = 1.dp)
                                        .width(30.dp)
                                        .height(2.5.dp)
                                        .clip(RoundedCornerShape(50))
                                        .background(style.highlightColor)
                                )
                            }
                        }
                    }
                }
            }

            Text(
                text = "#${style.indexNumber}",
                fontSize = 9.sp,
                color = if (isSelected) StudioElectricBlue else Color.White.copy(alpha = 0.28f),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(2.dp)
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LiveSubtitleOverlay(
    cue: SubtitleCue?,
    currentPositionMs: Long,
    style: SubtitleStyle,
    textEffect: TextEffectPreset? = null,
    previewWidthDp: Float = 300f,
    showDualTranslation: Boolean = true,
    modifier: Modifier = Modifier
) {
    if (cue == null) return

    val activeEffect = textEffect?.takeIf { it.id != "fx_none" }
    val scale = (previewWidthDp / 300f).coerceIn(0.56f, 1.35f)
    val scaledFontSp = (style.fontSizeSp * scale).coerceIn(11f, 38f).sp
    val fontFamily = (activeEffect?.fontKey?.takeIf { style.fontKey == com.example.model.SubtitleFontKey.SANS_BOLD } ?: style.fontKey).fontFamily()
    val fontStyle = if (style.isItalic) FontStyle.Italic else FontStyle.Normal

    val horizontalAlign = when (style.alignment) {
        SubtitleAlignment.START -> Arrangement.Start
        SubtitleAlignment.CENTER -> Arrangement.Center
        SubtitleAlignment.END -> Arrangement.End
    }
    val columnAlign = when (style.alignment) {
        SubtitleAlignment.START -> Alignment.Start
        SubtitleAlignment.CENTER -> Alignment.CenterHorizontally
        SubtitleAlignment.END -> Alignment.End
    }

    val padH = (10f * scale).dp
    val padV = (5f * scale).dp
    val containerBgModifier = when (style.backgroundMode) {
        SubtitleBackgroundMode.FULL_PILL,
        SubtitleBackgroundMode.TRANSLUCENT_BAR,
        SubtitleBackgroundMode.BAR_PLUS_WORD_PILL -> Modifier
            .clip(RoundedCornerShape((style.cornerRadiusDp * scale).dp))
            .background(style.backgroundColor)
            .padding(horizontal = padH, vertical = padV)

        SubtitleBackgroundMode.OUTLINE_BOX -> Modifier
            .clip(RoundedCornerShape((style.cornerRadiusDp * scale).dp))
            .background(style.backgroundColor)
            .border(1.5.dp, activeEffect?.glowColor ?: style.highlightColor, RoundedCornerShape((style.cornerRadiusDp * scale).dp))
            .padding(horizontal = padH, vertical = padV)

        else -> Modifier.padding(horizontal = (6f * scale).dp, vertical = (3f * scale).dp)
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = (8f * scale).dp),
        horizontalAlignment = columnAlign
    ) {
        Box(modifier = containerBgModifier) {
            FlowRow(
                horizontalArrangement = horizontalAlign,
                verticalArrangement = Arrangement.spacedBy((3f * scale).dp)
            ) {
                cue.words.forEachIndexed { idx, word ->
                    val isSpokenNow = currentPositionMs in word.startMs..word.endMs
                    val alreadySpoken = currentPositionMs >= word.startMs
                    if (style.animation == SubtitleAnimation.TYPEWRITER && !alreadySpoken && idx > 0) {
                        return@forEachIndexed
                    }

                    val wordScale by animateFloatAsState(
                        targetValue = when {
                            isSpokenNow && (style.animation == SubtitleAnimation.POP_SCALE || style.animation == SubtitleAnimation.BOUNCE) -> 1.12f
                            else -> 1f
                        },
                        animationSpec = spring(dampingRatio = 0.65f, stiffness = 500f),
                        label = "wordScale"
                    )

                    val useWordPill = isSpokenNow && (
                        style.backgroundMode == SubtitleBackgroundMode.BAR_PLUS_WORD_PILL ||
                            style.backgroundMode == SubtitleBackgroundMode.WORD_PILL_ONLY ||
                            style.animation == SubtitleAnimation.WORD_HIGHLIGHT_PILL
                        )

                    val baseColor = activeEffect?.primaryColor ?: style.textColor
                    val activeHighlight = activeEffect?.glowColor ?: style.highlightColor
                    val wordTextColor = when {
                        useWordPill -> style.highlightTextColor
                        isSpokenNow -> activeHighlight
                        style.animation == SubtitleAnimation.KARAOKE_SWEEP && alreadySpoken -> activeHighlight
                        else -> baseColor
                    }

                    val displayWord = if (style.isUppercase) word.text.uppercase() else word.text
                    val shadow = when {
                        useWordPill -> null
                        activeEffect?.glowColor != null -> Shadow(
                            color = activeEffect.glowColor.copy(alpha = 0.95f),
                            offset = Offset(0f, 0f),
                            blurRadius = 20f * scale
                        )
                        style.shadowRadius > 0f -> Shadow(
                            color = Color.Black.copy(alpha = 0.9f),
                            offset = Offset(1.5f, 2f),
                            blurRadius = style.shadowRadius * scale
                        )
                        else -> null
                    }

                    val gradientStops = when {
                        useWordPill -> null
                        activeEffect?.secondaryColor != null -> listOfNotNull(
                            activeEffect.primaryColor,
                            activeEffect.secondaryColor,
                            activeEffect.tertiaryColor
                        )
                        !isSpokenNow && style.gradientEndColor != null -> listOf(style.textColor, style.gradientEndColor)
                        else -> null
                    }
                    val textBrush = gradientStops?.let { Brush.linearGradient(it) }

                    val use3d = (style.has3dExtrude || (activeEffect?.has3dExtrude == true)) && !useWordPill
                    val useRgbGlitch = (activeEffect?.hasRgbGlitch == true) && !useWordPill
                    val strokeW = maxOf(style.strokeWidth, activeEffect?.strokeWidth ?: 0f)
                    val strokeCol = activeEffect?.strokeColor ?: style.strokeColor

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .padding(horizontal = (2f * scale).dp)
                            .scale(wordScale)
                    ) {
                        Box(
                            modifier = if (useWordPill) {
                                Modifier
                                    .clip(RoundedCornerShape((6f * scale).dp))
                                    .background(style.highlightColor)
                                    .padding(horizontal = (5f * scale).dp, vertical = (1f * scale).dp)
                            } else Modifier.padding(horizontal = 1.dp, vertical = 1.dp)
                        ) {
                            if (useRgbGlitch) {
                                Text(
                                    text = displayWord,
                                    fontFamily = fontFamily,
                                    fontStyle = fontStyle,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = scaledFontSp,
                                    color = Color(0xFF22D3EE).copy(alpha = 0.85f),
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.offset(x = (-1.8f * scale).dp, y = (-0.8f * scale).dp)
                                )
                                Text(
                                    text = displayWord,
                                    fontFamily = fontFamily,
                                    fontStyle = fontStyle,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = scaledFontSp,
                                    color = Color(0xFFF43F5E).copy(alpha = 0.85f),
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.offset(x = (1.8f * scale).dp, y = (0.8f * scale).dp)
                                )
                            }
                            if (use3d) {
                                Text(
                                    text = displayWord,
                                    fontFamily = fontFamily,
                                    fontStyle = fontStyle,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = scaledFontSp,
                                    color = strokeCol,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.offset(x = (2f * scale).dp, y = (2f * scale).dp)
                                )
                            }
                            if (strokeW > 1.5f && !useWordPill) {
                                Text(
                                    text = displayWord,
                                    fontFamily = fontFamily,
                                    fontStyle = fontStyle,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = scaledFontSp,
                                    color = strokeCol,
                                    maxLines = 1,
                                    softWrap = false,
                                    style = TextStyle(
                                        drawStyle = Stroke(
                                            width = strokeW * scale,
                                            join = StrokeJoin.Round
                                        )
                                    )
                                )
                            }
                            Text(
                                text = displayWord,
                                fontFamily = fontFamily,
                                fontStyle = fontStyle,
                                fontWeight = FontWeight.Bold,
                                fontSize = scaledFontSp,
                                maxLines = 1,
                                softWrap = false,
                                style = if (textBrush != null) {
                                    TextStyle(brush = textBrush, shadow = shadow)
                                } else {
                                    TextStyle(color = wordTextColor, shadow = shadow)
                                }
                            )

                            if (isSpokenNow && activeEffect?.particleSymbol != null) {
                                Text(
                                    text = activeEffect.particleSymbol,
                                    fontSize = (9f * scale).coerceAtLeast(7f).sp,
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .offset(x = (4f * scale).dp, y = (-4f * scale).dp)
                                )
                            }
                        }

                        if (isSpokenNow && style.animation == SubtitleAnimation.UNDERLINE_SWEEP) {
                            Box(
                                modifier = Modifier
                                    .padding(top = 1.dp)
                                    .width((24f * scale).dp)
                                    .height((2.5f * scale).dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(activeHighlight)
                            )
                        }
                    }
                }
            }
        }

        if (showDualTranslation && !cue.translatedText.isNullOrBlank()) {
            Text(
                text = cue.translatedText,
                fontSize = (11f * scale).coerceIn(9f, 15f).sp,
                color = Color.White.copy(alpha = 0.88f),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .padding(top = (3f * scale).dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color.Black.copy(alpha = 0.6f))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            )
        }
    }
}

@Composable
fun TextEffectPreviewTile(
    effect: TextEffectPreset,
    isSelected: Boolean,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("text_effect_${effect.id}"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(74.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(effect.bgTint)
                .border(
                    width = if (isSelected) 2.dp else 1.dp,
                    color = if (isSelected) StudioCrimson else Color.White.copy(alpha = 0.08f),
                    shape = RoundedCornerShape(10.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            if (effect.glowColor != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.75f)
                        .height(32.dp)
                        .background(
                            Brush.radialGradient(
                                listOf(effect.glowColor.copy(alpha = 0.35f), Color.Transparent)
                            )
                        )
                )
            }

            val stops = listOfNotNull(effect.primaryColor, effect.secondaryColor, effect.tertiaryColor)
            val brush = if (stops.size >= 2) Brush.linearGradient(stops) else null
            val fontFamily = effect.fontKey.fontFamily()
            val glowShadow = effect.glowColor?.let {
                Shadow(color = it, offset = Offset(0f, 0f), blurRadius = 16f)
            } ?: Shadow(color = Color.Black, offset = Offset(1f, 2f), blurRadius = 4f)

            Box(contentAlignment = Alignment.Center) {
                if (effect.hasRgbGlitch) {
                    Text(
                        text = effect.sampleText,
                        fontFamily = fontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 20.sp,
                        color = Color(0xFF22D3EE).copy(alpha = 0.85f),
                        modifier = Modifier.offset(x = (-1.6).dp, y = (-0.8).dp)
                    )
                    Text(
                        text = effect.sampleText,
                        fontFamily = fontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 20.sp,
                        color = Color(0xFFF43F5E).copy(alpha = 0.85f),
                        modifier = Modifier.offset(x = 1.6.dp, y = 0.8.dp)
                    )
                }
                if (effect.has3dExtrude) {
                    Text(
                        text = effect.sampleText,
                        fontFamily = fontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 20.sp,
                        color = effect.strokeColor,
                        modifier = Modifier.offset(x = 2.dp, y = 2.dp)
                    )
                }
                if (effect.strokeWidth > 1.5f) {
                    Text(
                        text = effect.sampleText,
                        fontFamily = fontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 20.sp,
                        color = effect.strokeColor,
                        style = TextStyle(
                            drawStyle = Stroke(width = effect.strokeWidth, join = StrokeJoin.Round)
                        )
                    )
                }
                Text(
                    text = effect.sampleText,
                    fontFamily = fontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 20.sp,
                    style = if (brush != null) {
                        TextStyle(brush = brush, shadow = glowShadow)
                    } else {
                        TextStyle(color = effect.primaryColor, shadow = glowShadow)
                    }
                )
            }

            effect.particleSymbol?.let { sym ->
                Text(
                    text = sym,
                    fontSize = 10.sp,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(5.dp)
                )
            }

            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(3.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onToggleFavorite)
                    .padding(3.dp)
            ) {
                Text(
                    text = if (isFavorite) "★" else "☆",
                    fontSize = 11.sp,
                    color = if (isFavorite) Color(0xFFFACC15) else Color.White.copy(alpha = 0.35f)
                )
            }
        }
        Text(
            text = effect.name,
            fontSize = 10.sp,
            color = if (isSelected) Color.White else Color(0xFF9CA3AF),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)
        )
    }
}
