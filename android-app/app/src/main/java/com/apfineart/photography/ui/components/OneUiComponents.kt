package com.apfineart.photography.ui.components

import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.apfineart.photography.ui.theme.*
import kotlin.math.cos
import kotlin.math.sin

/**
 * One UI 9.5 Fluid Spring Touch Modifier with Subtle Haptic Feedback.
 */
fun Modifier.bouncyClickable(
    enabled: Boolean = true,
    pressedScale: Float = 0.965f,
    onClick: () -> Unit
): Modifier = composed {
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) pressedScale else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "bouncy_scale"
    )
    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clickable(
            enabled = enabled,
            interactionSource = interactionSource,
            indication = null
        ) {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onClick()
        }
}

/**
 * HAZEE Glass Studio Signature Slow-Drifting Ambient Glow Orbs.
 */
@Composable
fun AmbientGlowLayer(modifier: Modifier = Modifier) {
    val p = LocalStudioPalette.current
    if (!p.showOrbs) return

    val infinite = rememberInfiniteTransition(label = "ambient_orbs")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * Math.PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 24000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orb_phase"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val c1 = Offset(
            x = w * (0.20f + 0.14f * cos(phase)),
            y = h * (0.18f + 0.08f * sin(phase))
        )
        val c2 = Offset(
            x = w * (0.82f + 0.12f * sin(phase)),
            y = h * (0.68f + 0.10f * cos(phase))
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(p.orbA, Color.Transparent),
                center = c1,
                radius = w * 0.72f
            ),
            radius = w * 0.72f,
            center = c1
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(p.orbB, Color.Transparent),
                center = c2,
                radius = w * 0.68f
            ),
            radius = w * 0.68f,
            center = c2
        )
    }
}

/**
 * HAZEE Glass Studio Eyebrow Label with Glowing Dot.
 */
@Composable
fun StudioEyebrow(text: String, color: Color = LocalStudioPalette.current.accentLight) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .shadow(6.dp, CircleShape, ambientColor = color, spotColor = color)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = text.uppercase(),
            color = color,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.8.sp
        )
    }
}

/**
 * Dynamic One UI × Glass Studio Surface Card (honors user theme, frosted/solid, and corner preset!).
 */
@Composable
fun OneUiCard(
    modifier: Modifier = Modifier,
    featured: Boolean = false,
    cornerRadius: Dp? = null,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val p = LocalStudioPalette.current
    val rad = cornerRadius ?: p.cardRadius
    val shape = RoundedCornerShape(rad)

    val bgBrush = when {
        featured && p.isDark -> Brush.verticalGradient(
            listOf(
                p.accent.copy(alpha = 0.16f),
                p.surface.copy(alpha = if (p.isFrosted) 0.88f else 1f)
            )
        )
        featured && !p.isDark -> Brush.verticalGradient(
            listOf(
                p.surface,
                p.accent.copy(alpha = 0.08f)
            )
        )
        else -> Brush.verticalGradient(
            listOf(
                p.surfaceElevated.copy(alpha = if (p.isFrosted) 0.84f else 1f),
                p.surface.copy(alpha = if (p.isFrosted) 0.88f else 1f)
            )
        )
    }

    val baseMod = modifier
        .fillMaxWidth()
        .shadow(
            elevation = if (p.isDark) 10.dp else 8.dp,
            shape = shape,
            ambientColor = if (featured) p.accent.copy(alpha = 0.25f) else Color.Black.copy(alpha = 0.12f),
            spotColor = Color.Black.copy(alpha = if (p.isDark) 0.35f else 0.10f)
        )
        .clip(shape)
        .background(bgBrush)
        .border(
            width = if (featured) 1.3.dp else 0.9.dp,
            brush = if (featured) p.featuredStrokeBrush else p.cardStrokeBrush,
            shape = shape
        )
    val finalMod = if (onClick != null) baseMod.bouncyClickable(onClick = onClick) else baseMod

    Column(
        modifier = finalMod.padding(18.dp),
        content = content
    )
}

/**
 * TRUE HAZEE × ONE UI 9.5 PHYSICALLY-SLIDING SINGLE PILL GLASS BOTTOM BAR!
 *
 * - Floating 100dp capsule hovering cleanly above system gesture bar.
 * - ONE single gradient pill physically glides & overshoots along X between tabs
 *   (dampingRatio = 0.68f, matching HAZEE's cubic-bezier(.2, .85, .25, 1.15) spring!).
 * - Equal-width tabs with thin outline icons on top + always-visible crisp labels below.
 * - Active icon lifts upward (-2dp) & scales up (1.08x) with haptic tick.
 */
