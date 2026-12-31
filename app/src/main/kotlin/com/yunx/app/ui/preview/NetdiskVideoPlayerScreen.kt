/*
 * YunX (云析) - A network drive share-link parser and high-speed downloader for Android.
 * Copyright (C) 2026 CYQawa
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.yunx.app.ui.preview

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.ActivityInfo
import android.media.AudioManager
import android.os.Build
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ViewList
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SwapVert
import androidx.compose.material.icons.rounded.Brightness6
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.FastRewind
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.hls.HlsMediaSource
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.yunx.app.data.network.model.ShareFile
import com.yunx.app.data.network.video.VideoHttp
import com.yunx.app.data.preview.NetdiskResolvedVideoStream
import com.yunx.app.data.preview.NetdiskVideoCatalog
import com.yunx.app.data.preview.NetdiskVideoPlaybackDefaults
import com.yunx.app.data.preview.NetdiskVideoPreviewRequest
import com.yunx.app.data.preview.VideoAspectMode
import com.yunx.app.data.preview.VideoPlayMode
import com.yunx.app.data.preview.VideoPlaybackHistory
import com.yunx.app.ui.rememberGlobalSnackbarHostState
import com.yunx.app.ui.resolve.formatSize
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.abs
import kotlin.math.roundToInt

/** 控制栏上方展开的轻量化面板 */
private enum class AndroidPlayerStrip {
    NONE, SPEED, PLAY_MODE, MORE
}

/** 手势实时指示浮层 */
private sealed interface GestureOverlay {
    data class Seek(val targetMs: Long, val durationMs: Long, val deltaMs: Long) : GestureOverlay
    data class Brightness(val percent: Int) : GestureOverlay
    data class Volume(val percent: Int) : GestureOverlay
    data class DoubleTapSeek(val forward: Boolean) : GestureOverlay
    data object Boost2x : GestureOverlay
}

/** 独立后台作用域：确保播放器关闭后仍能安全清理网盘云端临时目录 */
private val androidPlayerCleanupScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

/**
 * 极简主题自适应网盘视频在线播放器（Android Media3 ExoPlayer）。
 *
 * 设计特点：
 * - 点击网盘文件列表中的视频直接开播，选集抽屉默认收起不侵占画面；
 * - 顶栏、底部控制条、功能展开条、选集面板与状态卡片 100% 取用 `MaterialTheme.colorScheme`，
 *   自动贴合云析的浅色、深色、Android 12+ 动态取色与自定义种子色；
 * - 支持真横屏沉浸全屏（隐藏状态栏/导航栏 + 适配挖孔屏边缘 + 3.2 秒自动隐去 HUD）、
 *   连播（自动连播含 3 秒倒计时 / 单集循环 / 列表循环 / 播完暂停）、`0.5x~3.0x` 无缝倍速、
 *   画面比例（适应 / 裁剪铺满 / 拉伸铺满）、方格/列表选集与搜索、断点续播记忆、
 *   以及完整移动端手势（双击快进退/暂停、长按 2x 倍速、横滑进度、左滑亮度、右滑音量）。
 */
