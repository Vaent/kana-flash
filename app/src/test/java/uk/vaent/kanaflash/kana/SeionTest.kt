package uk.vaent.kanaflash.kana

import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.Parameterized
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@RunWith(Parameterized::class)
class SeionTest(private val instance: Seion) {
    companion object {
        @JvmStatic
        @Parameterized.Parameters(name = "{0}")
        fun data() = listOf(Hiragana, Katakana)
    }

    @Test
    fun `getAllKana includes obsolete kana`() {
        val allKana = instance.getAllKana()
        assertTrue { allKana.contains(instance.waGyo.iDan) }
        assertTrue { allKana.contains(instance.waGyo.eDan) }
    }

    @Test
    fun `getAllKana excludes obsolete kana`() {
        val allKana = instance.getAllKana(includeObsolete = false)
        assertFalse { allKana.contains(instance.waGyo.iDan) }
        assertFalse { allKana.contains(instance.waGyo.eDan) }
    }
}

@RunWith(Parameterized::class)
class DakuonTest(private val seion: Seion, private val expectedDakuon: List<Kana>) {
    companion object {
        @JvmStatic
        @Parameterized.Parameters(name = "{0}")
        fun seion() = listOf(
            arrayOf(Hiragana, "がぎぐげござじずぜぞだぢづでどばびぶべぼ".map { KanaImpl(it) }),
            arrayOf(Katakana, "ガギグゲゴザジズゼゾダヂヅデドバビブベボ".map { KanaImpl(it) })
        )
    }

    @Test
    fun `getDakuon supplies exactly the expected dakuon`() {
        val outputDakuon = seion.getDakuon()
        assertEquals(expectedDakuon, outputDakuon)
    }
}

@RunWith(Parameterized::class)
class HandakuonTest(private val seion: Seion, private val expectedHandakuon: List<Kana>) {
    companion object {
        @JvmStatic
        @Parameterized.Parameters(name = "{0}")
        fun seion() = listOf(
            arrayOf(Hiragana, "ぱぴぷぺぽ".map { KanaImpl(it) }),
            arrayOf(Katakana, "パピプペポ".map { KanaImpl(it) })
        )
    }

    @Test
    fun `getDakuon supplies exactly the expected handakuon`() {
        val outputHandakuon = seion.getHandakuon()
        assertEquals(expectedHandakuon, outputHandakuon)
    }
}
