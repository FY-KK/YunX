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

/**
 * 网盘分享目录视频识别与自然剧集排序工具。
 *
 * 覆盖常见容器与流媒体格式，并支持按自然数字与中文集数（如「第一集」「第12话」「E03」「01」）排序，
 * 避免字典序把 `10` 排在 `2` 前面。
 */
object NetdiskVideoCatalog {

    private val VIDEO_EXTENSIONS: Set<String> = setOf(
        "mp4", "m4v", "mkv", "mov", "avi", "webm", "flv", "f4v",
        "ts", "m2ts", "mts", "m3u8", "wmv", "asf", "rm", "rmvb",
        "3gp", "3g2", "mpg", "mpeg", "vob", "ogv"
    )

    fun extensionOf(fileName: String): String =
        fileName.substringAfterLast('.', "").trim().lowercase()
            .takeIf { it.isNotEmpty() && it.length <= 8 && fileName.contains('.') }.orEmpty()

    fun isVideoFileName(fileName: String): Boolean = extensionOf(fileName) in VIDEO_EXTENSIONS

    fun isVideoFile(file: ShareFile): Boolean = !file.isdir && isVideoFileName(file.fname)

    /** 去掉末尾视频扩展名，得到更适合播放器顶栏与选集列表展示的干净标题 */
    fun displayTitle(fileName: String): String {
        val ext = extensionOf(fileName)
        if (ext.isEmpty()) return fileName.trim()
        return fileName.dropLast(ext.length + 1).trim().ifBlank { fileName.trim() }
    }

    /** 将目录中全部视频文件提取并按自然剧集顺序排序 */
    fun buildPlaylist(files: List<ShareFile>): List<ShareFile> =
        files.filter(::isVideoFile).sortedWith(EPISODE_COMPARATOR)

    /** 提取简短集数标签（如 `01`、`E03`、`第12集`），供方格选集面板显示 */
    fun shortEpisodeLabel(fileName: String, fallbackIndex: Int): String {
        val title = displayTitle(fileName)
        EP_EXPLICIT_REGEX.find(title)?.let { m ->
            val num = m.groupValues[1].toIntOrNull()
            if (num != null) return formatTwoDigits(num)
        }
        CN_EPISODE_REGEX.find(title)?.let { m ->
            val num = parseChineseNumber(m.groupValues[1])
            if (num != null && num > 0) return formatTwoDigits(num)
        }
        LEADING_NUM_REGEX.find(title)?.let { m ->
            val num = m.groupValues[1].toIntOrNull()
            if (num != null && num in 0..9999) return formatTwoDigits(num)
        }
        return formatTwoDigits(fallbackIndex + 1)
    }

    private fun formatTwoDigits(n: Int): String = if (n in 0..9) "0$n" else n.toString()

    // ---- 自然剧集排序 ----

    private val EP_EXPLICIT_REGEX = Regex(
        """(?i)(?:^|[\s._\-\[\](【（])(?:ep?|第)\s*0*(\d{1,4})(?:\s*[集话話期回部]|$|[\s._\-\[\])】）])"""
    )
    private val CN_EPISODE_REGEX = Regex("""第([零〇一二两三四五六七八九十百千]{1,6})[集话話期回部]""")
    private val LEADING_NUM_REGEX = Regex("""^\s*0*(\d{1,4})(?:[\s._\-]|$)""")
    private val TOKEN_REGEX = Regex("""\d+|[^\d]+""")

    private val EPISODE_COMPARATOR = Comparator<ShareFile> { a, b ->
        compareEpisodeNames(a.fname, b.fname)
    }

    /** 比较两个视频文件名：自动展开中文集数并按自然数字分段比较 */
    fun compareEpisodeNames(nameA: String, nameB: String): Int {
        val normA = normalizeChineseEpisodes(nameA.lowercase())
        val normB = normalizeChineseEpisodes(nameB.lowercase())
        val tokensA = TOKEN_REGEX.findAll(normA).map { it.value }.toList()
        val tokensB = TOKEN_REGEX.findAll(normB).map { it.value }.toList()
        val minSize = minOf(tokensA.size, tokensB.size)
        for (i in 0 until minSize) {
            val ta = tokensA[i]
            val tb = tokensB[i]
            if (ta == tb) continue
            val isNumA = ta[0].isDigit()
            val isNumB = tb[0].isDigit()
            if (isNumA && isNumB) {
                val na = ta.trimStart('0').ifEmpty { "0" }
                val nb = tb.trimStart('0').ifEmpty { "0" }
                if (na.length != nb.length) return na.length.compareTo(nb.length)
                val cmp = na.compareTo(nb)
                if (cmp != 0) return cmp
                // 数值相等时位数短者在前（如 "1" vs "01"）
                if (ta.length != tb.length) return ta.length.compareTo(tb.length)
            } else {
                val cmp = ta.compareTo(tb)
                if (cmp != 0) return cmp
            }
        }
        return tokensA.size.compareTo(tokensB.size)
    }

    private fun normalizeChineseEpisodes(input: String): String =
        CN_EPISODE_REGEX.replace(input) { match ->
            val value = parseChineseNumber(match.groupValues[1])
            if (value != null && value > 0) "第${value}集" else match.value
        }

    internal fun parseChineseNumber(text: String): Int? {
        if (text.isBlank()) return null
        val digitMap = mapOf(
            '零' to 0, '〇' to 0, '一' to 1, '二' to 2, '两' to 2,
            '三' to 3, '四' to 4, '五' to 5, '六' to 6, '七' to 7,
            '八' to 8, '九' to 9
        )
        val unitMap = mapOf('十' to 10, '百' to 100, '千' to 1000)
        var total = 0
        var current = 0
        var hasAny = false
        for (ch in text) {
            val d = digitMap[ch]
            if (d != null) {
                current = d
                hasAny = true
            } else {
                val u = unitMap[ch] ?: return null
                total += (if (current == 0 && !hasAny && u == 10) 1 else current) * u
                current = 0
                hasAny = true
            }
        }
        total += current
        return if (hasAny) total else null
    }
}
