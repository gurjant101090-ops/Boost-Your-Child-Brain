package com.example

import com.example.audio.BubbleSoundPlayer
import com.example.audio.BubbleVoicePlayer
import com.example.audio.GameAnnouncement
import com.example.audio.VoiceCandidate
import com.example.model.AppLanguage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Locale

class BubbleSoundPlayerTest {

    @Test
    fun correctPopBassBoomAndHarpChimeProducesBalancedNonClippingPcm() {
        val pcm = BubbleSoundPlayer.buildCorrectPopPcm(streak = 1)
        assertTrue("Correct pop buffer should cover pop + bass boom + harp chime + reverb", pcm.size > 9000)

        val peak = BubbleSoundPlayer.peakAmplitude(pcm)
        assertTrue("Correct pop peak should be clearly audible ($peak)", peak in 3000..28000)
    }

    @Test
    fun startWinFireworksAndFailSoundsProduceBalancedNonClippingPcm() {
        val startPcm = BubbleSoundPlayer.buildStartFanfarePcm()
        assertTrue(startPcm.size > 7000)
        assertTrue(BubbleSoundPlayer.peakAmplitude(startPcm) in 3000..28000)

        val winPcm = BubbleSoundPlayer.buildRoundWinFireworksPcm()
        assertTrue("Win fireworks buffer should span ~1.15s", winPcm.size > 20000)
        assertTrue(BubbleSoundPlayer.peakAmplitude(winPcm) in 3000..29000)

        val failPcm = BubbleSoundPlayer.buildRoundFailPcm()
        assertTrue(failPcm.size > 7000)
        assertTrue(BubbleSoundPlayer.peakAmplitude(failPcm) in 2000..26000)
    }

    @Test
    fun wrongJellyBoingProducesGentleNonClippingPcm() {
        val pcm = BubbleSoundPlayer.buildWrongTonePcm()
        assertTrue("Wrong jelly-boing buffer should cover ~225ms", pcm.size > 4000)

        val peak = BubbleSoundPlayer.peakAmplitude(pcm)
        assertTrue("Wrong jelly-boing peak should be gentle and balanced ($peak)", peak in 2000..22000)
    }

    @Test
    fun muteToggleUpdatesSoundEnabledStateCleanly() {
        val player = BubbleSoundPlayer()
        assertTrue(player.isSoundEnabled())

        player.setSoundEnabled(false)
        assertFalse(player.isSoundEnabled())

        player.setSoundEnabled(true)
        assertTrue(player.isSoundEnabled())

        player.release()
    }

    @Test
    fun deepAnnouncerStreakPhrasesPitchRateAndEchoMatchRequirements() {
        val en1 = BubbleVoicePlayer.voiceSpecFor(isCorrect = true, language = AppLanguage.ENGLISH, streak = 1)
        val en2 = BubbleVoicePlayer.voiceSpecFor(isCorrect = true, language = AppLanguage.ENGLISH, streak = 2)
        val en3 = BubbleVoicePlayer.voiceSpecFor(isCorrect = true, language = AppLanguage.ENGLISH, streak = 3)
        val en4 = BubbleVoicePlayer.voiceSpecFor(isCorrect = true, language = AppLanguage.ENGLISH, streak = 4)
        val en5 = BubbleVoicePlayer.voiceSpecFor(isCorrect = true, language = AppLanguage.ENGLISH, streak = 5)
        val en6 = BubbleVoicePlayer.voiceSpecFor(isCorrect = true, language = AppLanguage.ENGLISH, streak = 6)
        val en7 = BubbleVoicePlayer.voiceSpecFor(isCorrect = true, language = AppLanguage.ENGLISH, streak = 7)

        assertEquals("Sweeeet!", en1.phrase)
        assertEquals("Sweeeet!", en2.phrase)
        assertEquals("Teeeesty!", en3.phrase)
        assertEquals("Teeeesty!", en4.phrase)
        assertEquals("Deeeeelicious!", en5.phrase)
        assertEquals("Deeeeelicious!", en6.phrase)
        assertEquals("Diiiiivine!", en7.phrase)

        for (spec in listOf(en1, en3, en5, en7)) {
            assertEquals(Locale.UK, spec.locale)
            assertEquals(0.65f, spec.pitch)
            assertEquals(0.78f, spec.speechRate)
            assertTrue(spec.enableStadiumEcho)
            assertEquals(90L, spec.echoDelayMs)
            assertEquals(0.30f, spec.echoVolume)
        }

        val hi1 = BubbleVoicePlayer.voiceSpecFor(isCorrect = true, language = AppLanguage.HINDI, streak = 2)
        val hi3 = BubbleVoicePlayer.voiceSpecFor(isCorrect = true, language = AppLanguage.HINDI, streak = 4)
        val hi5 = BubbleVoicePlayer.voiceSpecFor(isCorrect = true, language = AppLanguage.HINDI, streak = 6)
        val hi7 = BubbleVoicePlayer.voiceSpecFor(isCorrect = true, language = AppLanguage.HINDI, streak = 8)

        assertEquals("वाह, बहुत बढ़िया!", hi1.phrase)
        assertEquals("शानदार!", hi3.phrase)
        assertEquals("कमाल कर दिया!", hi5.phrase)
        assertEquals("अद्भुत, लाजवाब!", hi7.phrase)
        assertEquals("hi", hi1.locale.language)
        assertEquals("IN", hi1.locale.country)
        assertEquals(0.65f, hi1.pitch)
        assertEquals(0.78f, hi1.speechRate)
        assertTrue(hi1.enableStadiumEcho)
    }

