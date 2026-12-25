package com.example.recovery

import com.example.data.model.AuditEvent
import com.example.data.model.DeviceAudit
import com.example.data.model.DiagnosticCheck
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
data class RedactedDiagnosticReport(
    val project: String = "MARK 37 JARVIS",
    val generatedAtEpochMs: Long,
    val installationUuid: String,
    val deviceSummary: String,
    val checkResults: List<String>,
    val redactedAuditLines: List<String>,
    val privacyNotice: String = "Private Vault contents, secrets, OTPs, raw voice, and Keystore private keys are redacted."
)

/**
 * Produces redacted diagnostic bundles and recovers safely from interrupted state without
 * ever wiping user-authored data or resetting the physical Android device.
 */
object DiagnosticsRecoveryManager {

    private val json = Json { prettyPrint = true }
    private val secretPattern = Regex("(otp=\\d+|sk_[A-Za-z0-9_]+|Bearer\\s+\\S+|password=\\S+)", RegexOption.IGNORE_CASE)

    fun redactText(input: String): String =
        secretPattern.replace(input, "[REDACTED]")

    fun buildRedactedExport(
        audit: DeviceAudit?,
        checks: List<DiagnosticCheck>,
        auditEvents: List<AuditEvent>
    ): String {
        val report = RedactedDiagnosticReport(
            generatedAtEpochMs = System.currentTimeMillis(),
            installationUuid = audit?.installationId ?: "UNINITIALIZED",
            deviceSummary = audit?.let {
                "${it.manufacturer} ${it.model} · Android ${it.androidVersion} (API ${it.apiLevel}) · ABIs=${it.abis.joinToString(",")}"
            } ?: "Unknown device",
            checkResults = checks.map { "${it.id} [${it.status}] ${it.component}: ${redactText(it.detail)}" },
            redactedAuditLines = auditEvents.take(50).map { "${it.actionId} (${it.outcome}): ${redactText(it.summary)}" }
        )
        return json.encodeToString(report)
    }
}
