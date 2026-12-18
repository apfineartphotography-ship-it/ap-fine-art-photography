package com.apfineart.photography.ui.components

import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.apfineart.photography.ui.theme.*

/**
 * One UI 9.5 Fluid Spring Touch Modifier with Subtle Haptic Tick.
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
 * One UI Ultra-Rounded 26dp Squircle Glass Surface Card.
 */
@Composable
fun OneUiCard(
    modifier: Modifier = Modifier,
    featured: Boolean = false,
    cornerRadius: Dp = 26.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val baseMod = modifier
        .fillMaxWidth()
        .clip(shape)
        .background(
            brush = if (featured) {
                Brush.verticalGradient(listOf(Color(0xFF231F16), CharcoalSurface))
            } else {
                Brush.verticalGradient(listOf(CardElevated.copy(alpha = 0.85f), CharcoalSurface))
            }
        )
        .border(
            width = if (featured) 1.3.dp else 0.9.dp,
            brush = if (featured) FeaturedGoldStrokeBrush else GlassCardStrokeBrush,
            shape = shape
        )
    val finalMod = if (onClick != null) baseMod.bouncyClickable(onClick = onClick) else baseMod

    Column(
        modifier = finalMod.padding(18.dp),
        content = content
    )
}

/**
 * One UI 9.5 Floating Frosted Pill-Shaped Bottom Navigation Bar
 * with spring-animated active pill capsule & bouncy rounded icons.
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
    val haptic = LocalHapticFeedback.current

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .shadow(
                    elevation = 24.dp,
                    shape = RoundedCornerShape(50),
                    ambientColor = AntiqueGold.copy(alpha = 0.25f),
                    spotColor = Color.Black
                )
                .clip(RoundedCornerShape(50))
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xF51D1D27), PillGlassFill)
                    )
                )
                .border(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                        listOf(
                            Color(0x40FFFFFF),
                            AntiqueGold.copy(alpha = 0.32f),
                            Color(0x10FFFFFF)
                        )
                    ),
                    shape = RoundedCornerShape(50)
                )
                .padding(horizontal = 8.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEach { item ->
                val isSelected = selectedIndex == item.index
                val pillBg by animateColorAsState(
                    targetValue = if (isSelected) AntiqueGold else Color.Transparent,
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                    label = "pill_bg"
                )
                val contentTint by animateColorAsState(
                    targetValue = if (isSelected) ObsidianBlack else SilverMuted,
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                    label = "pill_tint"
                )
                val iconScale by animateFloatAsState(
                    targetValue = if (isSelected) 1.08f else 0.96f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium
                    ),
                    label = "pill_icon_scale"
                )

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(pillBg)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            if (!isSelected) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelect(item.index)
                            }
                        }
                        .padding(
                            horizontal = if (isSelected) 16.dp else 13.dp,
                            vertical = 10.dp
                        ),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.label,
                        tint = contentTint,
                        modifier = Modifier
                            .size(21.dp)
                            .graphicsLayer {
                                scaleX = iconScale
                                scaleY = iconScale
                            }
                    )
                    AnimatedVisibility(
                        visible = isSelected,
                        enter = fadeIn(spring(stiffness = Spring.StiffnessMedium)) +
                            expandHorizontally(spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMedium)),
                        exit = fadeOut(spring(stiffness = Spring.StiffnessMedium)) +
                            shrinkHorizontally(spring(stiffness = Spring.StiffnessMedium))
                    ) {
                        Row {
                            Spacer(Modifier.width(7.dp))
                            Text(
                                text = item.label,
                                color = ObsidianBlack,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Modern One UI 18dp Soft-Filled Input Field (zero boxy borders).
 */
@Composable
fun OneUiTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    singleLine: Boolean = true
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, fontSize = 13.sp) },
        singleLine = singleLine,
        shape = RoundedCornerShape(18.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = FieldFillDark,
            unfocusedContainerColor = FieldFillDark.copy(alpha = 0.85f),
            focusedBorderColor = AntiqueGold,
            unfocusedBorderColor = Color.White.copy(alpha = 0.10f),
            focusedLabelColor = RimLightGold,
            unfocusedLabelColor = SilverMuted,
            cursorColor = RimLightGold,
            focusedTextColor = IvoryWhite,
            unfocusedTextColor = IvoryWhite
        ),
        modifier = modifier.fillMaxWidth()
    )
}

/**
 * One UI Pill Gold Gradient CTA Button with Spring Press Animation.
 */
@Composable
fun OneUiGoldButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(RoundedCornerShape(50))
            .background(
                if (enabled) GoldButtonBrush
                else Brush.horizontalGradient(listOf(Color(0xFF3A3A44), Color(0xFF2A2A32)))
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
                Icon(icon, contentDescription = null, tint = ObsidianBlack, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
            }
            Text(
                text = text,
                color = if (enabled) ObsidianBlack else SilverMuted,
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
    accent: Color = RimLightGold
) {
    Box(
        modifier = modifier
            .height(46.dp)
            .clip(RoundedCornerShape(50))
            .background(accent.copy(alpha = 0.10f))
            .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(50))
            .bouncyClickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 16.dp)
        ) {
            if (icon != null) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(17.dp))
                Spacer(Modifier.width(7.dp))
            }
            Text(text = text, color = accent, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
fun OneUiStatusPill(label: String) {
    val (bg, fg) = when (label.lowercase()) {
        "confirmed", "verified", "advance verified", "paid in full", "completed", "delivered", "downloads unlocked" ->
            EmeraldSuccess.copy(alpha = 0.16f) to EmeraldSuccess
        "pending", "slip uploaded", "unpaid", "proofing mode" ->
            AmberWarning.copy(alpha = 0.16f) to AmberWarning
        "editing", "printing", "dispatched" ->
            SkyInfo.copy(alpha = 0.16f) to SkyInfo
        "cancelled", "rejected" ->
            RoseDanger.copy(alpha = 0.16f) to RoseDanger
        else ->
            ChampagneSoft to RimLightGold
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
 * Animated Order Stepper Bar (Pending -> Confirmed -> Editing -> Completed)
 */
@Composable
fun OrderProgressStepper(status: String) {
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
                .background(Color.White.copy(alpha = 0.08f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(50))
                    .background(GoldButtonBrush)
            )
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            steps.forEachIndexed { idx, name ->
                Text(
                    text = name,
                    fontSize = 10.sp,
                    fontWeight = if (idx <= currentStep) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (idx <= currentStep) RimLightGold else SilverMuted.copy(alpha = 0.55f)
                )
            }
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
 * Full-Screen Luxury Lightbox Viewer (supports Drawable Res OR URL/Base64 Bank Slip!).
 */
@Composable
fun FullscreenLightboxDialog(
    title: String,
    imageUrl: String? = null,
    drawableRes: Int? = null,
    onDismiss: () -> Unit
) {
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
                Text(title, color = IvoryWhite, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(CardElevated)
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = IvoryWhite)
                }
            }

            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .border(1.dp, GoldBorderSubtle, RoundedCornerShape(24.dp))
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
