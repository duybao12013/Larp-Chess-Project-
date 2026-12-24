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
  fun `Google OAuth web client ID is generated from Firebase config`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val clientIdResource = context.resources.getIdentifier(
      "default_web_client_id",
      "string",
      context.packageName
    )

    assertTrue("Expected Google Services to generate the OAuth client ID", clientIdResource != 0)
    assertTrue(
      "Expected a web OAuth client ID",
      context.getString(clientIdResource).endsWith(".apps.googleusercontent.com")
    )
  }
}
