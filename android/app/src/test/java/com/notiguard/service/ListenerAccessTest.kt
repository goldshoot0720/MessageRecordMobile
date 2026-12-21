package com.notiguard.service

import android.content.ActivityNotFoundException
import android.content.ContextWrapper
import android.content.Intent
import android.provider.Settings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class ListenerAccessTest {
    private val actions = mutableListOf<String?>()
    private val context = object : ContextWrapper(RuntimeEnvironment.getApplication()) {
        override fun startActivity(intent: Intent) {
            actions.add(intent.action)
            if (intent.action == Settings.ACTION_NOTIFICATION_LISTENER_DETAIL_SETTINGS) {
                throw ActivityNotFoundException()
            }
            if (denyList) throw SecurityException()
        }
    }
    private var denyList = false

    @Test fun missingDetailPageOpensList() {
        assertTrue(ListenerAccess.openSettings(context))
        assertEquals(listOf(Settings.ACTION_NOTIFICATION_LISTENER_DETAIL_SETTINGS,
            Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS), actions)
    }

    @Test fun restrictedListReturnsFailureForManualInstructions() {
        denyList = true
        assertFalse(ListenerAccess.openSettings(context))
        assertEquals(2, actions.size)
    }

    @Test @Config(sdk = [28])
    fun olderAndroidOnlyTriesListOnce() {
        denyList = true
        assertFalse(ListenerAccess.openSettings(context))
        assertEquals(listOf(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS), actions)
    }
}
