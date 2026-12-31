package com.yunx.app.data.preview

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class NetdiskVideoSessionTest {

    @Test
    fun computesEpisodeTransitionsAcrossPlayModes() {
        assertEquals(1, NetdiskVideoPlaybackDefaults.computeNextIndex(0, 3, VideoPlayMode.AUTO_NEXT))
        assertNull(NetdiskVideoPlaybackDefaults.computeNextIndex(2, 3, VideoPlayMode.AUTO_NEXT))

        assertEquals(0, NetdiskVideoPlaybackDefaults.computeNextIndex(2, 3, VideoPlayMode.REPEAT_ALL))
        assertEquals(1, NetdiskVideoPlaybackDefaults.computeNextIndex(1, 3, VideoPlayMode.REPEAT_ONE))
        assertNull(NetdiskVideoPlaybackDefaults.computeNextIndex(0, 3, VideoPlayMode.STOP_AFTER_ONE))

        assertNull(NetdiskVideoPlaybackDefaults.computeManualPrevIndex(0, 3, VideoPlayMode.AUTO_NEXT))
        assertEquals(2, NetdiskVideoPlaybackDefaults.computeManualPrevIndex(0, 3, VideoPlayMode.REPEAT_ALL))
        assertEquals(0, NetdiskVideoPlaybackDefaults.computeManualNextIndex(2, 3, VideoPlayMode.REPEAT_ALL))
    }

    @Test
    fun formatsDurationsAndPlaybackRatesCleanly() {
        assertEquals("00:41", NetdiskVideoPlaybackDefaults.formatDuration(41_000L))
        assertEquals("1:05:09", NetdiskVideoPlaybackDefaults.formatDuration(3_909_000L))
        assertEquals("1.0", NetdiskVideoPlaybackDefaults.formatRate(1.0f))
        assertEquals("1.25", NetdiskVideoPlaybackDefaults.formatRate(1.25f))
        assertEquals("2.0", NetdiskVideoPlaybackDefaults.formatRate(2.0f))
    }
}
