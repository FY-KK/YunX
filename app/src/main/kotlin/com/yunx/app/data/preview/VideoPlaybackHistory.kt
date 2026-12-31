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

import android.content.Context
import android.content.SharedPreferences

/** 轻量化键值存储抽象（便于 JVM 单元测试脱离 Android SharedPreferences 运行） */
interface PlaybackHistoryStore {
    fun getString(key: String, default: String): String
    fun putString(key: String, value: String)
    fun getFloat(key: String, default: Float): Float
    fun putFloat(key: String, value: Float)
    fun allEntries(): Map<String, String>
    fun remove(key: String)
}

/** 内存存储实现（单元测试用） */
class InMemoryPlaybackHistoryStore : PlaybackHistoryStore {
    private val strings = LinkedHashMap<String, String>()
    private val floats = LinkedHashMap<String, Float>()
    override fun getString(key: String, default: String): String = strings[key] ?: default
    override fun putString(key: String, value: String) { strings[key] = value }
    override fun getFloat(key: String, default: Float): Float = floats[key] ?: default
    override fun putFloat(key: String, value: Float) { floats[key] = value }
    override fun allEntries(): Map<String, String> = strings.toMap()
    override fun remove(key: String) { strings.remove(key); floats.remove(key) }
}

/** Android SharedPreferences 存储实现 */
private class SharedPrefsPlaybackHistoryStore(private val prefs: SharedPreferences) : PlaybackHistoryStore {
    override fun getString(key: String, default: String): String = prefs.getString(key, default) ?: default
    override fun putString(key: String, value: String) { prefs.edit().putString(key, value).apply() }
    override fun getFloat(key: String, default: Float): Float = prefs.getFloat(key, default)
    override fun putFloat(key: String, value: Float) { prefs.edit().putFloat(key, value).apply() }
    override fun allEntries(): Map<String, String> =
        prefs.all.mapNotNull { (k, v) -> (v as? String)?.let { k to it } }.toMap()
    override fun remove(key: String) { prefs.edit().remove(key).apply() }
}

/**
 * 网盘视频断点续播记忆与播放器偏好持久化。
 *
 * - 按 `(shareId, fid)` 记录每集观看位置、总时长与是否看完；
 * - 超过 95% 或剩余不足 5 秒视为已看完，下次打开自动从头播放；
 * - 同步持久化用户偏好的倍速、连播模式与画面比例。
 */
class VideoPlaybackHistory(
    private val store: PlaybackHistoryStore,
    private val clock: () -> Long = { System.currentTimeMillis() }
) {
    data class Record(
        val positionMs: Long,
        val durationMs: Long,
        val completed: Boolean,
        val updatedAt: Long
    ) {
        val progressFraction: Float
            get() = if (durationMs <= 0L) 0f else (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
    }

    var preferredPlayMode: VideoPlayMode
        get() = VideoPlayMode.fromName(store.getString(KEY_PLAY_MODE, VideoPlayMode.AUTO_NEXT.name))
        set(value) { store.putString(KEY_PLAY_MODE, value.name) }

    var preferredRate: Float
        get() = store.getFloat(KEY_RATE, 1.0f).coerceIn(0.5f, 3.0f)
        set(value) { store.putFloat(KEY_RATE, value.coerceIn(0.5f, 3.0f)) }

    var preferredAspectMode: VideoAspectMode
        get() = VideoAspectMode.fromName(store.getString(KEY_ASPECT_MODE, VideoAspectMode.FIT.name))
        set(value) { store.putString(KEY_ASPECT_MODE, value.name) }

    fun keyOf(shareId: String, fid: String): String =
        "$RECORD_PREFIX${shareId.ifBlank { "default" }}::$fid"

    fun recordFor(shareId: String, fid: String): Record? =
        decodeRecord(store.getString(keyOf(shareId, fid), ""))

    fun snapshot(): Map<String, Record> {
        val out = LinkedHashMap<String, Record>()
        for ((k, v) in store.allEntries()) {
            if (!k.startsWith(RECORD_PREFIX)) continue
            decodeRecord(v)?.let { out[k] = it }
        }
        return out
    }

    /** 返回应续播的起点毫秒；刚开头（<10s）或已看完返回 0 */
    fun resumePositionMs(shareId: String, fid: String): Long {
        val rec = recordFor(shareId, fid) ?: return 0L
        if (rec.completed || rec.positionMs < MIN_RESUME_MS) return 0L
        return rec.positionMs
    }

    fun saveProgress(shareId: String, fid: String, positionMs: Long, durationMs: Long) {
        if (positionMs <= 0L && durationMs <= 0L) return
        val completed = durationMs > 0L && (
            positionMs >= (durationMs * COMPLETE_RATIO).toLong() ||
                (durationMs - positionMs) <= COMPLETE_TAIL_MS
            )
        val record = Record(
            positionMs = if (completed && durationMs > 0L) durationMs else positionMs.coerceAtLeast(0L),
            durationMs = durationMs.coerceAtLeast(0L),
            completed = completed,
            updatedAt = clock()
        )
        store.putString(keyOf(shareId, fid), encodeRecord(record))
        trimOldRecordsIfNeeded()
    }

    fun markCompleted(shareId: String, fid: String, durationMs: Long) {
        val safeDur = durationMs.coerceAtLeast(0L)
        val record = Record(
            positionMs = safeDur,
            durationMs = safeDur,
            completed = true,
            updatedAt = clock()
        )
        store.putString(keyOf(shareId, fid), encodeRecord(record))
    }

    fun clearRecord(shareId: String, fid: String) {
        store.remove(keyOf(shareId, fid))
    }

    private fun trimOldRecordsIfNeeded() {
        val records = snapshot()
        if (records.size <= MAX_RECORDS) return
        val overflow = records.size - MAX_RECORDS
        records.entries
            .sortedBy { it.value.updatedAt }
            .take(overflow)
            .forEach { store.remove(it.key) }
    }

    private fun encodeRecord(r: Record): String =
        "${r.positionMs}|${r.durationMs}|${if (r.completed) 1 else 0}|${r.updatedAt}"

    private fun decodeRecord(raw: String): Record? {
        if (raw.isBlank()) return null
        val parts = raw.split('|')
        if (parts.size < 4) return null
        val pos = parts[0].toLongOrNull() ?: return null
        val dur = parts[1].toLongOrNull() ?: return null
        val done = parts[2] == "1"
        val ts = parts[3].toLongOrNull() ?: 0L
        return Record(pos, dur, done, ts)
    }

    companion object {
        private const val PREFS_NAME = "yunx_video_history"
        private const val KEY_PLAY_MODE = "pref_play_mode"
        private const val KEY_RATE = "pref_rate"
        private const val KEY_ASPECT_MODE = "pref_aspect_mode"
        private const val RECORD_PREFIX = "rec::"
        private const val MIN_RESUME_MS = 10_000L
        private const val COMPLETE_RATIO = 0.95
        private const val COMPLETE_TAIL_MS = 5_000L
        private const val MAX_RECORDS = 240

        @Volatile
        private var instance: VideoPlaybackHistory? = null

        fun get(context: Context): VideoPlaybackHistory =
            instance ?: synchronized(this) {
                instance ?: VideoPlaybackHistory(
                    SharedPrefsPlaybackHistoryStore(
                        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                    )
                ).also { instance = it }
            }
    }
}
