/*
 * Copyright (c) 2025 Element Creations Ltd.
 * Copyright 2023-2025 New Vector Ltd.
 *
 * SPDX-License-Identifier: AGPL-3.0-only OR LicenseRef-Element-Commercial.
 * Please see LICENSE files in the repository root for full details.
 */

package io.element.android.libraries.emoji.impl.picker

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import io.element.android.compound.theme.ElementTheme
import io.element.android.compound.tokens.generated.CompoundIcons
import io.element.android.emojibasebindings.Emoji
import io.element.android.libraries.designsystem.preview.ElementPreview
import io.element.android.libraries.designsystem.preview.PreviewsDayNight
import io.element.android.libraries.designsystem.text.toSp
import io.element.android.libraries.designsystem.theme.components.Icon
import io.element.android.libraries.designsystem.theme.components.IconButton
import io.element.android.libraries.designsystem.theme.components.IconSource
import io.element.android.libraries.designsystem.theme.components.SearchBarResultState
import io.element.android.libraries.designsystem.theme.components.Text
import io.element.android.libraries.emoji.impl.R
import io.element.android.libraries.ui.strings.CommonStrings
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.ImmutableSet
import kotlinx.collections.immutable.persistentSetOf
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

/** Slightly larger than default tab icons; kept modest so the row stays dense. */
private val CategoryIconSize = 24.dp

private val EmojiSearchPillShape = RoundedCornerShape(percent = 50)

@Composable
internal fun EmojiPickerView(
    state: DefaultEmojiPickerState,
    onSelectEmoji: (Emoji) -> Unit,
    selectedEmojis: ImmutableSet<String>,
    modifier: Modifier = Modifier,
    onBackspace: (() -> Unit)? = null,
    contentDescription: @Composable (emoji: Emoji, isSelected: Boolean) -> String = { emoji, _ -> emoji.unicode },
) {
    val coroutineScope = rememberCoroutineScope()
    val pagerState = rememberPagerState(pageCount = { state.categories.size })
    var skinPickerEmoji by remember { mutableStateOf<Emoji?>(null) }
    val hasQuery = state.searchQuery.text.isNotEmpty()

    Column(
        modifier = modifier.padding(top = 12.dp),
    ) {
        // Pill search — stays inside the sheet; no square/blue focus chrome.
        EmojiSearchField(
            state = state.searchQuery,
            hasQuery = hasQuery,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 8.dp),
        )

        if (hasQuery) {
            when (val results = state.searchResults) {
                is SearchBarResultState.Results -> EmojiResults(
                    emojis = results.results,
                    isEmojiSelected = { selectedEmojis.contains(it.unicode) },
                    onSelectEmoji = onSelectEmoji,
                    onLongPress = { skinPickerEmoji = it },
                    skinPickerEmoji = skinPickerEmoji,
                    onDismissSkinPicker = { skinPickerEmoji = null },
                    selectedEmojis = selectedEmojis,
                    contentDescription = contentDescription,
                )
                is SearchBarResultState.NoResultsFound -> {
                    Spacer(Modifier.size(48.dp))
                    Text(
                        text = stringResource(CommonStrings.common_no_results),
                        textAlign = TextAlign.Center,
                        color = ElementTheme.colors.textSecondary,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                else -> Unit
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ScrollableTabRow(
                    selectedTabIndex = pagerState.currentPage.coerceIn(0, (state.categories.size - 1).coerceAtLeast(0)),
                    modifier = Modifier.weight(1f),
                    edgePadding = 8.dp,
                    containerColor = Color.Transparent,
                    contentColor = ElementTheme.colors.iconPrimary,
                    indicator = { tabPositions ->
                        if (pagerState.currentPage < tabPositions.size) {
                            TabRowDefaults.SecondaryIndicator(
                                Modifier.tabIndicatorOffset(tabPositions[pagerState.currentPage]),
                                color = ElementTheme.colors.iconPrimary,
                            )
                        }
                    },
                    divider = {},
                ) {
                    state.categories.forEachIndexed { index, category ->
                        Tab(
                            selected = pagerState.currentPage == index,
                            onClick = {
                                coroutineScope.launch { pagerState.animateScrollToPage(index) }
                            },
                            icon = {
                                when (category.icon) {
                                    is IconSource.Resource -> Icon(
                                        resourceId = category.icon.id,
                                        contentDescription = stringResource(id = category.titleId),
                                        modifier = Modifier.size(CategoryIconSize),
                                    )
                                    is IconSource.Vector -> Icon(
                                        imageVector = category.icon.vector,
                                        contentDescription = stringResource(id = category.titleId),
                                        modifier = Modifier.size(CategoryIconSize),
                                    )
                                }
                            },
                        )
                    }
                }
                if (onBackspace != null) {
                    BackspaceTab(onBackspace = onBackspace)
                }
            }

            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxWidth(),
            ) { index ->
                val emojis = state.categories[index].emojis
                EmojiResults(
                    emojis = emojis,
                    isEmojiSelected = { selectedEmojis.contains(it.unicode) },
                    onSelectEmoji = onSelectEmoji,
                    onLongPress = { skinPickerEmoji = it },
                    skinPickerEmoji = skinPickerEmoji,
                    onDismissSkinPicker = { skinPickerEmoji = null },
                    selectedEmojis = selectedEmojis,
                    contentDescription = contentDescription,
                )
            }
        }
    }
}

