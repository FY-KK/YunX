package com.yunx.app.data.preview

import com.yunx.app.data.network.model.ShareFile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NetdiskVideoCatalogTest {

    @Test
    fun recognizesCommonVideoExtensionsAndExcludesFolders() {
        assertTrue(NetdiskVideoCatalog.isVideoFileName("01_教学.mp4"))
        assertTrue(NetdiskVideoCatalog.isVideoFileName("Movie.4K.MKV"))
        assertTrue(NetdiskVideoCatalog.isVideoFileName("stream.m3u8"))
        assertTrue(NetdiskVideoCatalog.isVideoFileName("clip.webm"))
        assertFalse(NetdiskVideoCatalog.isVideoFileName("readme.txt"))
        assertFalse(NetdiskVideoCatalog.isVideoFileName("archive.zip"))
        assertFalse(NetdiskVideoCatalog.isVideoFileName("no_extension"))

        val folderNamedMp4 = ShareFile(fid = "1", fname = "season.mp4", fsize = 0L, isdir = true, pdirFid = "", fidToken = "")
        assertFalse(NetdiskVideoCatalog.isVideoFile(folderNamedMp4))
    }

    @Test
    fun sortsEpisodesNaturallyIncludingChineseNumerals() {
        val files = listOf(
            ShareFile("10", "第10集 大结局.mp4", 100L, false, "", ""),
            ShareFile("2", "第二集 相遇.mp4", 100L, false, "", ""),
            ShareFile("12", "第十二集 番外.mp4", 100L, false, "", ""),
            ShareFile("1", "第一集 启程.mp4", 100L, false, "", ""),
            ShareFile("3", "第3集 冒险.mp4", 100L, false, "", ""),
            ShareFile("99", "说明.txt", 10L, false, "", "")
        )
        val sorted = NetdiskVideoCatalog.buildPlaylist(files)
        assertEquals(listOf("1", "2", "3", "10", "12"), sorted.map { it.fid })
    }

    @Test
    fun extractsShortEpisodeLabelsAndCleanTitles() {
        assertEquals("03", NetdiskVideoCatalog.shortEpisodeLabel("剧名.E03.1080P.mkv", 0))
        assertEquals("12", NetdiskVideoCatalog.shortEpisodeLabel("第十二集 标题.mp4", 0))
        assertEquals("08", NetdiskVideoCatalog.shortEpisodeLabel("08_Pycharm的基础设置.mp4", 0))
        assertEquals("05", NetdiskVideoCatalog.shortEpisodeLabel("花絮片段.mp4", 4))
        assertEquals("08_Pycharm的基础设置", NetdiskVideoCatalog.displayTitle("08_Pycharm的基础设置.mp4"))
    }
}
