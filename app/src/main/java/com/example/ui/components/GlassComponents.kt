package com.example.ui.components

import android.graphics.Bitmap
import android.os.Build
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AppRepository
import com.example.data.InstalledApp
import com.example.data.WallpaperPreset
import com.example.ui.theme.LocalNexoraGlass
import kotlin.math.sin

/**
 * Signature translucent Liquid Glass container with specular rim stroke and inner top sheen.
 * Runs at 60fps on Android 10 (API 29) budget devices without forcing expensive offscreen RenderEffects.
 */
@Composable
fun LiquidGlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(26.dp),
    containerColor: Color? = null,
    borderHighlightAlpha: Float? = null,
    borderWidth: Dp = 1.dp,
    accentRim: Color? = null,
    content: @Composable () -> Unit
) {
    val glass = LocalNexoraGlass.current
    val fill = containerColor ?: glass.surfaceGlass
    val rimAlpha = borderHighlightAlpha ?: if (glass.isDark) 0.44f else 0.85f
    val borderBrush = Brush.linearGradient(
        colors = listOf(
            Color.White.copy(alpha = rimAlpha),
            (accentRim ?: Color.White).copy(alpha = rimAlpha * 0.25f),
            Color.White.copy(alpha = rimAlpha * 0.14f),
            (accentRim ?: Color.White).copy(alpha = rimAlpha * 0.48f)
        )
    )
    val sheenBrush = Brush.verticalGradient(
        colors = listOf(
            Color.White.copy(alpha = if (glass.isDark) 0.13f else 0.42f),
            Color.Transparent,
            Color.White.copy(alpha = if (glass.isDark) 0.04f else 0.14f)
        )
    )

    Box(
        modifier = modifier
            .clip(shape)
            .background(fill)
            .background(sheenBrush)
            .border(width = borderWidth, brush = borderBrush, shape = shape)
    ) {
        content()
    }
}

/**
 * Renders a real installed app icon wrapped inside the frosted glass rim frame from Reference Image 2.
 */
@Composable
fun GlassAppIcon(
    app: InstalledApp,
    appRepository: AppRepository,
    size: Dp,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 16.dp,
    showGlassFrame: Boolean = true
) {
    val glass = LocalNexoraGlass.current
    var bitmap by remember(app.uniqueKey) { mutableStateOf(appRepository.getCachedIcon(app.uniqueKey)) }

    LaunchedEffect(app.uniqueKey) {
        if (bitmap == null) {
            bitmap = appRepository.loadAppIcon(app, sizePx = 144)
        }
    }

    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .then(
                if (showGlassFrame) {
                    Modifier
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    Color.White.copy(alpha = if (glass.isDark) 0.18f else 0.55f),
                                    Color.White.copy(alpha = if (glass.isDark) 0.06f else 0.25f)
                                )
                            )
                        )
                        .border(
                            width = 1.dp,
                            brush = Brush.linearGradient(
                                listOf(
                                    Color.White.copy(alpha = if (glass.isDark) 0.52f else 0.90f),
                                    glass.accent.copy(alpha = 0.22f),
                                    Color.White.copy(alpha = if (glass.isDark) 0.18f else 0.45f)
                                )
                            ),
                            shape = shape
                        )
                } else Modifier
            ),
        contentAlignment = Alignment.Center
    ) {
        val loaded = bitmap
        if (loaded != null) {
            Image(
                bitmap = loaded.asImageBitmap(),
                contentDescription = stringResource(R.string.cd_open_app, app.label),
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(if (showGlassFrame) 5.dp else 0.dp)
                    .clip(RoundedCornerShape((cornerRadius - 3.dp).coerceAtLeast(6.dp)))
            )
        } else {
            Icon(
                imageVector = Icons.Rounded.Apps,
                contentDescription = stringResource(R.string.cd_open_app, app.label),
                tint = glass.textPrimary.copy(alpha = 0.7f),
                modifier = Modifier.size(size * 0.5f)
            )
        }
    }
}

/**
 * Full-bleed frosted fluid wallpaper matching the dark marbled aesthetic of Reference Images 1-4.
 * Supports built-in GPU-smooth Canvas presets, custom Photo Picker image, and transparent System Wallpaper.
 */
