package xyz.mpv.rex.ui.preferences.components

import androidx.annotation.StringRes
import xyz.mpv.rex.R
import xyz.mpv.rex.preferences.SubtitleArea

@StringRes
internal fun subtitleAreaLabelRes(area: SubtitleArea): Int =
  when (area) {
    SubtitleArea.Screen -> R.string.player_sheets_sub_area_on_screen
    SubtitleArea.Video -> R.string.player_sheets_sub_area_on_video
  }

@StringRes
internal fun subtitleAreaSummaryRes(area: SubtitleArea): Int =
  when (area) {
    SubtitleArea.Screen -> R.string.player_sheets_sub_area_on_screen_summary
    SubtitleArea.Video -> R.string.player_sheets_sub_area_on_video_summary
  }
