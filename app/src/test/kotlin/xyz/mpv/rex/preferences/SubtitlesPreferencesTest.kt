package xyz.mpv.rex.preferences

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import xyz.mpv.rex.preferences.preference.Preference
import xyz.mpv.rex.preferences.preference.PreferenceStore

class SubtitlesPreferencesTest {

  private class InMemoryPreference<T>(
    private val key: String,
    private val defaultValue: T,
    private val storage: MutableMap<String, Any?>,
  ) : Preference<T> {
    private val flow = MutableStateFlow(get())

    override fun key(): String = key
    @Suppress("UNCHECKED_CAST")
    override fun get(): T = (storage[key] as? T) ?: defaultValue
    override fun set(value: T) {
      storage[key] = value
      flow.value = value
    }
    override fun isSet(): Boolean = storage.containsKey(key)
    override fun delete() {
      storage.remove(key)
      flow.value = defaultValue
    }
    override fun defaultValue(): T = defaultValue
    override fun changes(): Flow<T> = flow.asStateFlow()
    override fun stateIn(scope: CoroutineScope) = flow.asStateFlow()
  }

  private class InMemoryPreferenceStore(
    initial: Map<String, Any?> = emptyMap(),
  ) : PreferenceStore {
    val storage = mutableMapOf<String, Any?>().apply { putAll(initial) }

    override fun getString(key: String, defaultValue: String): Preference<String> =
      InMemoryPreference(key, defaultValue, storage)

    override fun getLong(key: String, defaultValue: Long): Preference<Long> =
      InMemoryPreference(key, defaultValue, storage)

    override fun getInt(key: String, defaultValue: Int): Preference<Int> =
      InMemoryPreference(key, defaultValue, storage)

    override fun getFloat(key: String, defaultValue: Float): Preference<Float> =
      InMemoryPreference(key, defaultValue, storage)

    override fun getBoolean(key: String, defaultValue: Boolean): Preference<Boolean> =
      InMemoryPreference(key, defaultValue, storage)

    override fun getStringSet(key: String, defaultValue: Set<String>): Preference<Set<String>> =
      InMemoryPreference(key, defaultValue, storage)

    override fun <T> getObject(
      key: String,
      defaultValue: T,
      serializer: (T) -> String,
      deserializer: (String) -> T,
    ): Preference<T> = InMemoryPreference(key, defaultValue, storage)

    override fun getAll(): Map<String, *> = storage
  }

  @Test
  fun cleanInstallDefaultsToVideoAndWritesMigrationMarker() {
    val store = InMemoryPreferenceStore()
    val preferences = SubtitlesPreferences(store)

    assertEquals(SubtitleArea.Video, preferences.subtitleArea.get())
    assertEquals(true, store.storage["sub_area_migrated"])
  }

  @Test
  fun legacyScalePreferenceMapsToEquivalentArea() {
    val screenStore = InMemoryPreferenceStore(mapOf("sub_scale_by_window" to true))
    assertEquals(SubtitleArea.Screen, SubtitlesPreferences(screenStore).subtitleArea.get())
    assertTrue(screenStore.storage.containsKey("sub_area")) // explicit choice is persisted

    val videoStore = InMemoryPreferenceStore(mapOf("sub_scale_by_window" to false))
    assertEquals(SubtitleArea.Video, SubtitlesPreferences(videoStore).subtitleArea.get())
    assertEquals(false, videoStore.storage["sub_scale_by_window"]) // old key is left untouched
  }

  @Test
  fun existingInstallWithoutLegacyKeyKeepsPreviousScreenBehavior() {
    val store = InMemoryPreferenceStore(mapOf("dark_mode" to "System"))
    val preferences = SubtitlesPreferences(store)

    assertEquals(SubtitleArea.Screen, preferences.subtitleArea.get())
  }

  @Test
  fun resettingAreaAfterMigrationFallsBackToVideoDefault() {
    val store = InMemoryPreferenceStore(mapOf("sub_scale_by_window" to true))
    val migrated = SubtitlesPreferences(store)
    assertEquals(SubtitleArea.Screen, migrated.subtitleArea.get())

    migrated.subtitleArea.delete()
    assertEquals(SubtitleArea.Video, migrated.subtitleArea.get())

    // Re-creating preferences (next app start) must not run the migration again.
    val reloaded = SubtitlesPreferences(store)
    assertEquals(SubtitleArea.Video, reloaded.subtitleArea.get())
    assertFalse(store.storage.containsKey("sub_area"))
  }
}