@Composable
fun WallpaperBackdrop(
    preset: WallpaperPreset,
    customBitmap: Bitmap?,
    dimOverlayAlpha: Float = 0f,
    blurDp: Float = 0f,
    modifier: Modifier = Modifier
) {
    val glass = LocalNexoraGlass.current
    val effectiveBlur = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && blurDp > 0.5f) {
        Modifier.blur(blurDp.dp)
    } else {
        Modifier
    }

    Box(modifier = modifier.fillMaxSize()) {
        when (preset) {
            WallpaperPreset.SYSTEM_WALLPAPER -> {
                // Window has FLAG_SHOW_WALLPAPER — keep transparent so live Android wallpaper shines through
                if (!glass.isDark) {
                    Box(
                        Modifier
                            .fillMaxSize()
                            .background(Color.White.copy(alpha = 0.14f))
                    )
                }
            }

            WallpaperPreset.CUSTOM_IMAGE -> {
                if (customBitmap != null) {
                    Image(
                        bitmap = customBitmap.asImageBitmap(),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .then(effectiveBlur)
                    )
                } else {
                    FluidWallpaperCanvas(
                        preset = WallpaperPreset.OBSIDIAN_PRISM,
                        modifier = Modifier
                            .fillMaxSize()
                            .then(effectiveBlur)
                    )
                }
            }

            else -> {
                FluidWallpaperCanvas(
                    preset = preset,
                    modifier = Modifier
                        .fillMaxSize()
                        .then(effectiveBlur)
                )
            }
        }

        if (dimOverlayAlpha > 0f) {
            val scrimBase = if (glass.isDark) Color(0xFF10131C) else Color(0xFFEAF0F8)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(scrimBase.copy(alpha = dimOverlayAlpha.coerceIn(0f, 0.85f)))
            )
        }
    }
}

@Composable
private fun FluidWallpaperCanvas(
    preset: WallpaperPreset,
    modifier: Modifier = Modifier
) {
    val isDark = LocalNexoraGlass.current.isDark
    Canvas(modifier = modifier) {
        when (preset) {
            WallpaperPreset.OBSIDIAN_PRISM -> drawObsidianPrism(isDark)
            WallpaperPreset.EMERALD_AURORA -> drawEmeraldAurora(isDark)
            WallpaperPreset.TWILIGHT_GLASS -> drawTwilightGlass(isDark)
            WallpaperPreset.MIDNIGHT_NEON -> drawMidnightNeon(isDark)
            else -> drawObsidianPrism(isDark)
        }
    }
}

private fun DrawScope.drawObsidianPrism(isDark: Boolean) {
    val w = size.width
    val h = size.height
    drawRect(
        brush = Brush.verticalGradient(
            if (isDark) listOf(Color(0xFF0A0F18), Color(0xFF0E1320), Color(0xFF06090E))
            else listOf(Color(0xFFDCE7F3), Color(0xFFECE3EB), Color(0xFFD6E4F0))
        )
    )
    // Flowing marbled ribbons inspired by Reference Image 4
    val cyanRibbon = Path().apply {
        moveTo(w * 0.12f, 0f)
        cubicTo(w * 0.65f, h * 0.25f, w * -0.10f, h * 0.58f, w * 0.72f, h)
        lineTo(w * 0.98f, h)
        cubicTo(w * 0.35f, h * 0.60f, w * 0.92f, h * 0.28f, w * 0.45f, 0f)
        close()
    }
    drawPath(
        path = cyanRibbon,
        brush = Brush.linearGradient(
            colors = listOf(
                Color(0xFF0C6891).copy(alpha = 0.72f),
                Color(0xFF14B8A6).copy(alpha = 0.42f),
                Color(0xFF1D4ED8).copy(alpha = 0.56f)
            ),
            start = Offset(0f, 0f),
            end = Offset(w, h)
        )
    )

    val coralRibbon = Path().apply {
        moveTo(w * 0.56f, 0f)
        cubicTo(w * 0.18f, h * 0.32f, w * 0.88f, h * 0.56f, w * 0.22f, h)
        lineTo(w * 0.52f, h)
        cubicTo(w * 1.05f, h * 0.58f, w * 0.38f, h * 0.30f, w * 0.86f, 0f)
        close()
    }
    drawPath(
        path = coralRibbon,
        brush = Brush.linearGradient(
            colors = listOf(
                Color(0xFFEA580C).copy(alpha = 0.58f),
                Color(0xFFBE185D).copy(alpha = 0.62f),
                Color(0xFFF59E0B).copy(alpha = 0.40f)
            ),
            start = Offset(w, 0f),
            end = Offset(0f, h)
        )
    )

    // Soft glass atmospheric glow orbs
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFF38BDF8).copy(alpha = 0.26f), Color.Transparent),
            center = Offset(w * 0.22f, h * 0.24f),
            radius = w * 0.68f
        ),
        center = Offset(w * 0.22f, h * 0.24f),
        radius = w * 0.68f
    )
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFF34F5B4).copy(alpha = 0.18f), Color.Transparent),
            center = Offset(w * 0.52f, h * 0.90f),
            radius = w * 0.62f
        ),
        center = Offset(w * 0.52f, h * 0.90f),
        radius = w * 0.62f
    )
    drawRect(color = Color.Black.copy(alpha = if (isDark) 0.28f else 0.04f))
}

