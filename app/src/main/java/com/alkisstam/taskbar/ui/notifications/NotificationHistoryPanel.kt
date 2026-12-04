package com.alkisstam.taskbar.ui.notifications

import com.alkisstam.taskbar.ui.theme.PanelMaxWidth
import androidx.compose.foundation.layout.widthIn
import android.app.Notification
import android.graphics.Bitmap
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.findRootCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.alkisstam.taskbar.R
import com.alkisstam.taskbar.data.IconShape
import com.alkisstam.taskbar.data.LiveNotif
import com.alkisstam.taskbar.data.NotificationEntry
import com.alkisstam.taskbar.data.NotificationMessage
import com.alkisstam.taskbar.ui.common.AppIconImage
import com.alkisstam.taskbar.ui.common.toComposeShape
import com.alkisstam.taskbar.ui.theme.TaskbarOutlineGreen
import com.alkisstam.taskbar.ui.theme.glassSheen
import com.alkisstam.taskbar.ui.theme.GlassBackdrop
import com.alkisstam.taskbar.ui.theme.GlassBlur
import com.alkisstam.taskbar.ui.theme.grain
import com.alkisstam.taskbar.viewmodel.NotificationHistoryViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationHistoryPanel(
    viewModel: NotificationHistoryViewModel,
    iconForPackage: (String) -> Bitmap?,
    onDismiss: () -> Unit,
    onOpen: (NotificationEntry) -> Unit,
    panelOutlineEnabled: Boolean = false,
    translucentMode: Boolean = false,
    translucentAlpha: Float = 0.80f,
    grainAlpha: Float = 0.10f,
    surfaceTintColor: Long = 0L,
    dockBottomPadding: Dp = 0.dp,
    systemInsets: PaddingValues = PaddingValues(),
    iconShape: IconShape = IconShape.DEFAULT
) {
    val notifications by viewModel.notifications.collectAsState()
    val live by viewModel.live.collectAsState()
    val selected by viewModel.selectedPackage.collectAsState()
    // Entries are stored newest first, so this keeps the most recent apps leftmost.
    val packages = remember(notifications) { notifications.map { it.packageName }.distinct() }
    LaunchedEffect(packages, selected) {
        if (selected != null && selected !in packages) viewModel.selectedPackage.value = null
    }
    val grouped = remember(notifications, selected) {
        notifications.filter { selected == null || it.packageName == selected }.groupBy { it.packageName }
    }
    val expandedMap = remember { mutableStateMapOf<String, Boolean>() }
    val showPill = packages.size > 1
    var pillVisible by remember { mutableStateOf(true) }
    val pillScroll = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (available.y < -1f) pillVisible = false else if (available.y > 1f) pillVisible = true
                return Offset.Zero
            }
        }
    }
    val density = LocalDensity.current
    var bottomGapPx by remember { mutableIntStateOf(0) }
    val imeLift = with(density) { (WindowInsets.ime.getBottom(density) - bottomGapPx).coerceAtLeast(0).toDp() }

    val panelShape = RoundedCornerShape(24.dp)
    val panelColor = if (surfaceTintColor != 0L) Color(surfaceTintColor) else MaterialTheme.colorScheme.surface

    Box(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clickable(
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() }
                ) { onDismiss() }
        )

        Surface(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(systemInsets)
                .widthIn(max = PanelMaxWidth)
                .fillMaxSize()
                .padding(top = 4.dp, start = 2.dp, end = 2.dp)
                .padding(bottom = dockBottomPadding)
                .then(if (panelOutlineEnabled) Modifier.border(1.dp, TaskbarOutlineGreen, panelShape) else Modifier)
                .clip(panelShape)
                .grain(enabled = translucentMode && grainAlpha > 0f, alpha = grainAlpha)
                .glassSheen(enabled = translucentMode && !panelOutlineEnabled, shape = panelShape),
            shape = panelShape,
            color = if (translucentMode) panelColor.copy(alpha = GlassBlur.surfaceAlpha(translucentAlpha, screenBlurred = true)) else panelColor,
            contentColor = MaterialTheme.colorScheme.onSurface,
            tonalElevation = if (translucentMode || surfaceTintColor != 0L) 0.dp else 2.dp,
            shadowElevation = if (translucentMode) 0.dp else 8.dp
        ) {
            GlassBackdrop(enabled = translucentMode, cornerRadius = 24.dp, tint = panelColor.copy(alpha = translucentAlpha), screenBlurred = true) {
                Column(modifier = Modifier.fillMaxSize()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 4.dp, top = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.notification_history_title),
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.weight(1f)
                        )
                        if (notifications.isNotEmpty()) {
                            TextButton(onClick = { viewModel.clearAll() }) {
                                Text(stringResource(R.string.notification_history_clear_all))
                            }
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Default.Close, contentDescription = stringResource(R.string.notification_history_close))
                        }
                    }

                    if (notifications.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(
                                text = stringResource(R.string.notification_history_empty_state),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        Box(modifier = Modifier
                            .fillMaxSize()
                            .onGloballyPositioned { coords ->
                                val root = coords.findRootCoordinates()
                                bottomGapPx = (root.size.height - (coords.positionInRoot().y + coords.size.height)).toInt().coerceAtLeast(0)
                            }
                        ) {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize().nestedScroll(pillScroll),
                                contentPadding = PaddingValues(
                                    start = 12.dp,
                                    end = 12.dp,
                                    top = if (showPill) 8.dp + PillHeight + 8.dp else 8.dp,
                                    bottom = 8.dp + imeLift
                                ),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                grouped.forEach { (packageName, entries) ->
                                    if (entries.size == 1 || selected != null) {
                                        items(entries, key = { it.id }) { entry ->
                                            NotificationCard(entry, iconForPackage(packageName), true, iconShape, live[entry.id], viewModel, onOpen)
                                        }
                                    } else {
                                        val expanded = expandedMap[packageName] == true
                                        item(key = "group_$packageName") {
                                            NotificationGroupHeader(
                                                appLabel = entries[0].appLabel,
                                                icon = iconForPackage(packageName),
                                                count = entries.size,
                                                expanded = expanded,
                                                iconShape = iconShape,
                                                onToggle = { expandedMap[packageName] = !expanded }
                                            )
                                        }
                                        if (expanded) {
                                            items(entries, key = { it.id }) { entry ->
                                                NotificationCard(entry, null, false, iconShape, live[entry.id], viewModel, onOpen)
                                            }
                                        }
                                    }
                                }
                            }

                            androidx.compose.animation.AnimatedVisibility(
                                visible = showPill && pillVisible,
                                modifier = Modifier.align(Alignment.TopCenter).padding(top = 8.dp, start = 12.dp, end = 12.dp),
                                enter = slideInVertically { -it } + fadeIn(),
                                exit = slideOutVertically { -it } + fadeOut()
                            ) {
                                AppFilterPill(
                                    packages = packages,
                                    selected = selected,
                                    iconForPackage = iconForPackage,
                                    labelFor = { pkg -> notifications.firstOrNull { it.packageName == pkg }?.appLabel ?: pkg },
                                    iconShape = iconShape,
                                    onSelect = { pkg -> viewModel.selectedPackage.value = if (selected == pkg) null else pkg }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private val PillHeight = 52.dp

@Composable
private fun AppFilterPill(
    packages: List<String>,
    selected: String?,
    iconForPackage: (String) -> Bitmap?,
    labelFor: (String) -> String,
    iconShape: IconShape,
    onSelect: (String) -> Unit
) {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        shadowElevation = 4.dp,
        modifier = Modifier.height(PillHeight)
    ) {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            items(packages, key = { it }) { pkg ->
                val isSelected = pkg == selected
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(if (isSelected) MaterialTheme.colorScheme.secondaryContainer else Color.Transparent)
                        .clickable { onSelect(pkg) },
                    contentAlignment = Alignment.Center
                ) {
                    AppIconImage(
                        icon = iconForPackage(pkg),
                        contentDescription = labelFor(pkg),
                        shape = iconShape.toComposeShape(),
                        modifier = Modifier.size(if (isSelected) 28.dp else 32.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun NotificationCard(
    entry: NotificationEntry,
    icon: Bitmap?,
    showAppRow: Boolean,
    iconShape: IconShape,
    live: LiveNotif?,
    viewModel: NotificationHistoryViewModel,
    onOpen: (NotificationEntry) -> Unit
) {
    SwipeableNotificationCard(
        onClick = { onOpen(entry) },
        onDelete = { viewModel.remove(entry.id) }
    ) {
        NotificationEntryContent(
            entry = entry,
            icon = icon,
            showAppRow = showAppRow,
            iconShape = iconShape,
            actions = live?.actions.orEmpty(),
            onAction = { viewModel.sendAction(entry.id, it) },
            canReply = live?.reply != null,
            onReply = { viewModel.sendReply(entry.id, it) }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SwipeableNotificationCard(
    onClick: () -> Unit,
    onDelete: () -> Unit,
    content: @Composable () -> Unit
) {
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            if (value == SwipeToDismissBoxValue.StartToEnd || value == SwipeToDismissBoxValue.EndToStart) {
                onDelete()
            }
            true
        }
    )
    SwipeToDismissBox(
        state = dismissState,
        backgroundContent = {
            val direction = dismissState.dismissDirection
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        if (direction != null) MaterialTheme.colorScheme.errorContainer else Color.Transparent
                    )
            )
        }
    ) {
        Surface(
            onClick = onClick,
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            contentColor = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.fillMaxWidth()
        ) {
            content()
        }
    }
}

@Composable
private fun NotificationGroupHeader(
    appLabel: String,
    icon: Bitmap?,
    count: Int,
    expanded: Boolean,
    iconShape: IconShape = IconShape.DEFAULT,
    onToggle: () -> Unit
) {
    Surface(
        onClick = onToggle,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        contentColor = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(start = 12.dp, end = 12.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AppIconImage(
                icon = icon,
                contentDescription = appLabel,
                shape = iconShape.toComposeShape(),
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = appLabel,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = stringResource(R.string.notification_history_group_count, count),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                contentDescription = if (expanded) stringResource(R.string.notification_history_collapse) else stringResource(R.string.notification_history_expand),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun NotificationEntryContent(
    entry: NotificationEntry,
    icon: Bitmap?,
    showAppRow: Boolean,
    iconShape: IconShape = IconShape.DEFAULT,
    actions: List<Notification.Action> = emptyList(),
    onAction: (Notification.Action) -> Unit = {},
    canReply: Boolean = false,
    onReply: (String) -> Boolean = { false }
) {
    var replying by rememberSaveable(entry.id) { mutableStateOf(false) }
    Row(
        modifier = Modifier.padding(start = 12.dp, end = 12.dp, top = 10.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (showAppRow) {
            AppIconImage(
                icon = icon,
                contentDescription = entry.appLabel,
                shape = iconShape.toComposeShape(),
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (showAppRow) {
                    Text(
                        text = entry.appLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                } else {
                    Spacer(modifier = Modifier.weight(1f))
                }
                Text(
                    text = formatTimestamp(entry.timestamp),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (entry.title.isNotBlank()) {
                Text(
                    text = entry.title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (entry.messages.size > 1) {
                Conversation(entry.messages)
            } else if (entry.text.isNotBlank()) {
                Text(
                    text = entry.text,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (actions.isNotEmpty() || canReply) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (canReply) {
                        TextButton(onClick = { replying = !replying }) {
                            Text(
                                text = stringResource(R.string.notification_history_reply),
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 1
                            )
                        }
                    }
                    actions.forEach { action ->
                        TextButton(onClick = { onAction(action) }) {
                            Text(
                                text = action.title.toString(),
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
            AnimatedVisibility(visible = canReply && replying, enter = expandVertically(), exit = shrinkVertically()) {
                ReplyField(onSend = { text -> onReply(text).also { if (it) replying = false } })
            }
        }
    }
}

@Composable
private fun formatTimestamp(timestamp: Long): String {
    val diff = System.currentTimeMillis() - timestamp
    val minutes = diff / 60_000
    val hours = diff / 3_600_000
    val days = diff / 86_400_000
    return when {
        minutes < 1 -> stringResource(R.string.notification_history_time_just_now)
        minutes < 60 -> stringResource(R.string.notification_history_time_minutes_ago, minutes)
        hours < 24 -> stringResource(R.string.notification_history_time_hours_ago, hours)
        else -> stringResource(R.string.notification_history_time_days_ago, days)
    }
}

@Composable
private fun ReplyField(onSend: (String) -> Boolean) {
    var text by rememberSaveable { mutableStateOf("") }
    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current
    // Focusing before first layout crashes in ContentInViewNode (zero viewport)
    var fieldPlaced by remember { mutableStateOf(false) }
    if (fieldPlaced) {
        LaunchedEffect(Unit) {
            focusRequester.requestFocus()
            keyboardController?.show()
        }
    }
    val send = { if (text.isNotBlank() && onSend(text.trim())) text = "" }
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(top = 4.dp)) {
        OutlinedTextField(
            value = text,
            onValueChange = { text = it },
            placeholder = { Text(stringResource(R.string.notification_history_reply_hint)) },
            maxLines = 4,
            shape = RoundedCornerShape(20.dp),
            textStyle = MaterialTheme.typography.bodyMedium,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
            keyboardActions = KeyboardActions(onSend = { send() }),
            modifier = Modifier.weight(1f).focusRequester(focusRequester).onPlaced { fieldPlaced = true }
        )
        IconButton(onClick = send, enabled = text.isNotBlank()) {
            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = stringResource(R.string.notification_history_send))
        }
    }
}

@Composable
private fun Conversation(messages: List<NotificationMessage>) {
    var showAll by remember(messages) { mutableStateOf(false) }
    val hidden = messages.size - CollapsedMessages
    Column(verticalArrangement = Arrangement.spacedBy(2.dp), modifier = Modifier.padding(top = 2.dp)) {
        if (hidden > 0) {
            Text(
                text = if (showAll) stringResource(R.string.notification_history_show_less)
                else stringResource(R.string.notification_history_earlier_messages, hidden),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.clickable { showAll = !showAll }.padding(vertical = 4.dp)
            )
        }
        (if (showAll) messages else messages.takeLast(CollapsedMessages)).forEach { m ->
            Text(
                text = buildAnnotatedString {
                    if (m.sender.isNotBlank()) {
                        withStyle(SpanStyle(fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)) { append(m.sender) }
                        append("  ")
                    }
                    append(m.text)
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = if (showAll) Int.MAX_VALUE else 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private const val CollapsedMessages = 3
