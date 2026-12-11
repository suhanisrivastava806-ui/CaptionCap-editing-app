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
import androidx.compose.foundation.layout.padding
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
                            fontSize = (style.fontSizeSp - 2).coerceIn(14, 21).sp,
                            color = style.textColor,
                            maxLines = 1,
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
                                fontSize = (style.fontSizeSp - 2).coerceIn(13, 20).sp,
                                color = style.textColor,
                                style = TextStyle(shadow = shadow),
                                maxLines = 1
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
                                fontSize = (style.fontSizeSp - 2).coerceIn(13, 20).sp,
                                color = style.highlightTextColor,
                                maxLines = 1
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
                                fontSize = (style.fontSizeSp - 2).coerceIn(14, 21).sp,
                                color = style.textColor,
                                style = TextStyle(shadow = shadow),
                                maxLines = 1
                            )
                        }
                        Box {
                            if (style.strokeWidth > 1.5f) {
                                Text(
                                    text = accent,
                                    fontFamily = fontFamily,
                                    fontStyle = fontStyle,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = (style.fontSizeSp - 1).coerceIn(14, 22).sp,
                                    color = style.strokeColor,
                                    style = TextStyle(
                                        drawStyle = Stroke(
                                            width = style.strokeWidth,
                                            join = StrokeJoin.Round
                                        )
                                    ),
                                    maxLines = 1
                                )
                            }
                            Text(
                                text = accent,
                                fontFamily = fontFamily,
                                fontStyle = fontStyle,
                                fontWeight = FontWeight.Bold,
                                fontSize = (style.fontSizeSp - 1).coerceIn(14, 22).sp,
                                color = if (style.singleWordPreview) style.textColor else style.highlightColor,
                                style = TextStyle(shadow = shadow),
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // Tiny index indicator for browsing 1,088 styles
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
    showDualTranslation: Boolean = true,
    modifier: Modifier = Modifier
) {
    if (cue == null) return

    val fontFamily = style.fontKey.fontFamily()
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

    val containerBgModifier = when (style.backgroundMode) {
        SubtitleBackgroundMode.FULL_PILL,
        SubtitleBackgroundMode.TRANSLUCENT_BAR,
        SubtitleBackgroundMode.BAR_PLUS_WORD_PILL -> Modifier
            .clip(RoundedCornerShape(style.cornerRadiusDp.dp))
            .background(style.backgroundColor)
            .padding(horizontal = 12.dp, vertical = 7.dp)

        SubtitleBackgroundMode.OUTLINE_BOX -> Modifier
            .clip(RoundedCornerShape(style.cornerRadiusDp.dp))
            .background(style.backgroundColor)
            .border(1.5.dp, style.highlightColor, RoundedCornerShape(style.cornerRadiusDp.dp))
            .padding(horizontal = 12.dp, vertical = 7.dp)

        else -> Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp),
        horizontalAlignment = columnAlign
    ) {
        Box(modifier = containerBgModifier) {
            FlowRow(
                horizontalArrangement = horizontalAlign,
                verticalArrangement = Arrangement.spacedBy(4.dp)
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

                    val wordTextColor = when {
                        useWordPill -> style.highlightTextColor
                        isSpokenNow -> style.highlightColor
                        style.animation == SubtitleAnimation.KARAOKE_SWEEP && alreadySpoken -> style.highlightColor
                        else -> style.textColor
                    }

                    val displayWord = if (style.isUppercase) word.text.uppercase() else word.text
                    val shadow = if (style.shadowRadius > 0f && !useWordPill) {
                        Shadow(
                            color = Color.Black.copy(alpha = 0.88f),
                            offset = Offset(1.5f, 2.5f),
                            blurRadius = style.shadowRadius
                        )
                    } else null

                    Box(
                        modifier = Modifier
                            .padding(horizontal = 2.dp)
                            .scale(wordScale)
                            .then(
                                if (useWordPill) {
                                    Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(style.highlightColor)
                                        .padding(horizontal = 6.dp, vertical = 1.dp)
                                } else Modifier.padding(horizontal = 1.dp, vertical = 1.dp)
                            )
                    ) {
                        if (style.strokeWidth > 1.5f && !useWordPill) {
                            Text(
                                text = displayWord,
                                fontFamily = fontFamily,
                                fontStyle = fontStyle,
                                fontWeight = FontWeight.Bold,
                                fontSize = style.fontSizeSp.sp,
                                color = style.strokeColor,
                                style = TextStyle(
                                    drawStyle = Stroke(
                                        width = style.strokeWidth,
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
                            fontSize = style.fontSizeSp.sp,
                            color = wordTextColor,
                            style = TextStyle(shadow = shadow)
                        )
                    }
                }
            }
        }

        if (showDualTranslation && !cue.translatedText.isNullOrBlank()) {
            Text(
                text = cue.translatedText,
                fontSize = 12.sp,
                color = Color.White.copy(alpha = 0.85f),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .padding(top = 4.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color.Black.copy(alpha = 0.55f))
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            )
        }
    }
}