@androidx.annotation.OptIn(UnstableApi::class)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NetdiskVideoPlayerScreen(
    request: NetdiskVideoPreviewRequest,
    onResolveStream: suspend (ShareFile) -> Result<NetdiskResolvedVideoStream>,
    onDownloadFile: ((ShareFile) -> Unit)? = null,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val view = LocalView.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val snackbarHostState = rememberGlobalSnackbarHostState()
    val history = remember(context) { VideoPlaybackHistory.get(context) }

    val playlist = request.playlist
    var currentIndex by remember(request) {
        mutableIntStateOf(request.initialIndex.coerceIn(0, (playlist.size - 1).coerceAtLeast(0)))
    }
    val currentFile = playlist.getOrNull(currentIndex)

    // 持久化播放器偏好
    var playMode by remember { mutableStateOf(history.preferredPlayMode) }
    var rate by remember { mutableFloatStateOf(history.preferredRate) }
    var aspectMode by remember { mutableStateOf(history.preferredAspectMode) }

    // 界面状态：极简模式默认收起选集，点击视频直入大画面
    var fullscreen by remember(request) { mutableStateOf(false) }
    var hudVisible by remember(request) { mutableStateOf(true) }
    var hudTouchNonce by remember { mutableIntStateOf(0) }
    var showEpisodePanel by remember(request) { mutableStateOf(false) }
    var drawerGridMode by remember { mutableStateOf(playlist.size >= 8) }
    var drawerReversed by remember { mutableStateOf(false) }
    var drawerQuery by remember(request) { mutableStateOf("") }
    var activeStrip by remember { mutableStateOf(AndroidPlayerStrip.NONE) }
    var historyVersion by remember { mutableIntStateOf(0) }

    // 轻提示 / 断点续播 / 3 秒自动连播倒计时 / 手势指示
    var feedbackToast by remember { mutableStateOf<String?>(null) }
    var resumeBannerMs by remember { mutableStateOf<Long?>(null) }
    var autoNextTargetIndex by remember { mutableStateOf<Int?>(null) }
    var autoNextSeconds by remember { mutableIntStateOf(3) }
    var gestureOverlay by remember { mutableStateOf<GestureOverlay?>(null) }
    var longPressBoosting by remember { mutableStateOf(false) }
    var sliderDragging by remember { mutableStateOf(false) }

    // 当前集解析状态
    var reloadNonce by remember { mutableIntStateOf(0) }
    var forcedStartMs by remember { mutableStateOf<Long?>(null) }
    var resolving by remember { mutableStateOf(true) }
    var resolveError by remember { mutableStateOf<String?>(null) }
    var resolvedStream by remember { mutableStateOf<NetdiskResolvedVideoStream?>(null) }
    var episodeStartMs by remember { mutableLongStateOf(0L) }
    var consumedPreResolved by remember(request) { mutableStateOf(false) }
    val pendingCleanups = remember { mutableListOf<suspend () -> Unit>() }

    // 播放器实时状态
    var playing by remember { mutableStateOf(false) }
    var buffering by remember { mutableStateOf(false) }
    var ended by remember { mutableStateOf(false) }
    var playerError by remember { mutableStateOf<String?>(null) }
    var positionMs by remember { mutableLongStateOf(0L) }
    var durationMs by remember { mutableLongStateOf(0L) }
    var bufferedFraction by remember { mutableFloatStateOf(0f) }

    fun showToast(msg: String) {
        feedbackToast = msg
    }

    fun wakeHud() {
        hudVisible = true
        hudTouchNonce++
    }

    fun drainCleanupsAsync() {
        val tasks = synchronized(pendingCleanups) {
            pendingCleanups.toList().also { pendingCleanups.clear() }
        }
        tasks.forEach { cleanup ->
            androidPlayerCleanupScope.launch { runCatching { cleanup() } }
        }
    }

    fun switchToEpisode(index: Int, startFromZero: Boolean = false) {
        if (index !in playlist.indices) return
        autoNextTargetIndex = null
        resumeBannerMs = null
        ended = false
        playerError = null
        forcedStartMs = if (startFromZero) 0L else null
        if (index == currentIndex) {
            reloadNonce++
        } else {
            currentIndex = index
        }
    }

    fun goPrevEpisode() {
        val prev = NetdiskVideoPlaybackDefaults.computeManualPrevIndex(currentIndex, playlist.size, playMode)
        if (prev != null) {
            switchToEpisode(prev)
            showToast("上一集：${NetdiskVideoCatalog.displayTitle(playlist[prev].fname)}")
        } else {
            showToast("已经是第 1 集了")
        }
    }

    fun goNextEpisode() {
        val next = NetdiskVideoPlaybackDefaults.computeManualNextIndex(currentIndex, playlist.size, playMode)
        if (next != null) {
            switchToEpisode(next)
            showToast("下一集：${NetdiskVideoCatalog.displayTitle(playlist[next].fname)}")
        } else {
            showToast("已经是最后一集了")
        }
    }

    // ---- 退出播放器时清理云端临时目录与还原窗口状态 ----
    DisposableEffect(request) {
        onDispose {
            drainCleanupsAsync()
            activity?.let { act ->
                act.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                act.window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                val lp = act.window.attributes
                if (lp.screenBrightness != WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE) {
                    lp.screenBrightness = WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
                    act.window.attributes = lp
                }
                val controller = WindowCompat.getInsetsController(act.window, view)
                controller.show(WindowInsetsCompat.Type.systemBars())
            }
        }
    }

    // ---- 横屏沉浸全屏控制 ----
    var wasFullscreen by remember { mutableStateOf(false) }
    LaunchedEffect(fullscreen, activity) {
        val act = activity ?: return@LaunchedEffect
        val controller = WindowCompat.getInsetsController(act.window, view)
        if (fullscreen) {
            wasFullscreen = true
            act.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
            controller.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            controller.hide(WindowInsetsCompat.Type.systemBars())
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                act.window.attributes = act.window.attributes.apply {
                    layoutInDisplayCutoutMode =
                        WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
                }
            }
        } else {
            controller.show(WindowInsetsCompat.Type.systemBars())
            if (wasFullscreen) {
                wasFullscreen = false
                act.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                delay(400L)
                if (!fullscreen) {
                    act.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                }
            }
        }
    }

    // 播放中保持屏幕常亮
    DisposableEffect(playing, activity) {
        val window = activity?.window
        if (playing) {
            window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    // 全屏下 3.2 秒无交互自动隐藏 HUD
    LaunchedEffect(fullscreen, hudVisible, hudTouchNonce, sliderDragging, activeStrip, showEpisodePanel, autoNextTargetIndex) {
        if (!fullscreen || !hudVisible) return@LaunchedEffect
        val pinned = sliderDragging || activeStrip != AndroidPlayerStrip.NONE ||
            showEpisodePanel || autoNextTargetIndex != null
        if (pinned) return@LaunchedEffect
        delay(3_200L)
        hudVisible = false
    }

    // 切换全屏时自动展开一次 HUD 并收起选集
    LaunchedEffect(fullscreen) {
        activeStrip = AndroidPlayerStrip.NONE
        showEpisodePanel = false
        wakeHud()
    }

    // 自动消失的轻提示
    LaunchedEffect(feedbackToast) {
        if (feedbackToast != null) {
            delay(2_200L)
            feedbackToast = null
        }
    }

    // 断点续播提示自动消失
    LaunchedEffect(resumeBannerMs) {
        if (resumeBannerMs != null) {
            delay(6_500L)
            resumeBannerMs = null
        }
    }

    // 3 秒自动连播倒计时
    LaunchedEffect(autoNextTargetIndex) {
        val target = autoNextTargetIndex ?: return@LaunchedEffect
        for (sec in 3 downTo 1) {
            autoNextSeconds = sec
            delay(1_000L)
        }
        if (autoNextTargetIndex == target) {
            autoNextTargetIndex = null
            switchToEpisode(target, startFromZero = false)
        }
    }

    // ---- 解析当前集直链 ----
    LaunchedEffect(currentFile?.fid, reloadNonce) {
        val file = currentFile ?: return@LaunchedEffect
        autoNextTargetIndex = null
        drainCleanupsAsync()
        resolvedStream = null
        resolveError = null
        playerError = null
        ended = false
        positionMs = 0L
        durationMs = 0L
        bufferedFraction = 0f
        resolving = true

        val resumeMs = forcedStartMs ?: history.resumePositionMs(request.shareId, file.fid)
        forcedStartMs = null
        episodeStartMs = resumeMs
        resumeBannerMs = if (resumeMs >= 10_000L) resumeMs else null

        val pre = request.preResolvedStream
        if (!consumedPreResolved && pre != null && request.preResolvedFid == file.fid) {
            consumedPreResolved = true
            pre.cleanupAction?.let { synchronized(pendingCleanups) { pendingCleanups.add(it) } }
            resolvedStream = pre
            resolving = false
            return@LaunchedEffect
        }

        val result = withContext(Dispatchers.IO + NonCancellable) {
            onResolveStream(file)
        }
        result.onSuccess { stream ->
            stream.cleanupAction?.let { synchronized(pendingCleanups) { pendingCleanups.add(it) } }
            resolvedStream = stream
        }.onFailure { err ->
            resolveError = err.message ?: "获取视频播放地址失败"
        }
        resolving = false
    }

    // ---- 按当前解析流创建 ExoPlayer ----
    val activeStream = resolvedStream
    val player: ExoPlayer? = remember(context, activeStream) {
        val stream = activeStream ?: return@remember null
        val dsFactory = buildHttpDataSourceFactory(stream.headers)
        ExoPlayer.Builder(context)
            .setMediaSourceFactory(DefaultMediaSourceFactory(dsFactory))
            .setLoadControl(buildFastStartLoadControl())
            .build()
    }

    val currentPlayModeState = rememberUpdatedState(playMode)
    val currentIndexState = rememberUpdatedState(currentIndex)
    val currentFileState = rememberUpdatedState(currentFile)

    DisposableEffect(player, activeStream) {
        val p = player ?: return@DisposableEffect onDispose {}
        val stream = activeStream ?: return@DisposableEffect onDispose {}
        var handledEnd = false

        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                playing = isPlaying
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                buffering = playbackState == Player.STATE_BUFFERING
                if (playbackState == Player.STATE_READY) {
                    val dur = p.duration
                    if (dur > 0L) durationMs = dur
                }
                if (playbackState == Player.STATE_ENDED && !handledEnd) {
                    handledEnd = true
                    ended = true
                    val finalDur = p.duration.takeIf { it > 0L } ?: durationMs
                    history.markCompleted(request.shareId, stream.file.fid, finalDur)
                    historyVersion++
                    when (currentPlayModeState.value) {
                        VideoPlayMode.REPEAT_ONE -> {
                            showToast("单集循环：重新播放")
                            switchToEpisode(currentIndexState.value, startFromZero = true)
                        }
                        VideoPlayMode.AUTO_NEXT, VideoPlayMode.REPEAT_ALL -> {
                            val nextIdx = NetdiskVideoPlaybackDefaults.computeNextIndex(
                                currentIndexState.value,
                                playlist.size,
                                currentPlayModeState.value
                            )
                            if (nextIdx != null && (nextIdx != currentIndexState.value || playlist.size == 1)) {
                                if (playlist.size == 1 && currentPlayModeState.value == VideoPlayMode.REPEAT_ALL) {
                                    switchToEpisode(0, startFromZero = true)
                                } else {
                                    autoNextSeconds = 3
                                    autoNextTargetIndex = nextIdx
                                    if (fullscreen) wakeHud()
                                }
                            }
                        }
                        VideoPlayMode.STOP_AFTER_ONE -> Unit
                    }
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                buffering = false
                playerError = "播放失败（${error.errorCodeName}）：${error.cause?.message ?: error.message ?: "请重试"}"
            }
        }
        p.addListener(listener)

        val dsFactory = buildHttpDataSourceFactory(stream.headers)
        if (stream.isHls || stream.url.contains(".m3u8", ignoreCase = true)) {
            p.setMediaSource(HlsMediaSource.Factory(dsFactory).createMediaSource(MediaItem.fromUri(stream.url)))
        } else {
            p.setMediaItem(MediaItem.fromUri(stream.url))
        }
        p.setPlaybackParameters(PlaybackParameters(if (longPressBoosting) 2.0f else rate))
        if (episodeStartMs > 0L) {
            p.seekTo(episodeStartMs)
        }
        p.playWhenReady = true
        p.prepare()

        onDispose {
            p.removeListener(listener)
            val file = currentFileState.value
            val pos = p.currentPosition.coerceAtLeast(0L)
            val dur = p.duration.takeIf { it > 0L } ?: durationMs
            if (file != null && pos > 0L) {
                history.saveProgress(request.shareId, file.fid, pos, dur)
                historyVersion++
            }
            p.release()
        }
    }

    // 实时同步倍速（含长按临时 2.0x）
    LaunchedEffect(player, rate, longPressBoosting) {
        val targetRate = if (longPressBoosting) 2.0f else rate
        player?.setPlaybackParameters(PlaybackParameters(targetRate))
    }

    // 退后台自动暂停
    DisposableEffect(lifecycleOwner, player) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE) {
                player?.pause()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // 250ms 刷新播放进度与缓冲比例 + 每 5 秒定时落盘
    LaunchedEffect(player, currentFile?.fid) {
        val p = player ?: return@LaunchedEffect
        val file = currentFile ?: return@LaunchedEffect
        var lastSavedAt = System.currentTimeMillis()
        while (true) {
            val pos = p.currentPosition.coerceAtLeast(0L)
            val dur = p.duration.takeIf { it > 0L } ?: 0L
            val buf = p.bufferedPosition.coerceAtLeast(0L)
            if (!sliderDragging) positionMs = pos
            if (dur > 0L) {
                durationMs = dur
                bufferedFraction = (buf.toFloat() / dur.toFloat()).coerceIn(0f, 1f)
            }
            val now = System.currentTimeMillis()
            if (pos > 0L && now - lastSavedAt >= 5_000L) {
                lastSavedAt = now
                history.saveProgress(request.shareId, file.fid, pos, dur)
                historyVersion++
            }
            delay(250L)
        }
    }

    // 返回键逐级回退：先关选集/面板 → 退出全屏 → 关闭播放器
    BackHandler {
        when {
            showEpisodePanel -> showEpisodePanel = false
            activeStrip != AndroidPlayerStrip.NONE -> activeStrip = AndroidPlayerStrip.NONE
            fullscreen -> fullscreen = false
            else -> onDismiss()
        }
    }

    fun togglePlayPause() {
        val p = player ?: return
        if (ended) {
            switchToEpisode(currentIndex, startFromZero = true)
            return
        }
        if (p.isPlaying) {
            p.pause()
            showToast("已暂停")
        } else {
            p.play()
            showToast("继续播放")
        }
        if (fullscreen) wakeHud()
    }

    fun seekRelative(deltaMs: Long) {
        val p = player ?: return
        val dur = p.duration.takeIf { it > 0L } ?: durationMs
        val target = if (dur > 0L) {
            (p.currentPosition + deltaMs).coerceIn(0L, dur)
        } else {
            (p.currentPosition + deltaMs).coerceAtLeast(0L)
        }
        p.seekTo(target)
        positionMs = target
        ended = false
    }

    // ---- 可复用组件槽位 ----
    val topBarContent: @Composable (Boolean) -> Unit = { overlayMode ->
        MinimalAndroidTopBar(
            title = currentFile?.let { NetdiskVideoCatalog.displayTitle(it.fname) } ?: request.folderTitle,
            episodeIndex = currentIndex,
            episodeCount = playlist.size,
            overlayMode = overlayMode,
            onDownloadCurrent = if (onDownloadFile != null) {
                {
                    currentFile?.let {
                        onDownloadFile(it)
                        showToast("已加入后台下载：${it.fname}")
                    }
                }
            } else {
                null
            },
            onBack = { if (fullscreen) fullscreen = false else onDismiss() },
            onClose = onDismiss
        )
    }

    val smartStripContent: @Composable (Boolean) -> Unit = { overlayMode ->
        AndroidSmartStripArea(
            overlayMode = overlayMode,
            autoNextTarget = autoNextTargetIndex?.let { playlist.getOrNull(it) },
            autoNextSeconds = autoNextSeconds,
            onPlayAutoNextNow = {
                autoNextTargetIndex?.let { idx ->
                    autoNextTargetIndex = null
                    switchToEpisode(idx)
                }
            },
            onCancelAutoNext = { autoNextTargetIndex = null },
            resumeBannerMs = resumeBannerMs,
            onRestartFromZero = {
                resumeBannerMs = null
                currentFile?.let { history.clearRecord(request.shareId, it.fid) }
                player?.seekTo(0L)
                positionMs = 0L
                showToast("已从头开始播放")
            },
            onDismissResume = { resumeBannerMs = null },
            feedbackToast = feedbackToast,
            activeStrip = activeStrip,
            rate = rate,
            playMode = playMode,
            aspectMode = aspectMode,
            onPickRate = { r ->
                rate = r
                history.preferredRate = r
                activeStrip = AndroidPlayerStrip.NONE
                showToast("已切换 ${NetdiskVideoPlaybackDefaults.formatRate(r)}x 倍速")
            },
            onPickPlayMode = { m ->
                playMode = m
                history.preferredPlayMode = m
                activeStrip = AndroidPlayerStrip.NONE
                showToast("播放模式：${m.label}")
            },
            onPickAspectMode = { a ->
                aspectMode = a
                history.preferredAspectMode = a
                showToast("画面比例：${a.label}")
            },
            onCloseStrip = { activeStrip = AndroidPlayerStrip.NONE }
        )
    }

    val bottomDockContent: @Composable (Boolean) -> Unit = { overlayMode ->
        MinimalAndroidBottomDock(
            overlayMode = overlayMode,
            playing = playing,
            positionMs = positionMs,
            durationMs = durationMs,
            bufferedFraction = bufferedFraction,
            rate = rate,
            playMode = playMode,
            episodeIndex = currentIndex,
            episodeCount = playlist.size,
            drawerOpen = showEpisodePanel,
            fullscreen = fullscreen,
            activeStrip = activeStrip,
            onTogglePlay = { togglePlayPause() },
            onSeekTo = { targetMs ->
                player?.seekTo(targetMs)
                positionMs = targetMs
                ended = false
            },
            onDraggingChange = {
                sliderDragging = it
                if (fullscreen) wakeHud()
            },
            onPrevEpisode = { goPrevEpisode() },
            onNextEpisode = { goNextEpisode() },
            onToggleStrip = { strip ->
                activeStrip = if (activeStrip == strip) AndroidPlayerStrip.NONE else strip
                if (fullscreen) wakeHud()
            },
            onToggleDrawer = {
                showEpisodePanel = !showEpisodePanel
                if (fullscreen) wakeHud()
            },
            onToggleFullscreen = { fullscreen = !fullscreen }
        )
    }

    val videoCanvasContent: @Composable (Modifier) -> Unit = { canvasModifier ->
        AndroidVideoCanvas(
            modifier = canvasModifier,
            resolving = resolving,
            resolveError = resolveError,
            playerError = playerError,
            buffering = buffering,
            ended = ended,
            currentFile = currentFile,
            player = player,
            aspectMode = aspectMode,
            durationMs = durationMs,
            positionMs = positionMs,
            fullscreen = fullscreen,
            gestureOverlay = gestureOverlay,
            hasNextEpisode = NetdiskVideoPlaybackDefaults.computeNextIndex(
                currentIndex,
                playlist.size,
                VideoPlayMode.AUTO_NEXT
            ) != null,
            onSingleTap = {
                if (fullscreen) {
                    if (hudVisible) {
                        hudVisible = false
                        activeStrip = AndroidPlayerStrip.NONE
                    } else {
                        wakeHud()
                    }
                } else if (activeStrip != AndroidPlayerStrip.NONE) {
                    activeStrip = AndroidPlayerStrip.NONE
                } else {
                    togglePlayPause()
                }
            },
            onDoubleTapCenter = { togglePlayPause() },
            onDoubleTapSeek = { forward ->
                val delta = if (forward) 10_000L else -10_000L
                seekRelative(delta)
                gestureOverlay = GestureOverlay.DoubleTapSeek(forward)
            },
            onLongPressBoostChange = { boosting ->
                longPressBoosting = boosting
                gestureOverlay = if (boosting) GestureOverlay.Boost2x else null
            },
            onGestureOverlayChange = { gestureOverlay = it },
            onCommitSeek = { targetMs ->
                player?.seekTo(targetMs)
                positionMs = targetMs
                ended = false
            },
            onRetry = { reloadNonce++ },
            onReplay = { switchToEpisode(currentIndex, startFromZero = true) },
            onPlayNext = { goNextEpisode() }
        )
    }

    // 双击快进/快退反馈自动消失
    LaunchedEffect(gestureOverlay) {
        if (gestureOverlay is GestureOverlay.DoubleTapSeek) {
            delay(700L)
            if (gestureOverlay is GestureOverlay.DoubleTapSeek) gestureOverlay = null
        }
    }

    val episodeSnapshot = remember(historyVersion, request.shareId) { history.snapshot() }

    // ---- 主布局：竖屏极简三段式 / 横屏全屏 100% 铺满 + 悬浮主题 HUD ----
    Surface(
        color = if (fullscreen) Color.Black else MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
        modifier = modifier.fillMaxSize()
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (!fullscreen) {
                Column(modifier = Modifier.fillMaxSize()) {
                    topBarContent(false)
                    videoCanvasContent(
                        Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    )
                    smartStripContent(false)
                    bottomDockContent(false)
                }
            } else {
                // 全屏态：视频画面占满 100% 屏幕，悬浮控制栏自动显隐
                videoCanvasContent(Modifier.fillMaxSize())

                val hasStripBanner = autoNextTargetIndex != null || resumeBannerMs != null ||
                    feedbackToast != null || activeStrip != AndroidPlayerStrip.NONE

                AnimatedVisibility(
                    visible = hudVisible && !showEpisodePanel,
                    enter = fadeIn(tween(180)),
                    exit = fadeOut(tween(150)),
                    modifier = Modifier.align(Alignment.TopCenter)
                ) {
                    topBarContent(true)
                }

                AnimatedVisibility(
                    visible = (hudVisible || hasStripBanner) && !showEpisodePanel,
                    enter = fadeIn(tween(180)),
                    exit = fadeOut(tween(150)),
                    modifier = Modifier.align(Alignment.BottomCenter)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        smartStripContent(true)
                        bottomDockContent(true)
                    }
                }

                // 全屏右侧滑出选集抽屉
                AnimatedVisibility(
                    visible = showEpisodePanel && playlist.size > 1,
                    enter = slideInHorizontally(tween(200)) { it } + fadeIn(tween(180)),
                    exit = slideOutHorizontally(tween(160)) { it } + fadeOut(tween(140)),
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .fillMaxHeight()
                        .width(304.dp)
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.95f),
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        EpisodeListBody(
                            folderTitle = request.folderTitle,
                            shareId = request.shareId,
                            playlist = playlist,
                            currentIndex = currentIndex,
                            gridMode = drawerGridMode,
                            reversed = drawerReversed,
                            query = drawerQuery,
                            historySnapshot = episodeSnapshot,
                            onToggleGridMode = { drawerGridMode = !drawerGridMode },
                            onToggleReversed = { drawerReversed = !drawerReversed },
                            onQueryChange = { drawerQuery = it },
                            onSelectEpisode = { idx ->
                                switchToEpisode(idx)
                                showEpisodePanel = false
                            },
                            onClose = { showEpisodePanel = false },
                            modifier = Modifier.fillMaxSize().displayCutoutPadding().padding(12.dp)
                        )
                    }
                }
            }

            // 竖屏选集底部弹窗（Material 3 ModalBottomSheet）
            if (!fullscreen && showEpisodePanel && playlist.size > 1) {
                val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
                ModalBottomSheet(
                    onDismissRequest = { showEpisodePanel = false },
                    sheetState = sheetState,
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    contentColor = MaterialTheme.colorScheme.onSurface
                ) {
                    EpisodeListBody(
                        folderTitle = request.folderTitle,
                        shareId = request.shareId,
                        playlist = playlist,
                        currentIndex = currentIndex,
                        gridMode = drawerGridMode,
                        reversed = drawerReversed,
                        query = drawerQuery,
                        historySnapshot = episodeSnapshot,
                        onToggleGridMode = { drawerGridMode = !drawerGridMode },
                        onToggleReversed = { drawerReversed = !drawerReversed },
                        onQueryChange = { drawerQuery = it },
                        onSelectEpisode = { idx ->
                            switchToEpisode(idx)
                            showEpisodePanel = false
                        },
                        onClose = { showEpisodePanel = false },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(420.dp)
                            .padding(horizontal = 16.dp)
                            .padding(bottom = 16.dp)
                    )
                }
            }

            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 72.dp)
            )
        }
    }
}

