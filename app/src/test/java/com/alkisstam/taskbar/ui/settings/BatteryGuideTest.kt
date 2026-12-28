package com.alkisstam.taskbar.ui.settings

import com.alkisstam.taskbar.R
import org.junit.Assert.assertEquals
import org.junit.Test

class BatteryGuideTest {

    private fun titles(brand: String, manufacturer: String) = batteryGuidesFor(brand, manufacturer).map { it.titleRes }

    @Test
    fun `known brand shows only its own guide`() {
        assertEquals(listOf(R.string.settings_battery_usage_samsung_title), titles("samsung", "samsung"))
    }

    @Test
    fun `brand wins over manufacturer`() {
        assertEquals(listOf(R.string.settings_battery_usage_redmi_title), titles("Redmi", "Xiaomi"))
    }

    @Test
    fun `manufacturer is used when the brand is unknown`() {
        assertEquals(listOf(R.string.settings_battery_usage_miui_title), titles("Mi", "Xiaomi"))
    }

    @Test
    fun `unknown phone shows every guide`() {
        assertEquals(10, titles("Sony", "Sony").size)
    }
}
