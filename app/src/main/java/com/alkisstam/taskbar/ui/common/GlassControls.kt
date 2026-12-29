package com.alkisstam.taskbar.ui.common

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.alkisstam.taskbar.ui.theme.GlassCardAlpha
import com.alkisstam.taskbar.ui.theme.LocalGlassColors
import com.alkisstam.taskbar.ui.theme.LocalGlassSurface
import com.alkisstam.taskbar.ui.theme.Spacing
import com.alkisstam.taskbar.ui.theme.glassGloss
import com.alkisstam.taskbar.ui.theme.glassRim

// Material controls that turn to glass inside a glass surface and stay plain Material in solid mode.

@Composable
fun GlassButton(onClick: () -> Unit, modifier: Modifier = Modifier, content: @Composable RowScope.() -> Unit) {
    if (LocalGlassSurface.current) {
        GlassCapsule(onClick, modifier, MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.onPrimary, ButtonDefaults.ContentPadding, true, content)
    } else {
        Button(onClick = onClick, modifier = modifier, content = content)
    }
}

@Composable
fun GlassOutlinedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentColor: Color = Color.Unspecified,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit
) {
    if (LocalGlassSurface.current) {
        GlassCapsule(onClick, modifier, LocalGlassColors.current.control, contentColor, ButtonDefaults.ContentPadding, enabled, content)
    } else {
        OutlinedButton(onClick = onClick, modifier = modifier, enabled = enabled, colors = ButtonDefaults.outlinedButtonColors(contentColor = contentColor), content = content)
    }
}

@Composable
fun GlassTextButton(
    onClick: () -> Unit,
    contentColor: Color = Color.Unspecified,
    fill: Color = LocalGlassColors.current.control,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit
) {
    if (LocalGlassSurface.current) {
        GlassCapsule(onClick, Modifier, fill, contentColor, PaddingValues(horizontal = Spacing.lg), enabled, content)
    } else {
        TextButton(onClick = onClick, enabled = enabled, colors = ButtonDefaults.textButtonColors(contentColor = contentColor), content = content)
    }
}

@Composable
private fun GlassCapsule(
    onClick: () -> Unit,
    modifier: Modifier,
    fill: Color,
    contentColor: Color,
    contentPadding: PaddingValues,
    enabled: Boolean,
    content: @Composable RowScope.() -> Unit
) = Button(
    onClick = onClick,
    // At the 48dp touch target height the capsule fills its bounds, which glassGloss needs.
    modifier = modifier.heightIn(min = 48.dp).glassGloss(CircleShape),
    enabled = enabled,
    shape = CircleShape,
    colors = ButtonDefaults.buttonColors(
        containerColor = fill,
        contentColor = if (contentColor == Color.Unspecified) MaterialTheme.colorScheme.primary else contentColor
    ),
    contentPadding = contentPadding,
    content = content
)

// A list card inside a panel: a lit pane with a rim on glass, a plain Material card in solid mode.
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    contentColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    content: @Composable () -> Unit
) {
    val glass = LocalGlassSurface.current
    val colors = LocalGlassColors.current
    val shape = MaterialTheme.shapes.medium
    val fill = if (glass) MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = GlassCardAlpha) else MaterialTheme.colorScheme.surfaceVariant
    val body = @Composable {
        Box(
            modifier = if (glass) Modifier.background(Brush.verticalGradient(listOf(colors.cardLit, colors.cardDim))) else Modifier,
            propagateMinConstraints = true
        ) { content() }
    }
    if (onClick == null) {
        Surface(modifier = modifier.fillMaxWidth(), shape = shape, color = fill, contentColor = contentColor, border = glassRim(), content = body)
    } else {
        Surface(onClick = onClick, modifier = modifier.fillMaxWidth(), shape = shape, color = fill, contentColor = contentColor, border = glassRim(), content = body)
    }
}

private val SwitchTrack = DpSize(56.dp, 32.dp)
private val SwitchThumb = DpSize(30.dp, 24.dp)
private val SwitchInset = 4.dp
private val SwitchPressStretch = 4.dp

// With a null onCheckedChange the row around the switch handles the taps and shares its interactionSource.
@Composable
fun GlassSwitch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    enabled: Boolean = true,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() }
) {
    if (!LocalGlassSurface.current) {
        Switch(checked = checked, onCheckedChange = onCheckedChange, enabled = enabled, interactionSource = interactionSource)
        return
    }
    val colors = MaterialTheme.colorScheme
    val pressed by interactionSource.collectIsPressedAsState()
    val thumbWidth by animateDpAsState(SwitchThumb.width + if (pressed) SwitchPressStretch else 0.dp, label = "switchThumbWidth")
    val thumbStart by animateDpAsState(if (checked) SwitchTrack.width - thumbWidth - SwitchInset else SwitchInset, label = "switchThumbStart")
    val track by animateColorAsState(if (checked) colors.primary else LocalGlassColors.current.control, label = "switchTrack")
    val thumb by animateColorAsState(if (checked) colors.onPrimary else colors.onSurfaceVariant, label = "switchThumb")
    // Disabled rows already dim themselves, so there is no separate disabled look here.
    Box(
        modifier = (if (onCheckedChange == null) Modifier else Modifier
            .minimumInteractiveComponentSize()
            .toggleable(
                value = checked,
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                role = Role.Switch,
                onValueChange = onCheckedChange
            ))
            .wrapContentSize()
            .size(SwitchTrack)
            .background(track, CircleShape)
            .then(if (checked) Modifier else Modifier.border(1.dp, colors.outline, CircleShape))
            .glassGloss(CircleShape)
            .then(if (onCheckedChange == null) Modifier else Modifier.indication(interactionSource, ripple(focusRingShape = CircleShape))),
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            Modifier
                .offset(x = thumbStart)
                .size(thumbWidth, SwitchThumb.height)
                .background(thumb, CircleShape)
        )
    }
}
