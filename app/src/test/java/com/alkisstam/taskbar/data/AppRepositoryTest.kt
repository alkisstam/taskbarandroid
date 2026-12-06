package com.alkisstam.taskbar.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AppRepositoryTest {

    private val output = """
        RootTask id=1 bounds=[0,0][1080,2400] displayId=0 userId=0
         configuration={1.0 ?mcc0mnc [en_US] winConfig={ mBounds=Rect(0, 0 - 1080, 2400) mWindowingMode=fullscreen }}
          taskId=1: com.example.app/.MainActivity bounds=[0,0][1080,2400] userId=0 visible=true topActivity=ComponentInfo{com.example.app/com.example.app.MainActivity}
        RootTask id=7 bounds=[120,300][960,1500] displayId=0 userId=0
         configuration={1.0 ?mcc0mnc [en_US] winConfig={ mBounds=Rect(120, 300 - 960, 1500) mWindowingMode=freeform }}
          taskId=7: com.example.app/.MainActivity bounds=[120,300][960,1500] userId=0 visible=true topActivity=ComponentInfo{com.example.app/com.example.app.MainActivity}
        RootTask id=9 bounds=[-40,80][600,900] displayId=0 userId=0
         configuration={1.0 ?mcc0mnc [en_US] winConfig={ mBounds=Rect(-40, 80 - 600, 900) mWindowingMode=freeform }}
          taskId=9: com.example.hidden/.Main bounds=[-40,80][600,900] userId=0 visible=false topActivity=ComponentInfo{com.example.hidden/com.example.hidden.Main}
    """.trimIndent()

    @Test
    fun `finds the visible freeform task and skips the fullscreen one`() {
        assertEquals(listOf(7, 120, 300, 960, 1500), AppRepository.parseFreeformTask(output, "com.example.app"))
    }

    @Test
    fun `hidden, missing and prefix-matching packages give no task`() {
        assertNull(AppRepository.parseFreeformTask(output, "com.example.hidden"))
        assertNull(AppRepository.parseFreeformTask(output, "com.other"))
        assertNull(AppRepository.parseFreeformTask(output, "com.example"))
        assertNull(AppRepository.parseFreeformTask("", "com.example.app"))
    }
}
