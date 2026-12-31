/*
 * YunX (云析) - A network drive share-link parser and high-speed downloader for Android.
 * Copyright (C) 2026 CYQawa
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.yunx.app.data.preview

import com.yunx.app.data.network.model.ShareFile

/** 连播模式 */
enum class VideoPlayMode(val label: String, val shortLabel: String) {
    AUTO_NEXT("自动连播", "连播"),
    REPEAT_ONE("单集循环", "单循"),
    REPEAT_ALL("列表循环", "循播"),
    STOP_AFTER_ONE("播完暂停", "停播");

    companion object {
        fun fromName(raw: String?): VideoPlayMode =
            entries.firstOrNull { it.name == raw } ?: AUTO_NEXT
    }
}

/** 画面填充比例模式（对应 Media3 `AspectRatioFrameLayout` 缩放模式） */
enum class VideoAspectMode(val label: String) {
    FIT("适应"),
    ZOOM("裁剪铺满"),
    FILL("拉伸铺满");

    companion object {
        fun fromName(raw: String?): VideoAspectMode =
            entries.firstOrNull { it.name == raw } ?: FIT
    }
}

/** 播放器通用档位与剧集切集计算 */
object NetdiskVideoPlaybackDefaults {

    val SUPPORTED_RATES: List<Float> = listOf(0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 2.0f, 3.0f)

    fun computeNextIndex(from: Int, size: Int, mode: VideoPlayMode): Int? {
        if (size <= 0 || from !in 0 until size) return null
        return when (mode) {
            VideoPlayMode.AUTO_NEXT -> if (from + 1 < size) from + 1 else null
            VideoPlayMode.REPEAT_ALL -> (from + 1) % size
            VideoPlayMode.REPEAT_ONE -> from
            VideoPlayMode.STOP_AFTER_ONE -> null
        }
    }

    fun computeManualNextIndex(from: Int, size: Int, mode: VideoPlayMode): Int? {
        if (size <= 1 || from !in 0 until size) return null
        return when {
            from + 1 < size -> from + 1
            mode == VideoPlayMode.REPEAT_ALL -> 0
            else -> null
        }
    }

    fun computeManualPrevIndex(from: Int, size: Int, mode: VideoPlayMode): Int? {
        if (size <= 1 || from !in 0 until size) return null
        return when {
            from > 0 -> from - 1
            mode == VideoPlayMode.REPEAT_ALL -> size - 1
            else -> null
        }
    }

    fun formatDuration(ms: Long): String {
        val totalSec = (ms / 1000L).coerceAtLeast(0L)
        val hours = totalSec / 3600L
        val mins = (totalSec % 3600L) / 60L
        val secs = totalSec % 60L
        return if (hours > 0L) {
            String.format("%d:%02d:%02d", hours, mins, secs)
        } else {
            String.format("%02d:%02d", mins, secs)
        }
    }

    fun formatRate(rate: Float): String =
        if (rate == rate.toInt().toFloat()) "${rate.toInt()}.0" else rate.toString()
}

/**
 * 网盘单集已解析的可播视频流。
 *
 * [cleanupAction] 用于夸克 / 115 / 光鸭等需要云端临时转存才能取直链的平台，
 * 切集或关闭播放器时统一回调清理，避免云端残留临时目录。
 */
data class NetdiskResolvedVideoStream(
    val file: ShareFile,
    val url: String,
    val headers: Map<String, String> = emptyMap(),
    val isHls: Boolean = false,
    val cleanupAction: (suspend () -> Unit)? = null
)

/**
 * 启动网盘在线视频播放器的会话请求。
 *
 * - 支持携带整个同目录排序后的视频列表 [playlist]，实现连播与选集；
 * - 从下载弹窗进入时可附带 [preResolvedFid] + [preResolvedStream]，直接复用已取直链免二次取链。
 */
data class NetdiskVideoPreviewRequest(
    val shareId: String,
    val folderTitle: String,
    val platformName: String,
    val playlist: List<ShareFile>,
    val initialIndex: Int,
    val preResolvedFid: String? = null,
    val preResolvedStream: NetdiskResolvedVideoStream? = null
)
