package xyz.mpv.rex.ui.player

import xyz.mpv.rex.preferences.SubtitleArea

/**
 * Builds the mpv subtitle layout properties for the two independent preferences:
 *
 * - [scaleByWindow] only controls whether subtitle text is sized relative to the window.
 * - [area] only controls where subtitles may be drawn. `Screen` allows mpv's black borders
 *   (letterbox / pillarbox bars) to be used; `Video` confines subtitles to the video rectangle.
 *
 * `sub-use-margins=yes` is what lets plain-text (and force-overridden ASS) subtitles move into
 * the black borders. For native ASS subtitles `sub-ass-force-margins` is the matching switch,
 * so both must follow the subtitle area and not the scaling preference.
 */
internal fun subtitleLayoutMpvValues(
  area: SubtitleArea,
  scaleByWindow: Boolean,
): Map<String, String> {
  val scaleValue = if (scaleByWindow) "yes" else "no"
  val marginsValue = area.mpvUseMargins
  return linkedMapOf(
    "sub-scale-by-window" to scaleValue,
    "secondary-sub-scale-by-window" to scaleValue,
    "sub-use-margins" to marginsValue,
    "secondary-sub-use-margins" to marginsValue,
    "sub-ass-force-margins" to marginsValue,
  )
}

/**
 * Applies [subtitleLayoutMpvValues] through the caller's setter so the initial option setup,
 * per-file property application and live in-player toggles all stay in sync.
 */
internal fun applySubtitleLayout(
  area: SubtitleArea,
  scaleByWindow: Boolean,
  set: (name: String, value: String) -> Unit,
) {
  subtitleLayoutMpvValues(area, scaleByWindow).forEach { (name, value) -> set(name, value) }
}
