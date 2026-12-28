/*
 * ArchiveTune (2026)
 * © Rukamori — github.com/rukamori
 * GPL-3.0 License | Contributors: see git history
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package dev.vxs.frostsoulx.ui.component

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SearchBarColors
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.SearchBarDefaults.TonalElevation
import androidx.compose.material3.Surface
import androidx.compose.material3.TextFieldColors
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.util.lerp
import dev.vxs.frostsoulx.constants.AppBarHeight
import dev.vxs.frostsoulx.ui.frostsoul.SearchTheme
import kotlin.math.max

@ExperimentalMaterial3Api
@Composable
fun TopSearch(
    query: TextFieldValue,
    onQueryChange: (TextFieldValue) -> Unit,
    onSearch: (String) -> Unit,
    active: Boolean,
    onActiveChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    placeholder: @Composable (() -> Unit)? = null,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    shape: Shape = SearchBarDefaults.inputFieldShape,
    colors: SearchBarColors =
        SearchBarDefaults.colors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    tonalElevation: Dp = SearchBarDefaults.TonalElevation,
    windowInsets: WindowInsets = WindowInsets.systemBars,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    focusRequester: FocusRequester = remember { FocusRequester() },
    leftFocusRequester: FocusRequester? = null,
    downFocusRequester: FocusRequester? = null,
    onCloseFinished: () -> Unit = {},
    content: @Composable ColumnScope.() -> Unit,
) {
    val suggestionsFocusRequester = remember { FocusRequester() }
    val animationProgress: Float by animateFloatAsState(
        targetValue = if (active) 1f else 0f,
        animationSpec =
            spring(
                dampingRatio = Spring.DampingRatioNoBouncy,
                stiffness = Spring.StiffnessMediumLow,
            ),
        label = "SearchBarAnimation",
    )

    LaunchedEffect(animationProgress, active) {
        if (!active && animationProgress <= 0.001f) {
            onCloseFinished()
        }
    }

    val clampedProgress = animationProgress.coerceIn(0f, 1f)

    val defaultInputFieldShape = SearchBarDefaults.inputFieldShape
    val defaultFullScreenShape = SearchBarDefaults.fullScreenShape
    val animatedShape by remember {
        derivedStateOf {
            when {
                shape == defaultInputFieldShape -> {
                    val animatedRadius = (SearchBarCornerRadius * (1f - clampedProgress)).coerceAtLeast(0.dp)
                    RoundedCornerShape(CornerSize(animatedRadius))
                }

                clampedProgress >= 1f -> {
                    defaultFullScreenShape
                }

                else -> {
                    shape
                }
            }
        }
    }

    val topInset = windowInsets.asPaddingValues().calculateTopPadding().coerceAtLeast(0.dp)
    val startInset = windowInsets.asPaddingValues().calculateStartPadding(LocalLayoutDirection.current).coerceAtLeast(0.dp)
    val endInset = windowInsets.asPaddingValues().calculateEndPadding(LocalLayoutDirection.current).coerceAtLeast(0.dp)

    val topPadding = (SearchBarVerticalPadding + topInset).coerceAtLeast(0.dp)
    val animatedSurfaceTopPadding = lerp(topPadding, 0.dp, clampedProgress).coerceAtLeast(0.dp)
    val animatedInputFieldPadding by remember(startInset, topPadding, endInset) {
        derivedStateOf {
            val p = animationProgress.coerceIn(0f, 1f)
            PaddingValues(
                start = (startInset * p).coerceAtLeast(0.dp),
                top = (topPadding * p).coerceAtLeast(0.dp),
                end = (endInset * p).coerceAtLeast(0.dp),
                bottom = (SearchBarVerticalPadding * p).coerceAtLeast(0.dp),
            )
        }
    }

    BoxWithConstraints(
        modifier = modifier.offset { IntOffset(x = 0, y = 0) },
        propagateMinConstraints = true,
    ) {
        val height: Dp
        val width: Dp
        val startPadding: Dp
        val endPadding: Dp
        with(LocalDensity.current) {
            val startWidth = constraints.maxWidth.toFloat()
            val startHeight =
                max(constraints.minHeight, InputFieldHeight.roundToPx())
                    .coerceAtMost(constraints.maxHeight)
                    .toFloat()
            val endWidth = constraints.maxWidth.toFloat()
            val endHeight = constraints.maxHeight.toFloat()

            height = lerp(startHeight, endHeight, clampedProgress).toDp().coerceAtLeast(0.dp)
            width = lerp(startWidth, endWidth, clampedProgress).toDp().coerceAtLeast(0.dp)
            startPadding =
                lerp(
                    (SearchBarHorizontalPadding + startInset).roundToPx().toFloat(),
                    0f,
                    clampedProgress,
                ).toDp().coerceAtLeast(0.dp)
            endPadding =
                lerp(
                    (SearchBarHorizontalPadding + endInset).roundToPx().toFloat(),
                    0f,
                    clampedProgress,
                ).toDp().coerceAtLeast(0.dp)
        }

        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(topInset + AppBarHeight)
                    .background(color = MaterialTheme.colorScheme.surface),
        )

        Surface(
            shape = animatedShape,
            color = colors.containerColor,
            contentColor = contentColorFor(colors.containerColor),
            tonalElevation = tonalElevation,
            modifier =
                Modifier
                    .padding(
                        top = animatedSurfaceTopPadding.coerceAtLeast(0.dp),
                        start = startPadding.coerceAtLeast(0.dp),
                        end = endPadding.coerceAtLeast(0.dp),
                    ).size(width = width, height = height),
        ) {
            Column {
                SearchBarInputField(
                    query = query,
                    onQueryChange = onQueryChange,
                    onSearch = onSearch,
                    active = active,
                    onActiveChange = onActiveChange,
                    modifier = Modifier.padding(animatedInputFieldPadding),
                    enabled = enabled,
                    placeholder = placeholder,
                    leadingIcon = leadingIcon,
                    trailingIcon = trailingIcon,
                    colors =
                        TextFieldDefaults.colors(
                            focusedTextColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            disabledContainerColor = Color.Transparent,
                            cursorColor = MaterialTheme.colorScheme.primary,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                        ),
                    interactionSource = interactionSource,
                    focusRequester = focusRequester,
                    leftFocusRequester = leftFocusRequester,
                    downFocusRequester = if (active) suggestionsFocusRequester else downFocusRequester,
                )

                val contentAlpha =
                    if (active) {
                        ((animationProgress - 0.25f) / 0.75f).coerceIn(0f, 1f)
                    } else {
                        ((animationProgress - 0.35f) / 0.65f).coerceIn(0f, 1f)
                    }

                if (animationProgress > 0.001f && contentAlpha > 0f) {
                    Column(
                        Modifier
                            .focusRequester(suggestionsFocusRequester)
                            .alpha(contentAlpha)
                            .graphicsLayer {
                                translationY = (1f - contentAlpha) * -12.dp.toPx()
                            },
                    ) {
                        HorizontalDivider(color = colors.dividerColor.copy(alpha = contentAlpha))
                        content()
                    }
                }
            }
        }
    }

    BackHandler(enabled = active) {
        onActiveChange(false)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SearchBarInputField(
    query: TextFieldValue,
    onQueryChange: (TextFieldValue) -> Unit,
    onSearch: (String) -> Unit,
    active: Boolean,
    onActiveChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    placeholder: @Composable (() -> Unit)? = null,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    colors: TextFieldColors,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    focusRequester: FocusRequester = remember { FocusRequester() },
    leftFocusRequester: FocusRequester? = null,
    downFocusRequester: FocusRequester? = null,
) {
    val coercedQuery = remember(query) { query.coerceTextRanges() }
    val focused = interactionSource.collectIsFocusedAsState().value
    val focusManager = LocalFocusManager.current
    val textColor =
        LocalTextStyle.current.color.takeOrElse {
            if (focused) colors.focusedTextColor else colors.unfocusedTextColor
        }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier =
            modifier
                .fillMaxWidth()
                .height(InputFieldHeight),
    ) {
        if (leadingIcon != null) {
            Spacer(Modifier.width(SearchBarIconOffsetX))
            leadingIcon()
        }

        BasicTextField(
            value = coercedQuery,
            onValueChange = { onQueryChange(it.coerceTextRanges()) },
            modifier =
                Modifier
                    .weight(1f)
                    .focusRequester(focusRequester)
                    .then(
                        if (leftFocusRequester != null || downFocusRequester != null) {
                            Modifier.focusProperties {
                                if (leftFocusRequester != null) left = leftFocusRequester
                                if (downFocusRequester != null) down = downFocusRequester
                            }
                        } else {
                            Modifier
                        },
                    ).pointerInput(Unit) {
                        awaitEachGesture {
                            awaitFirstDown(pass = PointerEventPass.Initial)
                            val upEvent = waitForUpOrCancellation(pass = PointerEventPass.Initial)
                            if (upEvent != null) {
                                onActiveChange(true)
                            }
                        }
                    }.semantics {
                        contentDescription = "Search"
                        if (active) {
                            stateDescription = "Suggestions available"
                        }
                    }.onKeyEvent { event ->
                        when (event.key) {
                            Key.Enter -> {
                                if (event.type == KeyEventType.KeyDown) {
                                    onSearch(coercedQuery.text)
                                }
                                true
                            }
                            Key.DirectionDown -> {
                                if (event.type == KeyEventType.KeyDown) {
                                    val moved = downFocusRequester?.let { target ->
                                        runCatching { target.requestFocus() }.isSuccess
                                    } ?: false
                                    if (!moved) {
                                        focusManager.moveFocus(FocusDirection.Down)
                                    }
                                }
                                true
                            }
                            else -> false
                        }
                    },
            enabled = enabled,
            singleLine = true,
                    textStyle = SearchTheme.InputTextStyle.copy(color = textColor),
            cursorBrush = SolidColor(colors.cursorColor),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { onSearch(coercedQuery.text) }),
            interactionSource = interactionSource,
            decorationBox = @Composable { innerTextField ->
                TextFieldDefaults.DecorationBox(
                    value = coercedQuery.text,
                    innerTextField = innerTextField,
                    enabled = enabled,
                    singleLine = true,
                    visualTransformation = VisualTransformation.None,
                    interactionSource = interactionSource,
                    placeholder = placeholder,
                    shape = SearchBarDefaults.inputFieldShape,
                    colors = colors,
                    contentPadding = PaddingValues(),
                    container = {},
                )
            },
        )

        if (trailingIcon != null) {
            trailingIcon()
            Spacer(Modifier.width(SearchBarIconOffsetX))
        }
    }
}

private fun TextFieldValue.coerceTextRanges(): TextFieldValue {
    val textLength = text.length
    val coercedSelection = selection.coerceInText(textLength)
    val coercedComposition = composition?.coerceInText(textLength)
    return if (coercedSelection == selection && coercedComposition == composition) {
        this
    } else {
        copy(selection = coercedSelection, composition = coercedComposition)
    }
}

private fun TextRange.coerceInText(textLength: Int): TextRange =
    TextRange(
        start = minOf(start, end).coerceIn(0, textLength),
        end = maxOf(start, end).coerceIn(0, textLength),
    )

// Measurement specs
val InputFieldHeight = 48.dp
private val SearchBarCornerRadius: Dp = 12.dp
internal val SearchBarVerticalPadding: Dp = 8.dp
internal val SearchBarHorizontalPadding: Dp = 16.dp
val SearchBarIconOffsetX: Dp = 4.dp
private const val AnimationDurationMillis: Int = 300
