/*
 * SPDX-License-Identifier: AGPL-3.0-or-later
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published
 * by the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

@file:Suppress("DEPRECATION")

package app.gyrolet.mpvrx.presentation.components

import android.annotation.SuppressLint
import android.content.res.Configuration.ORIENTATION_PORTRAIT
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.AnimationVector
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.TwoWayConverter
import androidx.compose.animation.core.VectorizedFiniteAnimationSpec
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.rememberSplineBasedDecay
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.AnchoredDraggableState
import androidx.compose.foundation.gestures.DraggableAnchors
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.anchoredDraggable
import androidx.compose.foundation.gestures.animateTo
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.ZeroCornerSize
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import app.gyrolet.mpvrx.ui.icons.AppIcon
import app.gyrolet.mpvrx.ui.icons.Icon
import app.gyrolet.mpvrx.ui.icons.Icons
import app.gyrolet.mpvrx.ui.liquidglass.LocalKyantPlayerBackdrop
import app.gyrolet.mpvrx.ui.liquidglass.LocalPlayerGlassSurfaceActive
import app.gyrolet.mpvrx.ui.liquidglass.playerGlassSurface
import app.gyrolet.mpvrx.ui.liquidglass.playerGlassSurfaceEnabled
import app.gyrolet.mpvrx.ui.player.controls.components.rememberTvInitialFocusRequester
import app.gyrolet.mpvrx.ui.player.controls.components.tvFocusGroup
import app.gyrolet.mpvrx.ui.player.controls.components.tvFocusHighlight
import app.gyrolet.mpvrx.ui.player.controls.components.tvInitialFocus
import app.gyrolet.mpvrx.ui.theme.AppMotion
import app.gyrolet.mpvrx.ui.theme.LocalMotionPolicy
import app.gyrolet.mpvrx.ui.theme.MotionPolicy
import app.gyrolet.mpvrx.ui.tv.TvSafeArea
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.launch
import kotlin.math.min
import kotlin.math.roundToInt

@SuppressLint("ConfigurationScreenWidthHeight")
@Composable
fun PlayerSheet(
  onDismissRequest: () -> Unit,
  modifier: Modifier = Modifier,
  tonalElevation: Dp = 0.dp,
  customMaxWidth: Dp? = null,
  customMaxHeight: Dp? = null,
  surfaceColor: Color? = null,
  isSwipeActive: Boolean = false,
  swipeOffset: Float = 0f,
  title: String? = null,
  actions: @Composable RowScope.() -> Unit = {},
  useFrostedGlass: Boolean = true,
  scrimAlpha: Float = 0f,
  dragToDismiss: Boolean = true,
  confirmDismiss: () -> Boolean = { true },
  leadingIcon: AppIcon? = null,
  subtitle: String? = null,
  showDragHandle: Boolean = true,
  scrollHeaderActions: Boolean = false,
  content: @Composable () -> Unit,
) {
  val scope = rememberCoroutineScope()
  val liquidGlassEnabled = playerGlassSurfaceEnabled()
  val playerBackdrop = LocalKyantPlayerBackdrop.current
  val isFrosted = useFrostedGlass && liquidGlassEnabled
  // TV/remote: request focus INTO the sheet content when it opens, so the D-pad can navigate/select
  // its rows instead of being trapped behind the (hidden) first-layer player controls. Ported from
  // mpvEx-TV; rememberTvInitialFocusRequester retries across the entrance animation and is TV-gated.
  val sheetInitialFocus = rememberTvInitialFocusRequester()
  val reducedMotion = AppMotion.playerReducedMotion()
  // Reduced motion shortens the sheet's travel. It does not remove the scrim,
  // which is what makes the sheet modal rather than a panel floating over a
  // still-live screen.
  val currentSheetSpec by rememberUpdatedState<FiniteAnimationSpec<Float>>(
    if (reducedMotion) AppMotion.ReducedAlpha else AppMotion.noBounce(380f),
  )
  val sheetAnimationSpec =
    remember {
      object : FiniteAnimationSpec<Float> {
        override fun <Vector : AnimationVector> vectorize(
          converter: TwoWayConverter<Float, Vector>,
        ): VectorizedFiniteAnimationSpec<Vector> = currentSheetSpec.vectorize(converter)
      }
    }
  val density = LocalDensity.current
  val latestOnDismissRequest by rememberUpdatedState(onDismissRequest)
  val isLandscape = LocalConfiguration.current.orientation != ORIENTATION_PORTRAIT
  val maxWidth = customMaxWidth ?: if (isLandscape) 420.dp else 380.dp
  val isImeVisible = WindowInsets.ime.getBottom(density) > 0
  val maxHeight =
    customMaxHeight ?: when {
      isImeVisible -> LocalConfiguration.current.screenHeightDp.dp
      LocalConfiguration.current.orientation == ORIENTATION_PORTRAIT ->
        LocalConfiguration.current.screenHeightDp.dp * .85f
      else -> LocalConfiguration.current.screenHeightDp.dp
    }

  val screenWidthPx =
    with(density) {
      LocalConfiguration.current.screenWidthDp.dp
        .toPx()
    }
  val decayAnimationSpec = rememberSplineBasedDecay<Float>()
  val anchoredDraggableState =
    remember {
      AnchoredDraggableState(
        initialValue = 1,
        snapAnimationSpec = sheetAnimationSpec,
        decayAnimationSpec = decayAnimationSpec,
        positionalThreshold = { with(density) { 56.dp.toPx() } },
        velocityThreshold = { with(density) { 125.dp.toPx() } },
      )
    }
  // The bottom-aligned sheet has left the screen once it travelled its own height; the rest of
  // the spring toward the closed anchor is invisible.
  val sheetOffscreen: () -> Boolean = {
    val offset = anchoredDraggableState.offset
    sheetHeightPx > 0 && offset.isFinite() && offset >= sheetHeightPx - 1f
  }

  val scaledSwipeOffset = swipeOffset * 2f
  val currentIsSwipeActive by rememberUpdatedState(isSwipeActive)
  val currentScaledSwipeOffset by rememberUpdatedState(scaledSwipeOffset)
  val width =
    if (anchoredDraggableState.anchors.size > 0) {
      anchoredDraggableState.anchors.positionOf(1)
    } else {
      screenWidthPx
    }

  val latestConfirmDismiss by rememberUpdatedState(confirmDismiss)
  val internalOnDismissRequest: () -> Unit = {
    if (latestConfirmDismiss()) {
      scope.launch {
        try {
          anchoredDraggableState.animateTo(1)
        } finally {
          latestOnDismissRequest()
        }
      }
    }
  }
  Box(
    modifier =
      Modifier
        .fillMaxSize()
        // Focus stays inside the sheet and doesn't get trapped by an outer scrim.
        .focusProperties { canFocus = false }
        .imePadding()
        .onSizeChanged {
          val anchors =
            DraggableAnchors {
              0 at 0f
              1 at it.width.toFloat()
            }
          anchoredDraggableState.updateAnchors(anchors)
        },
    contentAlignment = Alignment.CenterEnd,
  ) {
    val sheetShape = MaterialTheme.shapes.extraLarge
    val baseContainerColor = surfaceColor ?: MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.94f)
    val glassModifier = Modifier.playerGlassSurface(
      backdrop = playerBackdrop.takeIf { isFrosted },
      shape = sheetShape,
      containerColor = baseContainerColor,
      enabled = isFrosted,
    )

    Surface(
      modifier =
        Modifier
          .sizeIn(maxWidth = maxWidth, maxHeight = maxHeight)
          .fillMaxHeight(if (isLandscape) 0.95f else 0.85f)
          .padding(end = 12.dp, top = 8.dp, bottom = 8.dp)
          .focusProperties { canFocus = false }
          .clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = {},
          ).then(glassModifier)
          .then(modifier)
          .tvFocusGroup()
          .tvInitialFocus(sheetInitialFocus)
          .offset {
            val baseOffset =
              anchoredDraggableState.offset
                .takeIf { it.isFinite() }
                ?: screenWidthPx
            IntOffset(baseOffset.roundToInt().coerceAtLeast(0), 0)
          }.graphicsLayer {
            this.alpha = if (anchoredDraggableState.anchors.size > 0) 1f else 0f
          }.anchoredDraggable(
            state = anchoredDraggableState,
            orientation = Orientation.Horizontal,
          ).windowInsetsPadding(
            WindowInsets.systemBars
              .only(WindowInsetsSides.Horizontal + WindowInsetsSides.Vertical),
          ),
      shape = sheetShape,
      color = if (isFrosted) Color.Transparent else baseContainerColor,
      tonalElevation = if (tonalElevation > 0.dp) tonalElevation else 2.dp,
      content = {
        BackHandler(
          enabled = anchoredDraggableState.targetValue == 0,
          onBack = internalOnDismissRequest,
        )
        CompositionLocalProvider(
          LocalPlayerGlassSurfaceActive provides isFrosted,
          LocalMotionPolicy provides MotionPolicy(reduceMotion = reducedMotion),
          androidx.compose.material3.LocalContentColor provides MaterialTheme.colorScheme.onSurface,
        ) {
          Column(
            // The keyboard already covers the navigation bar; its padding would push content under the IME.
            modifier =
              if (isImeVisible) {
                Modifier.fillMaxWidth()
              } else {
                Modifier.fillMaxWidth().navigationBarsPadding().padding(bottom = 12.dp)
              },
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            PlayerSheetDragHandle(visible = showDragHandle)
            PlayerSheetHeader(
              title = title,
              leadingContent = { SheetHeaderIcon(leadingIcon) },
              subtitle = subtitle,
              scrollActions = scrollHeaderActions,
              onDismissRequest = internalOnDismissRequest,
              actions = actions,
            )
            Box(Modifier.fillMaxWidth().weight(1f, fill = false)) {
              content()
            }
          }
        }
      },
    )

    LaunchedEffect(anchoredDraggableState, screenWidthPx) {
      snapshotFlow {
        Triple(
          currentIsSwipeActive,
          currentScaledSwipeOffset,
          anchoredDraggableState.anchors.size,
        )
      }.collectLatest { (swipeActive, latestSwipeOffset, anchorCount) ->
        if (swipeActive && anchorCount > 0) {
          val closedOffset = anchoredDraggableState.anchors.positionOf(1)
          val currentOffset = anchoredDraggableState.offset
          if (closedOffset.isFinite() && currentOffset.isFinite()) {
            val targetOffset = (closedOffset + latestSwipeOffset).coerceIn(0f, screenWidthPx)
            anchoredDraggableState.dispatchRawDelta(targetOffset - currentOffset)
          }
        }
      }
    }

    var wasSwipeActive by remember { mutableStateOf(false) }
    LaunchedEffect(anchoredDraggableState, isSwipeActive) {
      if (isSwipeActive) {
        wasSwipeActive = true
      } else {
        if (wasSwipeActive) {
          val currentOffset = anchoredDraggableState.offset
          // Settle to closed (1) if dragged right by more than 40% of the panel width
          val target = if (currentOffset >= width * 0.4f) 1 else 0
          anchoredDraggableState.animateTo(target)
          if (target == 1) {
            latestOnDismissRequest()
          }
          wasSwipeActive = false
        } else {
          // Open animation
          snapshotFlow { anchoredDraggableState.anchors.size }
            .filter { it > 0 }
            .collectLatest {
              anchoredDraggableState.animateTo(0)
            }
        }
      }
    }

    var wasOpened by remember { mutableStateOf(false) }
    LaunchedEffect(anchoredDraggableState) {
      snapshotFlow { anchoredDraggableState.currentValue }
        .collectLatest { value ->
          if (value == 0) {
            wasOpened = true
          } else if (value == 1 && wasOpened) {
            latestOnDismissRequest()
          }
        }
    }
  }
}

@Composable
fun PlayerSheetDragHandle(
  modifier: Modifier = Modifier,
  visible: Boolean = true,
  compact: Boolean = false,
) {
  Box(
    modifier
      .fillMaxWidth()
      .padding(top = if (compact) 8.dp else 12.dp, bottom = if (compact) 6.dp else 12.dp),
    contentAlignment = Alignment.Center,
  ) {
    Box(
      Modifier
        .size(width = 34.dp, height = 4.dp)
        .background(
          if (visible) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f) else Color.Transparent,
          RoundedCornerShape(2.dp),
        ),
    )
  }
}

@Composable
internal fun SheetHeaderIcon(icon: AppIcon?) {
  if (icon != null) Icon(icon, null, Modifier.size(22.dp), tint = MaterialTheme.colorScheme.primary)
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun bottomAttachedSheetShape(television: Boolean): Shape {
  val shape = MaterialTheme.shapes.extraLargeIncreased
  return if (television) shape else shape.copy(bottomStart = ZeroCornerSize, bottomEnd = ZeroCornerSize)
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun PlayerSheetHeader(
  title: String?,
  modifier: Modifier = Modifier,
  leadingContent: (@Composable () -> Unit)? = null,
  subtitle: String? = null,
  titleContent: (@Composable () -> Unit)? = null,
  scrollActions: Boolean = false,
  onDismissRequest: (() -> Unit)? = null,
  actions: @Composable RowScope.() -> Unit = {},
) {
  Column(modifier.fillMaxWidth()) {
    BoxWithConstraints(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
      val actionMaxWidth = maxWidth / 2
      Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        leadingContent?.invoke()
        if (!title.isNullOrBlank() || titleContent != null || subtitle != null) {
          val titleWidth = if (scrollActions) Modifier.widthIn(max = 120.dp) else Modifier.weight(1f)
          Column(titleWidth.padding(vertical = 6.dp)) {
            if (titleContent != null) {
              titleContent()
            } else if (!title.isNullOrBlank()) {
              Text(
                text = title,
                modifier = Modifier.semantics { heading() },
                style = MaterialTheme.typography.titleMediumEmphasized,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
              )
            }
            if (subtitle != null) {
              Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        } else {
          Spacer(Modifier.weight(1f))
        }
        Row(
          modifier =
            (if (scrollActions) Modifier.weight(1f) else Modifier.widthIn(max = actionMaxWidth))
              .horizontalScroll(rememberScrollState(), reverseScrolling = true),
          horizontalArrangement = Arrangement.End,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          actions()
          if (onDismissRequest != null) {
            IconButton(
              onClick = onDismissRequest,
              modifier = Modifier.size(40.dp),
            ) {
              Icon(
                Icons.RoundedFilled.Close,
                contentDescription = null,
                modifier = Modifier.size(24.dp),
              )
            }
          }
        }
      }
    }
    HorizontalDivider(
      modifier = Modifier.padding(horizontal = 12.dp),
      color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
    )
  }
}

@Composable
fun PlayerSheetSectionHeader(
  title: String,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier =
      modifier
        .fillMaxWidth()
        .padding(horizontal = 20.dp, vertical = 12.dp)
        .semantics { heading() },
    horizontalArrangement =
      androidx.compose.foundation.layout.Arrangement
        .spacedBy(10.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Surface(
      modifier = Modifier.size(width = 4.dp, height = 24.dp),
      shape = MaterialTheme.shapes.extraSmall,
      color = MaterialTheme.colorScheme.primary,
      content = {},
    )
    Text(
      text = title,
      style = MaterialTheme.typography.labelLargeEmphasized,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayerSheetAction(
  icon: AppIcon,
  label: String,
  onClick: () -> Unit,
  enabled: Boolean = true,
  highlighted: Boolean = false,
) {
  TooltipBox(
    positionProvider = TooltipDefaults.rememberTooltipPositionProvider(TooltipAnchorPosition.Above),
    tooltip = { PlainTooltip { Text(label) } },
    state = rememberTooltipState(),
  ) {
    IconButton(
      onClick = onClick,
      enabled = enabled,
      shapes = IconButtonDefaults.shapes(),
      modifier = Modifier.size(48.dp).tvFocusHighlight(MaterialTheme.shapes.medium),
    ) {
      Icon(
        icon,
        contentDescription = label,
        modifier = Modifier.size(22.dp),
        tint =
          if (enabled &&
            highlighted
          ) {
            MaterialTheme.colorScheme.primary
          } else {
            androidx.compose.material3.LocalContentColor.current
          },
      )
    }
  }
}

private fun <T> AnchoredDraggableState<T>.preUpPostDownNestedScrollConnection() =
  object : NestedScrollConnection {
    override fun onPreScroll(
      available: Offset,
      source: NestedScrollSource,
    ): Offset {
      val delta = available.toFloat()
      return if (delta < 0 && source == NestedScrollSource.UserInput) {
        dispatchRawDelta(delta).toOffset()
      } else {
        Offset.Zero
      }
    }

    override fun onPostScroll(
      consumed: Offset,
      available: Offset,
      source: NestedScrollSource,
    ): Offset =
      if (source == NestedScrollSource.UserInput) {
        dispatchRawDelta(available.toFloat()).toOffset()
      } else {
        Offset.Zero
      }

    override suspend fun onPreFling(available: Velocity): Velocity {
      val toFling = available.toFloat()
      return if (toFling < 0 && offset > anchors.minPosition()) {
        settle(toFling)
        available
      } else {
        Velocity.Zero
      }
    }

    override suspend fun onPostFling(
      consumed: Velocity,
      available: Velocity,
    ): Velocity {
      val toFling = available.toFloat()
      return if (toFling > 0) {
        settle(toFling)
        available
      } else {
        Velocity.Zero
      }
    }

    private fun Float.toOffset(): Offset = Offset(0f, this)

    @JvmName("velocityToFloat")
    private fun Velocity.toFloat() = y

    private fun Offset.toFloat(): Float = y
  }