    @Test
    fun startWinFailAndWrongAnnouncementsMatchEnglishAndHindiCopy() {
        val startEn = BubbleVoicePlayer.announcementSpecFor(GameAnnouncement.START, AppLanguage.ENGLISH)
        val startHi = BubbleVoicePlayer.announcementSpecFor(GameAnnouncement.START, AppLanguage.HINDI)
        assertEquals("Let's Go!", startEn.phrase)
        assertEquals("चलो शुरू करें!", startHi.phrase)
        assertEquals(0.65f, startEn.pitch)
        assertEquals(0.78f, startEn.speechRate)

        val winEn = BubbleVoicePlayer.announcementSpecFor(GameAnnouncement.WIN, AppLanguage.ENGLISH)
        val winHi = BubbleVoicePlayer.announcementSpecFor(GameAnnouncement.WIN, AppLanguage.HINDI)
        assertEquals("Level Complete!", winEn.phrase)
        assertEquals("लेवल पूरा हुआ!", winHi.phrase)
        assertTrue(winEn.enableStadiumEcho)

        val failEn = BubbleVoicePlayer.announcementSpecFor(GameAnnouncement.FAIL, AppLanguage.ENGLISH)
        val failHi = BubbleVoicePlayer.announcementSpecFor(GameAnnouncement.FAIL, AppLanguage.HINDI)
        assertEquals("Level Failed!", failEn.phrase)
        assertEquals("समय समाप्त, फिर खेलें!", failHi.phrase)

        val wrongEn = BubbleVoicePlayer.voiceSpecFor(isCorrect = false, language = AppLanguage.ENGLISH)
        val wrongHi = BubbleVoicePlayer.voiceSpecFor(isCorrect = false, language = AppLanguage.HINDI)
        assertEquals("Oops!", wrongEn.phrase)
        assertEquals("ओह, फिर कोशिश करें!", wrongHi.phrase)
        assertFalse(wrongEn.enableStadiumEcho)
    }

    @Test
    fun voiceSelectorPrefersDeepMaleEnglishAndHindiVoices() {
        val voices = listOf(
            VoiceCandidate(name = "en-us-x-sfg-local", language = "en", country = "US"),
            VoiceCandidate(name = "en-gb-x-gba-local", language = "en", country = "GB"),
            VoiceCandidate(name = "en-gb-x-rjs-local", language = "en", country = "GB"),
            VoiceCandidate(name = "en-us-x-iol-local", language = "en", country = "US"),
            VoiceCandidate(name = "hi-in-x-hia-local", language = "hi", country = "IN"),
            VoiceCandidate(name = "hi-in-x-hie-local", language = "hi", country = "IN")
        )

        assertEquals(
            "en-gb-x-rjs-local",
            BubbleVoicePlayer.selectPreferredEnglishMaleVoiceName(voices)
        )
        assertEquals(
            "hi-in-x-hie-local",
            BubbleVoicePlayer.selectPreferredHindiMaleVoiceName(voices)
        )
    }
}
