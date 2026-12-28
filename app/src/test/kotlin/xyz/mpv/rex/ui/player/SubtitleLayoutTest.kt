package xyz.mpv.rex.ui.player

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import xyz.mpv.rex.preferences.SubtitleArea
import xyz.mpv.rex.preferences.resolveSubtitleAreaMigration

class SubtitleLayoutTest {

  @Test
  fun onVideoWithWindowScalingKeepsScaleButTurnsMarginsOff() {
    val values = subtitleLayoutMpvValues(area = SubtitleArea.Video, scaleByWindow = true)

    assertEquals("yes", values["sub-scale-by-window"])
    assertEquals("yes", values["secondary-sub-scale-by-window"])
    assertEquals("no", values["sub-use-margins"])
    assertEquals("no", values["secondary-sub-use-margins"])
    assertEquals("no", values["sub-ass-force-margins"])
  }

  @Test
  fun onScreenWithWindowScalingAllowsMargins() {
    val values = subtitleLayoutMpvValues(area = SubtitleArea.Screen, scaleByWindow = true)

    assertEquals("yes", values["sub-scale-by-window"])
    assertEquals("yes", values["secondary-sub-scale-by-window"])
    assertEquals("yes", values["sub-use-margins"])
    assertEquals("yes", values["secondary-sub-use-margins"])
    assertEquals("yes", values["sub-ass-force-margins"])
  }

  @Test
  fun areaAndScalingAreIndependentInEveryCombination() {
    val screenFixed = subtitleLayoutMpvValues(SubtitleArea.Screen, scaleByWindow = false)
    assertEquals("no", screenFixed["sub-scale-by-window"])
    assertEquals("no", screenFixed["secondary-sub-scale-by-window"])
    assertEquals("yes", screenFixed["sub-use-margins"])
    assertEquals("yes", screenFixed["secondary-sub-use-margins"])
    assertEquals("yes", screenFixed["sub-ass-force-margins"])

    val videoFixed = subtitleLayoutMpvValues(SubtitleArea.Video, scaleByWindow = false)
    assertEquals("no", videoFixed["sub-scale-by-window"])
    assertEquals("no", videoFixed["secondary-sub-scale-by-window"])
    assertEquals("no", videoFixed["sub-use-margins"])
    assertEquals("no", videoFixed["secondary-sub-use-margins"])
    assertEquals("no", videoFixed["sub-ass-force-margins"])
  }

  @Test
  fun legacyScalePreferenceMigratesToEquivalentSubtitleArea() {
    assertEquals(SubtitleArea.Screen, resolveSubtitleAreaMigration(true, hasExistingPreferences = true))
    assertEquals(SubtitleArea.Video, resolveSubtitleAreaMigration(false, hasExistingPreferences = true))
  }

  @Test
  fun existingInstallWithoutLegacyKeyKeepsScreenDefault() {
    assertEquals(
      SubtitleArea.Screen,
      resolveSubtitleAreaMigration(null, hasExistingPreferences = true),
    )
  }

  @Test
  fun cleanInstallUsesVideoDefault() {
    assertNull(resolveSubtitleAreaMigration(null, hasExistingPreferences = false))
  }

  @Test
  fun mpvMarginsValueRoundTripsToSubtitleArea() {
    assertEquals(SubtitleArea.Screen, SubtitleArea.fromMpvUseMargins("yes"))
    assertEquals(SubtitleArea.Video, SubtitleArea.fromMpvUseMargins("no"))
    assertNull(SubtitleArea.fromMpvUseMargins(null))
  }
}