data class PillNavItem(
    val index: Int,
    val label: String,
    val icon: ImageVector
)

@Composable
fun OneUiFloatingPillBottomBar(
    items: List<PillNavItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val p = LocalStudioPalette.current
    val haptic = LocalHapticFeedback.current
    val activeSlot = items.indexOfFirst { it.index == selectedIndex }.coerceAtLeast(0)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 14.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(70.dp)
                .shadow(
                    elevation = 24.dp,
                    shape = RoundedCornerShape(100.dp),
                    ambientColor = p.accent.copy(alpha = 0.25f),
                    spotColor = Color.Black.copy(alpha = if (p.isDark) 0.65f else 0.20f)
                )
                .clip(RoundedCornerShape(100.dp))
                .background(p.glassBg)
                .border(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                        listOf(
                            p.glassEdge,
                            p.accent.copy(alpha = 0.28f),
                            p.glassEdge.copy(alpha = 0.25f)
                        )
                    ),
                    shape = RoundedCornerShape(100.dp)
                )
                .padding(7.dp)
        ) {
            val count = items.size.coerceAtLeast(1)
            val slotWidth = maxWidth / count
            val targetOffset = slotWidth * activeSlot

            // Single Physically-Sliding Pill Indicator with HAZEE overshoot spring!
            val indicatorOffset by animateDpAsState(
                targetValue = targetOffset,
                animationSpec = spring(
                    dampingRatio = 0.68f,
                    stiffness = 340f
                ),
                label = "sliding_pill_x"
            )

            // Sliding Active Capsule Background
            Box(
                modifier = Modifier
                    .offset(x = indicatorOffset)
                    .width(slotWidth)
                    .fillMaxHeight()
                    .shadow(
                        elevation = 10.dp,
                        shape = RoundedCornerShape(100.dp),
                        ambientColor = p.accent.copy(alpha = 0.40f),
                        spotColor = p.accent.copy(alpha = 0.35f)
                    )
                    .clip(RoundedCornerShape(100.dp))
                    .background(p.accentBrush)
                    .border(
                        width = 0.8.dp,
                        color = Color.White.copy(alpha = 0.28f),
                        shape = RoundedCornerShape(100.dp)
                    )
            )

            // Equal-Width Foreground Tab Buttons (Thin Outline Icon + Always-Visible Label)
            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEach { item ->
                    val isSelected = selectedIndex == item.index
                    val tint by animateColorAsState(
                        targetValue = if (isSelected) p.onAccent else p.muted,
                        animationSpec = tween(durationMillis = 260),
                        label = "tab_tint"
                    )
                    val liftY by animateDpAsState(
                        targetValue = if (isSelected) (-2).dp else 0.dp,
                        animationSpec = spring(dampingRatio = 0.65f, stiffness = 420f),
                        label = "icon_lift"
                    )
                    val iconScale by animateFloatAsState(
                        targetValue = if (isSelected) 1.09f else 0.98f,
                        animationSpec = spring(dampingRatio = 0.65f, stiffness = 420f),
                        label = "icon_scale"
                    )

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(100.dp))
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                if (!isSelected) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelect(item.index)
                                }
                            },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = item.label,
                            tint = tint,
                            modifier = Modifier
                                .offset(y = liftY)
                                .size(21.dp)
                                .graphicsLayer {
                                    scaleX = iconScale
                                    scaleY = iconScale
                                }
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = item.label,
                            color = tint,
                            fontSize = 9.5.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

/**
 * Modern One UI Soft-Filled Rounded TextField (theme-aware).
 */
@Composable
fun OneUiTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    singleLine: Boolean = true
) {
    val p = LocalStudioPalette.current
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, fontSize = 13.sp) },
        singleLine = singleLine,
        shape = RoundedCornerShape(18.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = p.fieldFill,
            unfocusedContainerColor = p.fieldFill.copy(alpha = 0.88f),
            focusedBorderColor = p.accent,
            unfocusedBorderColor = p.muted.copy(alpha = 0.25f),
            focusedLabelColor = p.accent,
            unfocusedLabelColor = p.muted,
            cursorColor = p.accent,
            focusedTextColor = p.ink,
            unfocusedTextColor = p.ink
        ),
        modifier = modifier.fillMaxWidth()
    )
}

/**
 * Pill Gradient CTA Button with Spring Press.
 */
