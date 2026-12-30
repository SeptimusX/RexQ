package xyz.mpv.rex.domain.ytdl

import android.content.Context
import xyz.mpv.rex.domain.ytdl.model.ResolvedPlaylist
import xyz.mpv.rex.domain.ytdl.model.ResolvedStream
import xyz.mpv.rex.domain.ytdl.model.StreamExtractionOptions
import xyz.mpv.rex.preferences.YtdlPreferences

/**
 * Compatibility facade left for call sites that still import the old web-extraction types.
 *
 * The REX Ytdlp companion add-on integration has been removed: this client no longer queries
 * installed packages, binds a companion service, or accepts IPC from another app. Every extraction
 * request fails fast without touching the network.
 */
@Suppress("UNUSED_PARAMETER")
class YtDlClient(
  context: Context,
  preferences: YtdlPreferences? = null,
) {
  fun isAddonInstalled(): Boolean = false

  fun requiresYtdl(url: String): Boolean = false

  suspend fun resolveStream(
    url: String,
    options: StreamExtractionOptions = StreamExtractionOptions(),
  ): ResolvedStream = ResolvedStream.failure(REMOVED_MESSAGE)

  suspend fun extractPlaylist(
    url: String,
    options: StreamExtractionOptions = StreamExtractionOptions(),
  ): ResolvedPlaylist = ResolvedPlaylist.failure(url, REMOVED_MESSAGE)

  fun unbind() = Unit

  private companion object {
    const val REMOVED_MESSAGE = "yt-dlp integration has been removed"
  }
}