// =========================================================================
// 极简顶栏（跟随软件 Material 3 主题）
// =========================================================================

@Composable
private fun MinimalAndroidTopBar(
    title: String,
    episodeIndex: Int,
    episodeCount: Int,
    overlayMode: Boolean,
    onDownloadCurrent: (() -> Unit)?,
    onBack: () -> Unit,
    onClose: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val bgColor = if (overlayMode) cs.surface.copy(alpha = 0.88f) else cs.surface
    Surface(
        color = bgColor,
        contentColor = cs.onSurface,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = if (overlayMode) Modifier.displayCutoutPadding() else Modifier.statusBarsPadding()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.size(40.dp)) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "返回",
                        tint = cs.onSurface,
                        modifier = Modifier.size(21.dp)
                    )
                }
                Spacer(Modifier.width(2.dp))
                Text(
                    text = title,
                    color = cs.onSurface,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    modifier = Modifier
                        .weight(1f)
                        .basicMarquee(iterations = Int.MAX_VALUE)
                )
                if (episodeCount > 1) {
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "${episodeIndex + 1}/$episodeCount",
                        color = cs.onSurfaceVariant,
                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = FontFamily.Monospace)
                    )
                }
                if (onDownloadCurrent != null) {
                    IconButton(onClick = onDownloadCurrent, modifier = Modifier.size(38.dp)) {
                        Icon(
                            Icons.Outlined.Download,
                            contentDescription = "后台下载当前视频",
                            tint = cs.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                IconButton(onClick = onClose, modifier = Modifier.size(38.dp)) {
                    Icon(
                        Icons.Rounded.Close,
                        contentDescription = "关闭播放器",
                        tint = cs.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            if (!overlayMode) {
                HorizontalDivider(thickness = 1.dp, color = cs.outlineVariant.copy(alpha = 0.45f))
            }
        }
    }
}

// =========================================================================
// 视频画面画布 + 移动端手势层 + 状态卡片
// =========================================================================

@androidx.annotation.OptIn(UnstableApi::class)
@Composable
private fun AndroidVideoCanvas(
    modifier: Modifier,
    resolving: Boolean,
    resolveError: String?,
    playerError: String?,
    buffering: Boolean,
    ended: Boolean,
    currentFile: ShareFile?,
    player: ExoPlayer?,
    aspectMode: VideoAspectMode,
    durationMs: Long,
    positionMs: Long,
    fullscreen: Boolean,
    gestureOverlay: GestureOverlay?,
    hasNextEpisode: Boolean,
    onSingleTap: () -> Unit,
    onDoubleTapCenter: () -> Unit,
    onDoubleTapSeek: (forward: Boolean) -> Unit,
    onLongPressBoostChange: (Boolean) -> Unit,
    onGestureOverlayChange: (GestureOverlay?) -> Unit,
    onCommitSeek: (Long) -> Unit,
    onRetry: () -> Unit,
    onReplay: () -> Unit,
    onPlayNext: () -> Unit
) {
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val audioManager = remember(context) {
        context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    }

    var viewportSize by remember { mutableStateOf(IntSize.Zero) }
    val currentPosState = rememberUpdatedState(positionMs)
    val currentDurState = rememberUpdatedState(durationMs)
    val currentPlayerReady = rememberUpdatedState(player != null && !resolving && resolveError == null && playerError == null)
    val onSingleTapState = rememberUpdatedState(onSingleTap)
    val onDoubleTapCenterState = rememberUpdatedState(onDoubleTapCenter)
    val onDoubleTapSeekState = rememberUpdatedState(onDoubleTapSeek)
    val onLongPressBoostState = rememberUpdatedState(onLongPressBoostChange)
    val onGestureOverlayState = rememberUpdatedState(onGestureOverlayChange)
    val onCommitSeekState = rememberUpdatedState(onCommitSeek)

    val resizeMode = when (aspectMode) {
        VideoAspectMode.FIT -> AspectRatioFrameLayout.RESIZE_MODE_FIT
        VideoAspectMode.ZOOM -> AspectRatioFrameLayout.RESIZE_MODE_ZOOM
        VideoAspectMode.FILL -> AspectRatioFrameLayout.RESIZE_MODE_FILL
    }

    Box(
        modifier = modifier
            .background(Color.Black)
            .onSizeChanged { viewportSize = it }
            .pointerInput(Unit) {
                detectTapGestures(
                    onTap = { onSingleTapState.value() },
                    onDoubleTap = { offset ->
                        if (!currentPlayerReady.value) return@detectTapGestures
                        val w = viewportSize.width.coerceAtLeast(1)
                        when {
                            offset.x < w * 0.30f -> onDoubleTapSeekState.value(false)
                            offset.x > w * 0.70f -> onDoubleTapSeekState.value(true)
                            else -> onDoubleTapCenterState.value()
                        }
                    },
                    onLongPress = {
                        if (currentPlayerReady.value) onLongPressBoostState.value(true)
                    },
                    onPress = {
                        tryAwaitRelease()
                        onLongPressBoostState.value(false)
                    }
                )
            }
            .pointerInput(activity, audioManager) {
                var dragMode = 0 // 0=未确定, 1=进度, 2=亮度, 3=音量
                var startX = 0f
                var totalDx = 0f
                var totalDy = 0f
                var startPosMs = 0L
                var seekTargetMs = 0L
                var startBrightness = 0.5f
                var startVolume = 0
                var maxVolume = 15

                detectDragGestures(
                    onDragStart = { offset ->
                        dragMode = 0
                        startX = offset.x
                        totalDx = 0f
                        totalDy = 0f
                        startPosMs = currentPosState.value
                        seekTargetMs = startPosMs
                        val act = activity
                        if (act != null) {
                            val b = act.window.attributes.screenBrightness
                            startBrightness = if (b in 0f..1f) b else 0.5f
                        }
                        if (audioManager != null) {
                            maxVolume = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
                            startVolume = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
                        }
                    },
                    onDragCancel = {
                        dragMode = 0
                        onGestureOverlayState.value(null)
                    },
                    onDragEnd = {
                        if (dragMode == 1 && currentDurState.value > 0L) {
                            onCommitSeekState.value(seekTargetMs)
                        }
                        dragMode = 0
                        onGestureOverlayState.value(null)
                    }
                ) { change, dragAmount ->
                    if (!currentPlayerReady.value) return@detectDragGestures
                    totalDx += dragAmount.x
                    totalDy += dragAmount.y
                    val w = viewportSize.width.coerceAtLeast(1)
                    val h = viewportSize.height.coerceAtLeast(1)

                    if (dragMode == 0 && (abs(totalDx) > 20f || abs(totalDy) > 20f)) {
                        dragMode = when {
                            abs(totalDx) >= abs(totalDy) -> 1
                            startX < w / 2f -> 2
                            else -> 3
                        }
                    }

                    when (dragMode) {
                        1 -> {
                            val dur = currentDurState.value
                            if (dur > 0L) {
                                change.consume()
                                // 横划全屏宽度对应 90 秒或总时长（取较小值）
                                val spanMs = minOf(dur, 90_000L).coerceAtLeast(15_000L)
                                val deltaMs = ((totalDx / w.toFloat()) * spanMs).toLong()
                                seekTargetMs = (startPosMs + deltaMs).coerceIn(0L, dur)
                                onGestureOverlayState.value(GestureOverlay.Seek(seekTargetMs, dur, seekTargetMs - startPosMs))
                            }
                        }
                        2 -> {
                            val act = activity
                            if (act != null) {
                                change.consume()
                                val delta = -totalDy / (h * 0.7f)
                                val next = (startBrightness + delta).coerceIn(0.05f, 1f)
                                val lp = act.window.attributes
                                lp.screenBrightness = next
                                act.window.attributes = lp
                                onGestureOverlayState.value(GestureOverlay.Brightness((next * 100f).roundToInt()))
                            }
                        }
                        3 -> {
                            val am = audioManager
                            if (am != null) {
                                change.consume()
                                val delta = -totalDy / (h * 0.7f)
                                val targetVol = (startVolume + delta * maxVolume).roundToInt().coerceIn(0, maxVolume)
                                am.setStreamVolume(AudioManager.STREAM_MUSIC, targetVol, 0)
                                val pct = ((targetVol.toFloat() / maxVolume.toFloat()) * 100f).roundToInt()
                                onGestureOverlayState.value(GestureOverlay.Volume(pct))
                            }
                        }
                    }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        if (player != null && resolveError == null && playerError == null) {
            AndroidView(
                factory = { ctx ->
                    PlayerView(ctx).apply {
                        useController = false
                        keepScreenOn = true
                        setShutterBackgroundColor(android.graphics.Color.BLACK)
                        this.resizeMode = resizeMode
                        this.player = player
                    }
                },
                update = { pv ->
                    if (pv.player !== player) pv.player = player
                    if (pv.resizeMode != resizeMode) pv.resizeMode = resizeMode
                },
                modifier = Modifier.fillMaxSize()
            )
        }

        when {
            resolving -> PlayerStatusCard(
                title = "正在加载视频…",
                subtitle = currentFile?.fname.orEmpty()
            )

            resolveError != null -> PlayerErrorCard(
                message = resolveError,
                hasNextEpisode = hasNextEpisode,
                onRetry = onRetry,
                onPlayNext = onPlayNext
            )

            playerError != null -> PlayerErrorCard(
                message = playerError,
                hasNextEpisode = hasNextEpisode,
                onRetry = onRetry,
                onPlayNext = onPlayNext
            )

            ended -> PlaybackEndedCard(
                title = currentFile?.let { NetdiskVideoCatalog.displayTitle(it.fname) }.orEmpty(),
                hasNextEpisode = hasNextEpisode,
                onReplay = onReplay,
                onPlayNext = onPlayNext
            )

            buffering -> PlayerStatusCard(
                title = "正在缓冲…",
                subtitle = ""
            )
        }

        // 手势实时指示胶囊（进度 / 亮度 / 音量 / 2x 长按倍速 / 双击快进退）
        gestureOverlay?.let { overlay ->
            GestureHudPill(
                overlay = overlay,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = if (fullscreen) 64.dp else 20.dp)
            )
        }
    }
}

@Composable
private fun GestureHudPill(
    overlay: GestureOverlay,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = cs.surfaceContainer.copy(alpha = 0.92f),
        border = BorderStroke(1.dp, cs.outlineVariant.copy(alpha = 0.45f)),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            when (overlay) {
                is GestureOverlay.Seek -> {
                    val sign = if (overlay.deltaMs >= 0L) "+" else "-"
                    val deltaSec = abs(overlay.deltaMs) / 1000L
                    Text(
                        text = "${NetdiskVideoPlaybackDefaults.formatDuration(overlay.targetMs)} / ${NetdiskVideoPlaybackDefaults.formatDuration(overlay.durationMs)}  (${sign}${deltaSec}s)",
                        color = cs.onSurface,
                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = FontFamily.Monospace),
                        fontWeight = FontWeight.Medium
                    )
                }
                is GestureOverlay.Brightness -> {
                    Icon(Icons.Rounded.Brightness6, contentDescription = null, tint = cs.primary, modifier = Modifier.size(16.dp))
                    Text("亮度 ${overlay.percent}%", color = cs.onSurface, style = MaterialTheme.typography.labelMedium)
                }
                is GestureOverlay.Volume -> {
                    Icon(Icons.Rounded.VolumeUp, contentDescription = null, tint = cs.primary, modifier = Modifier.size(16.dp))
                    Text("音量 ${overlay.percent}%", color = cs.onSurface, style = MaterialTheme.typography.labelMedium)
                }
                is GestureOverlay.DoubleTapSeek -> {
                    Icon(
                        imageVector = if (overlay.forward) Icons.Rounded.FastForward else Icons.Rounded.FastRewind,
                        contentDescription = null,
                        tint = cs.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (overlay.forward) "快进 10 秒" else "快退 10 秒",
                        color = cs.onSurface,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
                GestureOverlay.Boost2x -> {
                    Icon(Icons.Rounded.FastForward, contentDescription = null, tint = cs.primary, modifier = Modifier.size(16.dp))
                    Text("2.0x 倍速播放中", color = cs.onSurface, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}

@Composable
private fun PlayerStatusCard(title: String, subtitle: String) {
    val cs = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = cs.surfaceContainer.copy(alpha = 0.94f),
        border = BorderStroke(1.dp, cs.outlineVariant.copy(alpha = 0.45f)),
        modifier = Modifier.padding(24.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 18.dp)
        ) {
            CircularProgressIndicator(
                color = cs.primary,
                strokeWidth = 2.5.dp,
                modifier = Modifier.size(28.dp)
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = title,
                color = cs.onSurface,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium
            )
            if (subtitle.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = subtitle,
                    color = cs.onSurfaceVariant,
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun PlaybackEndedCard(
    title: String,
    hasNextEpisode: Boolean,
    onReplay: () -> Unit,
    onPlayNext: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = cs.surfaceContainer.copy(alpha = 0.96f),
        border = BorderStroke(1.dp, cs.outlineVariant.copy(alpha = 0.5f)),
        modifier = Modifier.padding(24.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 20.dp)
        ) {
            Text("播放完成", color = cs.onSurface, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            if (title.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(title, color = cs.onSurfaceVariant, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = onReplay) {
                    Icon(Icons.Outlined.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("重播")
                }
                if (hasNextEpisode) {
                    Button(onClick = onPlayNext) {
                        Icon(Icons.Rounded.SkipNext, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("下一集")
                    }
                }
            }
        }
    }
}

@Composable
private fun PlayerErrorCard(
    message: String,
    hasNextEpisode: Boolean,
    onRetry: () -> Unit,
    onPlayNext: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = cs.surfaceContainer.copy(alpha = 0.96f),
        border = BorderStroke(1.dp, cs.outlineVariant.copy(alpha = 0.5f)),
        modifier = Modifier.padding(24.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(20.dp)
        ) {
            Text("视频加载遇到问题", color = cs.onSurface, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            Text(message, color = cs.onSurfaceVariant, style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onRetry) { Text("重试") }
                if (hasNextEpisode) {
                    TextButton(onClick = onPlayNext) { Text("下一集") }
                }
            }
        }
    }
}

// =========================================================================
// 选集内容（竖屏 ModalBottomSheet 与横屏右侧抽屉共用）
// =========================================================================

@Composable
private fun EpisodeListBody(
    folderTitle: String,
    shareId: String,
    playlist: List<ShareFile>,
    currentIndex: Int,
    gridMode: Boolean,
    reversed: Boolean,
    query: String,
    historySnapshot: Map<String, VideoPlaybackHistory.Record>,
    onToggleGridMode: () -> Unit,
    onToggleReversed: () -> Unit,
    onQueryChange: (String) -> Unit,
    onSelectEpisode: (Int) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    val indexedItems = remember(playlist, reversed, query) {
        val base = playlist.mapIndexed { idx, file -> idx to file }
        val ordered = if (reversed) base.reversed() else base
        val q = query.trim()
        if (q.isEmpty()) ordered
        else ordered.filter { (idx, f) ->
            f.fname.contains(q, ignoreCase = true) || "${idx + 1}".contains(q)
        }
    }

    val listState = rememberLazyListState()
    LaunchedEffect(currentIndex, gridMode, reversed) {
        if (!gridMode) {
            val pos = indexedItems.indexOfFirst { it.first == currentIndex }
            if (pos >= 0) runCatching { listState.animateScrollToItem(pos) }
        }
    }

    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("选集", color = cs.onSurface, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(
                    text = "$folderTitle · 共 ${playlist.size} 集",
                    color = cs.onSurfaceVariant,
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(onClick = onToggleReversed, modifier = Modifier.size(34.dp)) {
                Icon(
                    Icons.Outlined.SwapVert,
                    contentDescription = if (reversed) "切换正序" else "切换倒序",
                    tint = if (reversed) cs.primary else cs.onSurfaceVariant,
                    modifier = Modifier.size(19.dp)
                )
            }
            IconButton(onClick = onToggleGridMode, modifier = Modifier.size(34.dp)) {
                Icon(
                    if (gridMode) Icons.AutoMirrored.Outlined.ViewList else Icons.Outlined.GridView,
                    contentDescription = if (gridMode) "切换列表视图" else "切换方格视图",
                    tint = cs.onSurfaceVariant,
                    modifier = Modifier.size(19.dp)
                )
            }
            IconButton(onClick = onClose, modifier = Modifier.size(34.dp)) {
                Icon(Icons.Rounded.Close, contentDescription = "收起选集", tint = cs.onSurfaceVariant, modifier = Modifier.size(18.dp))
            }
        }

        if (playlist.size > 6) {
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(cs.surfaceContainerHigh)
                    .padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Outlined.Search, contentDescription = null, tint = cs.onSurfaceVariant, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                    if (query.isEmpty()) {
                        Text("搜索剧集…", color = cs.onSurfaceVariant.copy(alpha = 0.7f), style = MaterialTheme.typography.labelMedium)
                    }
                    BasicTextField(
                        value = query,
                        onValueChange = onQueryChange,
                        singleLine = true,
                        textStyle = TextStyle(color = cs.onSurface, fontSize = 13.sp),
                        cursorBrush = SolidColor(cs.primary),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (query.isNotEmpty()) {
                    Icon(
                        Icons.Rounded.Close,
                        contentDescription = "清空搜索",
                        tint = cs.onSurfaceVariant,
                        modifier = Modifier.size(16.dp).clickable { onQueryChange("") }
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        if (indexedItems.isEmpty()) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text("未匹配到相关剧集", color = cs.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
            }
        } else if (gridMode) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                modifier = Modifier.weight(1f).fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(indexedItems, key = { it.second.fid }) { (idx, file) ->
                    val active = idx == currentIndex
                    val rec = historySnapshot[VideoPlaybackHistory.get(LocalContext.current).keyOf(shareId, file.fid)]
                    val label = NetdiskVideoCatalog.shortEpisodeLabel(file.fname, idx)
                    Box(
                        modifier = Modifier
                            .height(44.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (active) cs.primaryContainer else cs.surfaceContainerHigh)
                            .border(
                                width = if (active) 1.dp else 0.dp,
                                color = if (active) cs.primary else Color.Transparent,
                                shape = RoundedCornerShape(10.dp)
                            )
                            .clickable { onSelectEpisode(idx) }
                    ) {
                        Row(
                            modifier = Modifier.align(Alignment.Center),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (active) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = cs.onPrimaryContainer, modifier = Modifier.size(14.dp))
                            }
                            Text(
                                text = label,
                                color = if (active) cs.onPrimaryContainer else cs.onSurface,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal
                            )
                        }
                        if (rec != null && (rec.completed || rec.progressFraction > 0.02f)) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .fillMaxWidth(if (rec.completed) 1f else rec.progressFraction)
                                    .height(2.dp)
                                    .background(if (active) cs.primary else cs.primary.copy(alpha = 0.55f))
                            )
                        }
                    }
                }
            }
            playlist.getOrNull(currentIndex)?.let { activeFile ->
                Spacer(Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = cs.surfaceContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text("正在播放 · 第 ${currentIndex + 1} 集", color = cs.primary, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Medium)
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = NetdiskVideoCatalog.displayTitle(activeFile.fname),
                            color = cs.onSurface,
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        } else {
            val ctx = LocalContext.current
            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(indexedItems, key = { it.second.fid }) { (idx, file) ->
                    val active = idx == currentIndex
                    val rec = historySnapshot[VideoPlaybackHistory.get(ctx).keyOf(shareId, file.fid)]
                    Surface(
                        onClick = { onSelectEpisode(idx) },
                        shape = RoundedCornerShape(10.dp),
                        color = if (active) cs.primaryContainer else cs.surfaceContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(if (active) cs.primary else cs.surfaceContainerHighest),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (active) {
                                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = cs.onPrimary, modifier = Modifier.size(14.dp))
                                    } else {
                                        Text("${idx + 1}", color = cs.onSurfaceVariant, style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                                Spacer(Modifier.width(9.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = NetdiskVideoCatalog.displayTitle(file.fname),
                                        color = if (active) cs.onPrimaryContainer else cs.onSurface,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    val meta = buildString {
                                        if (file.fsize > 0L) append(formatSize(file.fsize))
                                        when {
                                            active -> {
                                                if (isNotEmpty()) append(" · ")
                                                append("正在播放")
                                            }
                                            rec?.completed == true -> {
                                                if (isNotEmpty()) append(" · ")
                                                append("已看完")
                                            }
                                            rec != null && rec.progressFraction > 0.02f -> {
                                                if (isNotEmpty()) append(" · ")
                                                append("看到 ${(rec.progressFraction * 100).roundToInt()}%")
                                            }
                                        }
                                    }
                                    if (meta.isNotBlank()) {
                                        Spacer(Modifier.height(2.dp))
                                        Text(meta, color = if (active) cs.primary else cs.onSurfaceVariant, style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                            if (rec != null && (rec.completed || rec.progressFraction > 0.02f)) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(if (rec.completed) 1f else rec.progressFraction)
                                        .height(2.dp)
                                        .background(if (active) cs.primary else cs.primary.copy(alpha = 0.5f))
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// =========================================================================
// 智能提示条 + 功能展开条（跟随主题色）
// =========================================================================

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AndroidSmartStripArea(
    overlayMode: Boolean,
    autoNextTarget: ShareFile?,
    autoNextSeconds: Int,
    onPlayAutoNextNow: () -> Unit,
    onCancelAutoNext: () -> Unit,
    resumeBannerMs: Long?,
    onRestartFromZero: () -> Unit,
    onDismissResume: () -> Unit,
    feedbackToast: String?,
    activeStrip: AndroidPlayerStrip,
    rate: Float,
    playMode: VideoPlayMode,
    aspectMode: VideoAspectMode,
    onPickRate: (Float) -> Unit,
    onPickPlayMode: (VideoPlayMode) -> Unit,
    onPickAspectMode: (VideoAspectMode) -> Unit,
    onCloseStrip: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val hasBanner = autoNextTarget != null || resumeBannerMs != null ||
        feedbackToast != null || activeStrip != AndroidPlayerStrip.NONE
    val bg = if (overlayMode) cs.surfaceContainerLow.copy(alpha = 0.90f) else cs.surfaceContainerLow

    AnimatedVisibility(
        visible = hasBanner,
        enter = expandVertically(tween(150)) + fadeIn(tween(140)),
        exit = shrinkVertically(tween(120)) + fadeOut(tween(100))
    ) {
        Column(modifier = Modifier.fillMaxWidth().background(bg)) {
            if (!overlayMode) {
                HorizontalDivider(thickness = 1.dp, color = cs.outlineVariant.copy(alpha = 0.45f))
            }
            when {
                autoNextTarget != null -> {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(Modifier.size(7.dp).clip(CircleShape).background(cs.primary))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "${autoNextSeconds} 秒后自动连播：${NetdiskVideoCatalog.displayTitle(autoNextTarget.fname)}",
                            color = cs.onSurface,
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(8.dp))
                        Button(
                            onClick = onPlayAutoNextNow,
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                            modifier = Modifier.height(28.dp)
                        ) { Text("立即播放", style = MaterialTheme.typography.labelSmall) }
                        TextButton(
                            onClick = onCancelAutoNext,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                            modifier = Modifier.height(28.dp)
                        ) { Text("取消", style = MaterialTheme.typography.labelSmall) }
                    }
                }

                activeStrip != AndroidPlayerStrip.NONE -> {
                    when (activeStrip) {
                        AndroidPlayerStrip.SPEED -> AndroidStripRow("倍速", onCloseStrip) {
                            NetdiskVideoPlaybackDefaults.SUPPORTED_RATES.forEach { r ->
                                AndroidOptionChip(
                                    label = "${NetdiskVideoPlaybackDefaults.formatRate(r)}x",
                                    selected = abs(rate - r) < 0.01f,
                                    onClick = { onPickRate(r) }
                                )
                            }
                        }

                        AndroidPlayerStrip.PLAY_MODE -> AndroidStripRow("连播", onCloseStrip) {
                            VideoPlayMode.entries.forEach { m ->
                                AndroidOptionChip(
                                    label = m.label,
                                    selected = playMode == m,
                                    onClick = { onPickPlayMode(m) }
                                )
                            }
                        }

                        AndroidPlayerStrip.MORE -> Column(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("画面", color = cs.onSurfaceVariant, style = MaterialTheme.typography.labelMedium)
                                Spacer(Modifier.width(10.dp))
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    VideoAspectMode.entries.forEach { a ->
                                        AndroidOptionChip(
                                            label = a.label,
                                            selected = aspectMode == a,
                                            onClick = { onPickAspectMode(a) }
                                        )
                                    }
                                }
                                IconButton(onClick = onCloseStrip, modifier = Modifier.size(28.dp)) {
                                    Icon(Icons.Rounded.Close, contentDescription = "收起", tint = cs.onSurfaceVariant, modifier = Modifier.size(16.dp))
                                }
                            }
                            Text(
                                text = "手势：左右双击快退/快进10s · 双击中间暂停 · 长按2x倍速 · 横滑进度 · 左滑亮度 · 右滑音量",
                                color = cs.onSurfaceVariant,
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        AndroidPlayerStrip.NONE -> Unit
                    }
                }

                resumeBannerMs != null -> {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "已从 ${NetdiskVideoPlaybackDefaults.formatDuration(resumeBannerMs)} 继续播放",
                            color = cs.onSurface,
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(
                            onClick = onRestartFromZero,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                            modifier = Modifier.height(28.dp)
                        ) { Text("从头播放", style = MaterialTheme.typography.labelMedium) }
                        IconButton(onClick = onDismissResume, modifier = Modifier.size(26.dp)) {
                            Icon(Icons.Rounded.Close, contentDescription = "关闭", tint = cs.onSurfaceVariant, modifier = Modifier.size(15.dp))
                        }
                    }
                }

                feedbackToast != null -> {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(Modifier.size(6.dp).clip(CircleShape).background(cs.primary))
                        Spacer(Modifier.width(8.dp))
                        Text(feedbackToast, color = cs.onSurface, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AndroidStripRow(
    label: String,
    onClose: () -> Unit,
    content: @Composable () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = cs.onSurfaceVariant, style = MaterialTheme.typography.labelMedium)
        Spacer(Modifier.width(10.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.weight(1f)
        ) {
            content()
        }
        IconButton(onClick = onClose, modifier = Modifier.size(28.dp)) {
            Icon(Icons.Rounded.Close, contentDescription = "收起", tint = cs.onSurfaceVariant, modifier = Modifier.size(16.dp))
        }
    }
}

@Composable
private fun AndroidOptionChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = if (selected) cs.primary else cs.surfaceContainerHigh
    ) {
        Text(
            text = label,
            color = if (selected) cs.onPrimary else cs.onSurface,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal,
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp)
        )
    }
}

// =========================================================================
// 极简底部控制条（遵循软件主题色，克制留白）
// =========================================================================

@Composable
private fun MinimalAndroidBottomDock(
    overlayMode: Boolean,
    playing: Boolean,
    positionMs: Long,
    durationMs: Long,
    bufferedFraction: Float,
    rate: Float,
    playMode: VideoPlayMode,
    episodeIndex: Int,
    episodeCount: Int,
    drawerOpen: Boolean,
    fullscreen: Boolean,
    activeStrip: AndroidPlayerStrip,
    onTogglePlay: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onDraggingChange: (Boolean) -> Unit,
    onPrevEpisode: () -> Unit,
    onNextEpisode: () -> Unit,
    onToggleStrip: (AndroidPlayerStrip) -> Unit,
    onToggleDrawer: () -> Unit,
    onToggleFullscreen: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    var dragging by remember { mutableStateOf(false) }
    var dragFraction by remember { mutableFloatStateOf(0f) }

    val seekable = durationMs > 0L
    val displayPosMs = if (dragging && seekable) (dragFraction * durationMs).toLong() else positionMs
    val progress = if (seekable) (displayPosMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f) else 0f
    val bgColor = if (overlayMode) cs.surface.copy(alpha = 0.88f) else cs.surface

    Surface(
        color = bgColor,
        contentColor = cs.onSurface,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = if (overlayMode) {
                Modifier.fillMaxWidth().displayCutoutPadding()
            } else {
                Modifier.fillMaxWidth().navigationBarsPadding()
            }
        ) {
            if (!overlayMode) {
                HorizontalDivider(thickness = 1.dp, color = cs.outlineVariant.copy(alpha = 0.45f))
            }

            // 进度条行：时间放滑块两端（移动播放器标准布局，为下方控制行腾出充足宽度，保证窄屏与大字体也能完整显示全屏键）
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp, end = 12.dp, top = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = NetdiskVideoPlaybackDefaults.formatDuration(displayPosMs),
                    color = if (dragging) cs.primary else cs.onSurfaceVariant,
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                    fontWeight = if (dragging) FontWeight.SemiBold else FontWeight.Normal,
                    maxLines = 1,
                    softWrap = false
                )
                Spacer(Modifier.width(8.dp))
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    if (bufferedFraction > 0.01f) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp)
                                .height(3.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(cs.surfaceContainerHighest)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(bufferedFraction.coerceIn(0f, 1f))
                                    .fillMaxHeight()
                                    .background(cs.primary.copy(alpha = 0.35f))
                            )
                        }
                    }
                    Slider(
                        value = progress,
                        onValueChange = {
                            if (!dragging) onDraggingChange(true)
                            dragging = true
                            dragFraction = it
                        },
                        onValueChangeFinished = {
                            if (seekable) onSeekTo((dragFraction * durationMs).toLong())
                            dragging = false
                            onDraggingChange(false)
                        },
                        enabled = seekable,
                        colors = SliderDefaults.colors(
                            thumbColor = cs.primary,
                            activeTrackColor = cs.primary,
                            inactiveTrackColor = cs.surfaceContainerHighest,
                            disabledThumbColor = cs.outline.copy(alpha = 0.5f),
                            disabledActiveTrackColor = cs.outline.copy(alpha = 0.4f),
                            disabledInactiveTrackColor = cs.surfaceContainerHigh
                        ),
                        modifier = Modifier.fillMaxWidth().height(26.dp)
                    )
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (seekable) NetdiskVideoPlaybackDefaults.formatDuration(durationMs) else "--:--",
                    color = cs.onSurfaceVariant,
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                    maxLines = 1,
                    softWrap = false
                )
            }

            // 控制按钮行：左侧固定播放控制，右侧固定全屏按钮（永不被挤出屏幕），中间功能键自动留白/兜底横向滚动
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (episodeCount > 1) {
                    AndroidDockIconButton(
                        icon = Icons.Rounded.SkipPrevious,
                        description = "上一集",
                        enabled = episodeIndex > 0 || playMode == VideoPlayMode.REPEAT_ALL,
                        onClick = onPrevEpisode
                    )
                }

                FilledTonalIconButton(
                    onClick = onTogglePlay,
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = cs.primaryContainer,
                        contentColor = cs.onPrimaryContainer
                    ),
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = if (playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = if (playing) "暂停" else "播放",
                        modifier = Modifier.size(21.dp)
                    )
                }

                if (episodeCount > 1) {
                    AndroidDockIconButton(
                        icon = Icons.Rounded.SkipNext,
                        description = "下一集",
                        enabled = episodeIndex + 1 < episodeCount || playMode == VideoPlayMode.REPEAT_ALL,
                        onClick = onNextEpisode
                    )
                }

                Spacer(Modifier.width(4.dp))

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(2.dp, Alignment.End),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AndroidDockFlatButton(
                        text = if (abs(rate - 1.0f) < 0.01f) "倍速" else "${NetdiskVideoPlaybackDefaults.formatRate(rate)}x",
                        active = activeStrip == AndroidPlayerStrip.SPEED || abs(rate - 1.0f) >= 0.01f,
                        onClick = { onToggleStrip(AndroidPlayerStrip.SPEED) }
                    )

                    AndroidDockFlatButton(
                        text = playMode.shortLabel,
                        active = activeStrip == AndroidPlayerStrip.PLAY_MODE || playMode != VideoPlayMode.STOP_AFTER_ONE,
                        onClick = { onToggleStrip(AndroidPlayerStrip.PLAY_MODE) }
                    )

                    if (episodeCount > 1) {
                        AndroidDockFlatButton(
                            text = "选集",
                            active = drawerOpen,
                            onClick = onToggleDrawer
                        )
                    }

                    AndroidDockIconButton(
                        icon = Icons.Outlined.MoreVert,
                        description = "更多设置",
                        enabled = true,
                        active = activeStrip == AndroidPlayerStrip.MORE,
                        onClick = { onToggleStrip(AndroidPlayerStrip.MORE) }
                    )
                }

                // 全屏 / 退出全屏按钮：钉死在最右侧，绝不被挤出屏幕
                IconButton(
                    onClick = onToggleFullscreen,
                    modifier = Modifier.size(38.dp)
                ) {
                    Icon(
                        imageVector = if (fullscreen) Icons.Rounded.FullscreenExit else Icons.Rounded.Fullscreen,
                        contentDescription = if (fullscreen) "退出全屏" else "全屏",
                        tint = cs.onSurface,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun AndroidDockIconButton(
    icon: ImageVector,
    description: String,
    enabled: Boolean,
    active: Boolean = false,
    onClick: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    IconButton(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.size(34.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = description,
            tint = when {
                !enabled -> cs.outline.copy(alpha = 0.45f)
                active -> cs.primary
                else -> cs.onSurfaceVariant
            },
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun AndroidDockFlatButton(
    text: String,
    active: Boolean,
    onClick: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(8.dp),
        color = if (active) cs.primaryContainer else Color.Transparent
    ) {
        Text(
            text = text,
            color = if (active) cs.onPrimaryContainer else cs.onSurfaceVariant,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (active) FontWeight.Medium else FontWeight.Normal,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
        )
    }
}

// ---- 工具方法 ----

@androidx.annotation.OptIn(UnstableApi::class)
internal fun buildHttpDataSourceFactory(headers: Map<String, String>): DefaultHttpDataSource.Factory {
    var userAgent: String? = null
    val requestProperties = LinkedHashMap<String, String>()
    headers.forEach { (name, value) ->
        if (name.equals("User-Agent", ignoreCase = true)) {
            userAgent = value
        } else if (value.isNotBlank()) {
            requestProperties[name] = value
        }
    }
    return DefaultHttpDataSource.Factory()
        .setAllowCrossProtocolRedirects(true)
        .setDefaultRequestProperties(requestProperties)
        .setUserAgent(userAgent?.takeIf { it.isNotBlank() } ?: VideoHttp.UA_CHROME)
}

@androidx.annotation.OptIn(UnstableApi::class)
internal fun buildFastStartLoadControl(): DefaultLoadControl =
    DefaultLoadControl.Builder()
        .setBufferDurationsMs(
            /* minBufferMs = */ 15_000,
            /* maxBufferMs = */ 50_000,
            /* bufferForPlaybackMs = */ 1_200,
            /* bufferForPlaybackAfterRebufferMs = */ 3_000
        )
        .setPrioritizeTimeOverSizeThresholds(true)
        .build()

internal tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