@Composable
fun OneUiGoldButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true
) {
    val p = LocalStudioPalette.current
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .shadow(
                elevation = if (enabled) 10.dp else 0.dp,
                shape = RoundedCornerShape(50),
                ambientColor = p.accent.copy(alpha = 0.35f),
                spotColor = p.accent.copy(alpha = 0.35f)
            )
            .clip(RoundedCornerShape(50))
            .background(
                if (enabled) p.accentBrush
                else Brush.horizontalGradient(listOf(p.muted.copy(alpha = 0.3f), p.muted.copy(alpha = 0.2f)))
            )
            .bouncyClickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 20.dp)
        ) {
            if (icon != null) {
                Icon(icon, contentDescription = null, tint = p.onAccent, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
            }
            Text(
                text = text,
                color = if (enabled) p.onAccent else p.muted,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.3.sp
            )
        }
    }
}

@Composable
fun OneUiOutlinePillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    accent: Color? = null
) {
    val p = LocalStudioPalette.current
    val tint = accent ?: p.accent
    Box(
        modifier = modifier
            .height(46.dp)
            .clip(RoundedCornerShape(50))
            .background(tint.copy(alpha = 0.11f))
            .border(1.dp, tint.copy(alpha = 0.45f), RoundedCornerShape(50))
            .bouncyClickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 16.dp)
        ) {
            if (icon != null) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(17.dp))
                Spacer(Modifier.width(7.dp))
            }
            Text(text = text, color = tint, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
fun OneUiStatusPill(label: String) {
    val p = LocalStudioPalette.current
    val (bg, fg) = when (label.lowercase()) {
        "confirmed", "verified", "advance verified", "paid in full", "completed", "delivered", "downloads unlocked" ->
            EmeraldSuccess.copy(alpha = 0.16f) to EmeraldSuccess
        "pending", "slip uploaded", "unpaid", "proofing mode" ->
            AmberWarning.copy(alpha = 0.18f) to (if (p.isDark) AmberWarning else Color(0xFFB45309))
        "editing", "printing", "dispatched" ->
            SkyInfo.copy(alpha = 0.16f) to SkyInfo
        "cancelled", "rejected" ->
            RoseDanger.copy(alpha = 0.16f) to RoseDanger
        else ->
            p.accent.copy(alpha = 0.15f) to p.accent
    }
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(bg)
            .border(0.8.dp, fg.copy(alpha = 0.35f), RoundedCornerShape(50))
            .padding(horizontal = 11.dp, vertical = 4.dp)
    ) {
        Text(label.uppercase(), color = fg, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.6.sp)
    }
}

/**
 * Animated Order Stepper Bar
 */
@Composable
fun OrderProgressStepper(status: String) {
    val p = LocalStudioPalette.current
    val steps = listOf("Pending", "Confirmed", "Editing", "Completed")
    val currentStep = when (status.lowercase()) {
        "confirmed" -> 1
        "editing", "printing", "dispatched" -> 2
        "completed", "delivered" -> 3
        else -> 0
    }
    val progress by animateFloatAsState(
        targetValue = (currentStep + 1) / steps.size.toFloat(),
        animationSpec = spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessLow),
        label = "order_progress"
    )

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(50))
                .background(p.muted.copy(alpha = 0.18f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(50))
                    .background(p.accentBrush)
            )
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            steps.forEachIndexed { idx, name ->
                Text(
                    text = name,
                    fontSize = 10.sp,
                    fontWeight = if (idx <= currentStep) FontWeight.Bold else FontWeight.Normal,
                    color = if (idx <= currentStep) p.accent else p.muted.copy(alpha = 0.65f)
                )
            }
        }
    }
}

