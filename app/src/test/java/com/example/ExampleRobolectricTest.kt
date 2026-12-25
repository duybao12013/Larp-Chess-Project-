package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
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
    assertTrue("Expected non-blank app_name", appName.isNotBlank())
  }

  @Test
  fun `Firebase app ID is generated from Google Services config`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appIdResource = context.resources.getIdentifier(
      "google_app_id",
      "string",
      context.packageName
    )

    assertTrue("Expected Google Services to generate the Firebase app ID", appIdResource != 0)
    assertTrue(
      "Expected the configured Firebase Android app ID",
      context.getString(appIdResource) == "1:722138153700:android:4bffc6ff200816377da2f1"
    )
  }
}