/** Height of the icon-only tabs in the category row, beside which the backspace key is placed. */
private val BackspaceTabHeight = 48.dp
private val BackspaceRepeatInitialDelay = 400.milliseconds
private val BackspaceRepeatInterval = 50.milliseconds

/**
 * Rounded search pill that keeps the same look focused or idle (no blue square border).
 */
@Composable
private fun EmojiSearchField(
    state: TextFieldState,
    hasQuery: Boolean,
    modifier: Modifier = Modifier,
) {
    val placeholder = stringResource(R.string.emoji_picker_search_placeholder)
    BasicTextField(
        state = state,
        modifier = modifier
            .height(44.dp)
            .clip(EmojiSearchPillShape)
            .background(ElementTheme.colors.bgSubtleSecondary),
        textStyle = ElementTheme.typography.fontBodyLgRegular.copy(color = ElementTheme.colors.textPrimary),
        cursorBrush = SolidColor(ElementTheme.colors.textPrimary),
        lineLimits = TextFieldLineLimits.SingleLine,
        decorator = { inner ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = CompoundIcons.Search(),
                    contentDescription = null,
                    tint = ElementTheme.colors.iconSecondary,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(Modifier.width(10.dp))
                Box(modifier = Modifier.weight(1f)) {
                    if (!hasQuery) {
                        Text(
                            text = placeholder,
                            style = ElementTheme.typography.fontBodyLgRegular,
                            color = ElementTheme.colors.textSecondary,
                        )
                    }
                    inner()
                }
                if (hasQuery) {
                    IconButton(
                        onClick = { state.clearText() },
                        modifier = Modifier.size(32.dp),
                    ) {
                        Icon(
                            imageVector = CompoundIcons.Close(),
                            contentDescription = stringResource(CommonStrings.action_clear),
                            tint = ElementTheme.colors.iconSecondary,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        },
    )
}

/**
 * Backspace key at the end of the category row when the picker replaces the system keyboard, per the design;
 * long-press repeats deletion identically to a keyboard backspace.
 */
@Composable
private fun BackspaceTab(
    onBackspace: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val currentOnBackspace by rememberUpdatedState(onBackspace)
    val interactionSource = remember { MutableInteractionSource() }
    val description = stringResource(R.string.emoji_picker_a11y_backspace)
    Box(
        modifier = modifier
            .width(48.dp)
            .height(BackspaceTabHeight)
            .semantics {
                role = Role.Button
                contentDescription = description
                onClick {
                    currentOnBackspace()
                    true
                }
            }
            .indication(interactionSource, ripple())
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = { offset ->
                        val press = PressInteraction.Press(offset)
                        interactionSource.emit(press)
                        coroutineScope {
                            val repeater = launch {
                                currentOnBackspace()
                                delay(BackspaceRepeatInitialDelay)
                                while (isActive) {
                                    currentOnBackspace()
                                    delay(BackspaceRepeatInterval)
                                }
                            }
                            val released = tryAwaitRelease()
                            repeater.cancel()
                            interactionSource.emit(if (released) PressInteraction.Release(press) else PressInteraction.Cancel(press))
                        }
                    },
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = CompoundIcons.BackspaceSolid(),
            contentDescription = null,
            modifier = Modifier.size(CategoryIconSize),
        )
    }
}

@Composable
private fun EmojiResults(
    emojis: ImmutableList<Emoji>,
    isEmojiSelected: (Emoji) -> Boolean,
    onSelectEmoji: (Emoji) -> Unit,
    onLongPress: (Emoji) -> Unit,
    skinPickerEmoji: Emoji?,
    onDismissSkinPicker: () -> Unit,
    selectedEmojis: ImmutableSet<String>,
    contentDescription: @Composable (emoji: Emoji, isSelected: Boolean) -> String,
) {
    LazyVerticalGrid(
        modifier = Modifier.fillMaxSize(),
        columns = GridCells.Adaptive(minSize = 48.dp),
        contentPadding = PaddingValues(vertical = 10.dp, horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        items(emojis, key = { it.unicode }) { item ->
            EmojiItem(
                modifier = Modifier.aspectRatio(1f),
                item = item,
                isSelected = isEmojiSelected(item),
                onSelectEmoji = onSelectEmoji,
                onLongPress = onLongPress,
                skinPickerEmoji = skinPickerEmoji,
                onDismissSkinPicker = onDismissSkinPicker,
                emojiSize = 32.dp.toSp(),
                selectedSkinUnicodes = selectedEmojis,
                hasSelectedSkin = item.skins?.any { skin -> skin.unicode in selectedEmojis } == true,
                contentDescription = contentDescription,
            )
        }
    }
}

@PreviewsDayNight
@Composable
internal fun EmojiPickerViewPreview(@PreviewParameter(DefaultEmojiPickerStatePreviewParam::class) state: DefaultEmojiPickerState) = ElementPreview {
    EmojiPickerView(
        state = state,
        onSelectEmoji = {},
        selectedEmojis = persistentSetOf("😀", "😄", "😃"),
        modifier = Modifier.fillMaxWidth(),
    )
}

@PreviewsDayNight
@Composable
internal fun EmojiPickerViewWithBackspacePreview(@PreviewParameter(
    DefaultEmojiPickerStatePreviewParam::class
) state: DefaultEmojiPickerState) = ElementPreview {
    EmojiPickerView(
        state = state,
        onSelectEmoji = {},
        selectedEmojis = persistentSetOf(),
        modifier = Modifier
            .fillMaxWidth()
            .height(300.dp),
        onBackspace = {},
    )
}