/**
 * Full Interactive Appearance Customizer Bottom Sheet (5 Themes + Glass Mode + Corner Radius + Ambient Orbs)
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppearanceCustomizerSheet(
    settings: AppearanceSettings,
    onUpdate: (AppearanceSettings) -> Unit,
    onDismiss: () -> Unit
) {
    val p = LocalStudioPalette.current
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = p.surface,
        shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 22.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(Icons.Outlined.Palette, contentDescription = null, tint = p.accent, modifier = Modifier.size(22.dp))
                Column {
                    StudioEyebrow("Studio Appearance")
                    Text("Customize Your Look", style = MaterialTheme.typography.headlineMedium)
                }
            }

            // 1. Theme Presets
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Color Theme", color = p.ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(StudioThemePreset.entries) { preset ->
                        val preview = paletteFor(settings.copy(theme = preset))
                        val isSelected = settings.theme == preset
                        Column(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(preview.bg)
                                .border(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) preview.accent else p.muted.copy(alpha = 0.25f),
                                    shape = RoundedCornerShape(20.dp)
                                )
                                .bouncyClickable { onUpdate(settings.copy(theme = preset)) }
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                Box(Modifier.size(16.dp).clip(CircleShape).background(preview.accent))
                                Box(Modifier.size(16.dp).clip(CircleShape).background(preview.headerStart))
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                preset.label,
                                color = preview.ink,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }
            }

            // 2. Glass Surface Mode
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Surface Style", color = p.ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    GlassStyleMode.entries.forEach { mode ->
                        val selected = settings.glassMode == mode
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(50))
                                .background(if (selected) p.accent else p.fieldFill)
                                .border(1.dp, if (selected) p.accentLight else p.muted.copy(alpha = 0.25f), RoundedCornerShape(50))
                                .bouncyClickable { onUpdate(settings.copy(glassMode = mode)) }
                                .padding(vertical = 11.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                mode.label,
                                color = if (selected) p.onAccent else p.ink,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // 3. One UI Card Roundness
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Card Corner Roundness", color = p.ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    CornerPreset.entries.forEach { cp ->
                        val selected = settings.cornerPreset == cp
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(50))
                                .background(if (selected) p.accent else p.fieldFill)
                                .border(1.dp, if (selected) p.accentLight else p.muted.copy(alpha = 0.25f), RoundedCornerShape(50))
                                .bouncyClickable { onUpdate(settings.copy(cornerPreset = cp)) }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "${cp.label} (${cp.cardDp}dp)",
                                color = if (selected) p.onAccent else p.ink,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // 4. Ambient Glow Orbs Toggle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(p.fieldFill)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Ambient Floating Glow Orbs", color = p.ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Text("Soft animated studio lighting in background", color = p.muted, fontSize = 11.sp)
                }
                Switch(
                    checked = settings.ambientOrbs,
                    onCheckedChange = { onUpdate(settings.copy(ambientOrbs = it)) }
                )
            }

            OneUiGoldButton(text = "Done", onClick = onDismiss)
            Spacer(Modifier.height(10.dp))
        }
    }
}

/**
 * Smart Image Loader supporting BOTH HTTPS URLs AND Base64 Data URLs (Free Spark Plan Bank Slips!).
 */
@Composable
fun StudioSmartImage(
    source: String,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    fallbackDrawableRes: Int? = null,
    contentScale: ContentScale = ContentScale.Crop
) {
    if (source.startsWith("data:image")) {
        val bitmap = remember(source) {
            try {
                val base64Part = source.substringAfter("base64,", "")
                val bytes = Base64.decode(base64Part, Base64.DEFAULT)
                BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
            } catch (_: Exception) {
                null
            }
        }
        if (bitmap != null) {
            Image(
                bitmap = bitmap,
                contentDescription = contentDescription,
                contentScale = contentScale,
                modifier = modifier
            )
            return
        }
    }

    if (source.startsWith("http") || source.startsWith("content://")) {
        AsyncImage(
            model = source,
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = modifier
        )
    } else if (fallbackDrawableRes != null) {
        Image(
            painter = painterResource(id = fallbackDrawableRes),
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = modifier
        )
    }
}

/**
 * Full-Screen Luxury Lightbox Viewer
 */
@Composable
fun FullscreenLightboxDialog(
    title: String,
    imageUrl: String? = null,
    drawableRes: Int? = null,
    onDismiss: () -> Unit
) {
    val p = LocalStudioPalette.current
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xF5050507))
                .clickable(onClick = onDismiss)
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .align(Alignment.TopCenter),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(title, color = Color.White, fontFamily = FontFamily.Serif, fontSize = 20.sp, fontWeight = FontWeight.Medium)
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color(0xFF1F1F28))
                ) {
                    Icon(Icons.Outlined.Close, contentDescription = "Close", tint = Color.White)
                }
            }

            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(26.dp))
                    .border(1.dp, p.accent.copy(alpha = 0.45f), RoundedCornerShape(26.dp))
            ) {
                if (!imageUrl.isNullOrBlank()) {
                    StudioSmartImage(
                        source = imageUrl,
                        contentDescription = title,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 240.dp, max = 560.dp)
                    )
                } else if (drawableRes != null) {
                    Image(
                        painter = painterResource(id = drawableRes),
                        contentDescription = title,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 240.dp, max = 560.dp)
                    )
                }
            }
        }
    }
}
