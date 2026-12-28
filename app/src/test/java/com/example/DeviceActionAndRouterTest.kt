package com.example

import android.provider.AlarmClock
import android.provider.MediaStore
import android.provider.Settings
import com.example.data.model.MemoryItem
import com.example.data.model.TaskRecord
import com.example.data.model.TaskStatus
import com.example.platform.DeviceActionDispatcher
import com.example.platform.DeviceActionRequest
import com.example.platform.LocalIntentRouter
import com.example.platform.RouterOutcome
import com.example.platform.SettingsSection
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class DeviceActionAndRouterTest {

    @Test
    fun `camera and video commands emit safe MediaStore handoff intents`() {
        val cam = LocalIntentRouter.route("camera kholo", null, emptyList(), emptyList(), emptyList())
        assertTrue(cam is RouterOutcome.LaunchAction)
        val camAction = (cam as RouterOutcome.LaunchAction).action as DeviceActionRequest.OpenCamera
        assertEquals(false, camAction.videoMode)
        assertEquals(MediaStore.ACTION_IMAGE_CAPTURE, DeviceActionDispatcher.buildIntent(camAction).action)

        val vid = LocalIntentRouter.route("record video", null, emptyList(), emptyList(), emptyList())
        assertTrue(vid is RouterOutcome.LaunchAction)
        val vidAction = (vid as RouterOutcome.LaunchAction).action as DeviceActionRequest.OpenCamera
        assertEquals(true, vidAction.videoMode)
        assertEquals(MediaStore.ACTION_VIDEO_CAPTURE, DeviceActionDispatcher.buildIntent(vidAction).action)
    }

    @Test
    fun `web search uses ACTION_VIEW browser handoff and does not hijack search memory or battery`() {
        val search = LocalIntentRouter.route("search battery optimization tips", null, emptyList(), emptyList(), emptyList())
        assertTrue("Expected web search handoff, got $search", search is RouterOutcome.LaunchAction)
        val searchAction = (search as RouterOutcome.LaunchAction).action as DeviceActionRequest.WebSearch
        assertEquals("battery optimization tips", searchAction.query)
        val intent = DeviceActionDispatcher.buildIntent(searchAction)
        assertEquals("android.intent.action.VIEW", intent.action)
        assertTrue(intent.dataString!!.contains("battery+optimization+tips"))

        val mems = listOf(MemoryItem("MEM-1", "Owner note", "Prefers Hindi voice", "Hinglish", "Test", "Until Deleted", 1L))
        val tasks = listOf(TaskRecord("T-1", "Test Hindi audio", "Check RMS", "A-21", TaskStatus.QUEUED, "Low", 1L, 1L, "Queued"))
        val local = LocalIntentRouter.route("search memory Hindi", null, emptyList(), emptyList(), mems, tasks)
        assertTrue(local is RouterOutcome.Reply)
        val reply = (local as RouterOutcome.Reply).text
        assertTrue(reply.contains("Owner note"))
        assertTrue(reply.contains("Test Hindi audio"))
    }

    @Test
    fun `timers alarms settings and unit converter parse cleanly`() {
        val timer = LocalIntentRouter.route("set timer 5 min", null, emptyList(), emptyList(), emptyList())
        assertTrue(timer is RouterOutcome.LaunchAction)
        val timerReq = (timer as RouterOutcome.LaunchAction).action as DeviceActionRequest.SetTimer
        assertEquals(300, timerReq.seconds)
        assertEquals(AlarmClock.ACTION_SET_TIMER, DeviceActionDispatcher.buildIntent(timerReq).action)

        val alarm = LocalIntentRouter.route("alarm 7:30 pm", null, emptyList(), emptyList(), emptyList())
        assertTrue(alarm is RouterOutcome.LaunchAction)
        val alarmReq = (alarm as RouterOutcome.LaunchAction).action as DeviceActionRequest.SetAlarm
        assertEquals(19, alarmReq.hour)
        assertEquals(30, alarmReq.minute)

        val batterySettings = LocalIntentRouter.route("battery settings", null, emptyList(), emptyList(), emptyList())
        assertTrue(batterySettings is RouterOutcome.LaunchAction)
        val settingsReq = (batterySettings as RouterOutcome.LaunchAction).action as DeviceActionRequest.OpenSettings
        assertEquals(SettingsSection.BATTERY, settingsReq.section)
        assertEquals(Settings.ACTION_BATTERY_SAVER_SETTINGS, DeviceActionDispatcher.buildIntent(settingsReq).action)

        val km = LocalIntentRouter.route("convert 2.5 km to m", null, emptyList(), emptyList(), emptyList()) as RouterOutcome.Reply
        assertEquals("2.5 KM = 2500 M", km.text)

        val temp = LocalIntentRouter.route("100 c to f", null, emptyList(), emptyList(), emptyList()) as RouterOutcome.Reply
        assertEquals("100.0 C = 212 F", temp.text)
    }
}