private fun DrawScope.drawEmeraldAurora(isDark: Boolean) {
    val w = size.width
    val h = size.height
    drawRect(
        brush = Brush.verticalGradient(
            if (isDark) listOf(Color(0xFF0A1214), Color(0xFF0E1B1C), Color(0xFF060B0C))
            else listOf(Color(0xFFD5F5EA), Color(0xFFE3F5F1), Color(0xFFCEE8E8))
        )
    )
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFF1DB96C).copy(alpha = 0.45f), Color.Transparent),
            center = Offset(w * 0.5f, h * 0.85f),
            radius = w * 0.85f
        ),
        center = Offset(w * 0.5f, h * 0.85f),
        radius = w * 0.85f
    )
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFF38BDF8).copy(alpha = 0.24f), Color.Transparent),
            center = Offset(w * 0.18f, h * 0.28f),
            radius = w * 0.72f
        ),
        center = Offset(w * 0.18f, h * 0.28f),
        radius = w * 0.72f
    )
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFF34F5B4).copy(alpha = 0.22f), Color.Transparent),
            center = Offset(w * 0.82f, h * 0.42f),
            radius = w * 0.58f
        ),
        center = Offset(w * 0.82f, h * 0.42f),
        radius = w * 0.58f
    )
}

private fun DrawScope.drawTwilightGlass(isDark: Boolean) {
    val w = size.width
    val h = size.height
    // Inspired directly by Reference Image 2 & 3 twilight burgundy-to-slate glass
    drawRect(
        brush = Brush.linearGradient(
            colors = if (isDark) listOf(
                Color(0xFF3E2233),
                Color(0xFF282B3E),
                Color(0xFF1F2B44),
                Color(0xFF322339)
            ) else listOf(
                Color(0xFFF3E4EB),
                Color(0xFFE0E7F4),
                Color(0xFFD6E2F5),
                Color(0xFFE9DCEB)
            ),
            start = Offset(0f, 0f),
            end = Offset(w, h)
        )
    )
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFBE5A6A).copy(alpha = 0.30f), Color.Transparent),
            center = Offset(w * 0.15f, h * 0.18f),
            radius = w * 0.75f
        ),
        center = Offset(w * 0.15f, h * 0.18f),
        radius = w * 0.75f
    )
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFF4F82C4).copy(alpha = 0.34f), Color.Transparent),
            center = Offset(w * 0.86f, h * 0.52f),
            radius = w * 0.76f
        ),
        center = Offset(w * 0.86f, h * 0.52f),
        radius = w * 0.76f
    )
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFD97706).copy(alpha = 0.18f), Color.Transparent),
            center = Offset(w * 0.3f, h * 0.82f),
            radius = w * 0.6f
        ),
        center = Offset(w * 0.3f, h * 0.82f),
        radius = w * 0.6f
    )
}

private fun DrawScope.drawMidnightNeon(isDark: Boolean) {
    val w = size.width
    val h = size.height
    drawRect(
        brush = Brush.verticalGradient(
            if (isDark) listOf(Color(0xFF060711), Color(0xFF10132A), Color(0xFF070A14))
            else listOf(Color(0xFFE6E8FA), Color(0xFFE0ECFC), Color(0xFFDCE4F5))
        )
    )
    for (i in 0..3) {
        val phase = i * 1.4f
        val path = Path().apply {
            moveTo(0f, h * (0.22f + i * 0.18f))
            var x = 0f
            while (x <= w + 40f) {
                val y = h * (0.22f + i * 0.18f) + sin((x / w) * 6.28f + phase) * 85f
                lineTo(x, y)
                x += 40f
            }
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        val color = when (i) {
            0 -> Color(0xFF7C3AED)
            1 -> Color(0xFF2563EB)
            2 -> Color(0xFF06B6D4)
            else -> Color(0xFF10B981)
        }
        drawPath(path = path, color = color.copy(alpha = 0.14f))
    }
}

/**
 * Frosted glass Search pill matching Reference Images 2 & 4.
 */
@Composable
fun GlassPillSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String = stringResource(R.string.drawer_search_hint),
    readOnly: Boolean = false,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val glass = LocalNexoraGlass.current
    val shape = RoundedCornerShape(30.dp)

    LiquidGlassSurface(
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(bounded = true),
                        onClick = onClick
                    )
                } else Modifier
            )
            .testTag("glass_search_bar"),
        shape = shape,
        containerColor = if (glass.isDark) Color(0x523E4354) else Color(0xC2FFFFFF)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start
        ) {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = stringResource(R.string.cd_search),
                tint = glass.textSecondary,
                modifier = Modifier.size(21.dp)
            )
            Spacer(Modifier.width(12.dp))
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                if (query.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            color = glass.textSecondary,
                            fontSize = 15.sp
                        ),
                        maxLines = 1
                    )
                }
                if (!readOnly) {
                    BasicTextField(
                        value = query,
                        onValueChange = onQueryChange,
                        singleLine = true,
                        textStyle = TextStyle(
                            color = glass.textPrimary,
                            fontSize = 15.sp,
                            fontFamily = MaterialTheme.typography.bodyLarge.fontFamily
                        ),
                        cursorBrush = SolidColor(glass.accent),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("search_input_field")
                    )
                }
            }
            if (query.isNotEmpty() && !readOnly) {
                IconButton(
                    onClick = { onQueryChange("") },
                    modifier = Modifier.testTag("clear_search_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.cd_clear_search),
                        tint = glass.textSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}
