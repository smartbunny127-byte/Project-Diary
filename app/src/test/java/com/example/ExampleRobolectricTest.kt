package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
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
    assertEquals("Project Diary", appName)
  }

  @Test
  fun `inr formatter formats Indian lakh numbering`() {
    assertEquals("₹12,50,000", com.example.util.InrFormatter.format(1250000.0))
    assertEquals("₹4,250.50", com.example.util.InrFormatter.format(4250.5))
  }
}
