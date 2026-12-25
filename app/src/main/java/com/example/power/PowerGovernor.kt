package com.example.power

import com.example.data.model.DeviceAudit
import com.example.data.model.PowerMode

data class PowerGovernorAdvisory(
    val effectiveMode: PowerMode,
    val requestedMode: PowerMode,
    val heavyOperationsPermitted: Boolean,
    val autoSafetyOverrideActive: Boolean,
    val reason: String
)

/**
 * Evaluates real Android battery, thermal, memory, and power-saver telemetry across
 * JARVIS's five power modes and gates heavy operations without polling or wake locks.
 */
object PowerGovernor {

    fun evaluate(requestedMode: PowerMode, audit: DeviceAudit?): PowerGovernorAdvisory {
        if (audit == null) {
            return PowerGovernorAdvisory(
                effectiveMode = requestedMode,
                requestedMode = requestedMode,
                heavyOperationsPermitted = requestedMode != PowerMode.RECOVERY && requestedMode != PowerMode.DEEP_SLEEP,
                autoSafetyOverrideActive = false,
                reason = "Device telemetry initializing."
            )
        }

        val thermalSevere = audit.thermalStatus in setOf("Severe", "Critical", "Emergency", "Shutdown") ||
            audit.batteryTempC >= 43.0f
        val criticallyLowBattery = audit.batteryPercent in 0..15 && !audit.isCharging

        if (thermalSevere) {
            return PowerGovernorAdvisory(
                effectiveMode = PowerMode.RECOVERY,
                requestedMode = requestedMode,
                heavyOperationsPermitted = false,
                autoSafetyOverrideActive = requestedMode != PowerMode.RECOVERY,
                reason = "Thermal pressure (${audit.thermalStatus}, ${audit.batteryTempC}°C): heavy model/card indexing paused."
            )
        }

        if (criticallyLowBattery) {
            return PowerGovernorAdvisory(
                effectiveMode = PowerMode.DEEP_SLEEP,
                requestedMode = requestedMode,
                heavyOperationsPermitted = false,
                autoSafetyOverrideActive = requestedMode != PowerMode.DEEP_SLEEP,
                reason = "Critical low battery (${audit.batteryPercent}%, discharging): downgraded safely to Deep Sleep."
            )
        }

        if (audit.isPowerSaveMode && requestedMode == PowerMode.TASK) {
            return PowerGovernorAdvisory(
                effectiveMode = PowerMode.WATCH,
                requestedMode = requestedMode,
                heavyOperationsPermitted = false,
                autoSafetyOverrideActive = true,
                reason = "Android Power Saver active: deferred heavy background task queuing."
            )
        }

        val heavyAllowed = when (requestedMode) {
            PowerMode.DEEP_SLEEP, PowerMode.RECOVERY -> false
            PowerMode.WATCH -> false
            PowerMode.ACTIVE, PowerMode.TASK -> !audit.lowMemory
        }
        val reason = if (!heavyAllowed && audit.lowMemory) {
            "Low memory flag reported by OS (${audit.availRamMb} MB free): heavy model staging blocked."
        } else {
            requestedMode.summary
        }

        return PowerGovernorAdvisory(
            effectiveMode = requestedMode,
            requestedMode = requestedMode,
            heavyOperationsPermitted = heavyAllowed,
            autoSafetyOverrideActive = false,
            reason = reason
        )
    }
}
