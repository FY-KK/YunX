package com.yunx.app.data.preview

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class VideoPlaybackHistoryTest {

    @Test
    fun savesAndResumesMidVideoProgress() {
        var now = 1_000L
        val history = VideoPlaybackHistory(InMemoryPlaybackHistoryStore()) { now }

        // 刚开头 <10s 不续播
        history.saveProgress("share1", "f1", 5_000L, 600_000L)
        assertEquals(0L, history.resumePositionMs("share1", "f1"))

        // 中途观看自动续播
        now = 2_000L
        history.saveProgress("share1", "f1", 125_000L, 600_000L)
        assertEquals(125_000L, history.resumePositionMs("share1", "f1"))
        val rec = history.recordFor("share1", "f1")!!
        assertFalse(rec.completed)
        assertEquals(125_000L, rec.positionMs)

        // 看完（>=95%）不再续播并标记已完成
        now = 3_000L
        history.saveProgress("share1", "f1", 580_000L, 600_000L)
        assertTrue(history.recordFor("share1", "f1")!!.completed)
        assertEquals(0L, history.resumePositionMs("share1", "f1"))

        // 清除单集进度
        history.clearRecord("share1", "f1")
        assertNull(history.recordFor("share1", "f1"))
    }

    @Test
    fun persistsPlayerPreferencesWithClamping() {
        val history = VideoPlaybackHistory(InMemoryPlaybackHistoryStore())
        assertEquals(VideoPlayMode.AUTO_NEXT, history.preferredPlayMode)
        assertEquals(1.0f, history.preferredRate, 0.001f)
        assertEquals(VideoAspectMode.FIT, history.preferredAspectMode)

        history.preferredPlayMode = VideoPlayMode.REPEAT_ONE
        history.preferredRate = 2.0f
        history.preferredAspectMode = VideoAspectMode.ZOOM

        assertEquals(VideoPlayMode.REPEAT_ONE, history.preferredPlayMode)
        assertEquals(2.0f, history.preferredRate, 0.001f)
        assertEquals(VideoAspectMode.ZOOM, history.preferredAspectMode)

        history.preferredRate = 9.0f
        assertEquals(3.0f, history.preferredRate, 0.001f)
    }
}
