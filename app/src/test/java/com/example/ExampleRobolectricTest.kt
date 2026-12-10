package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Veyra", appName)
  }

  @Test
  fun `verify theme palettes count`() {
    val themes = com.example.model.ThemePalettes.ALL_THEMES
    assertEquals(18, themes.size)
  }

  @Test
  fun `verify songs catalog has tamil hits`() {
    val songs = com.example.data.CatalogData.SONGS
    assertTrue(songs.any { it.title == "Naan Pizhai" })
    assertTrue(songs.any { it.title == "Vaathi Coming" })
  }
}
