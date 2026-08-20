package com.equisaas.deviation

import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.util.UUID

class DeviationException(val code: String, message: String) : RuntimeException(message)
enum class DeviationState { SUBMITTED, ASSESSED, APPROVED, REJECTED, WITHDRAWN, EXPIRED }
data class Actor(val id: String, val role: String)
data class AuditEvent(val id: String = UUID.randomUUID().toString(), val action: String, val actorId: String, val actorRole: String, val at: Instant, val details: String)
data class RiskAssessment(val mitigation: String, val residualRisk: String, val assessedBy: String, val at: Instant)
data class Deviation(val id: String, val supplierId: String, val description: String, val severity: String, val requestedBy: String, val expiresOn: LocalDate, var state: DeviationState = DeviationState.SUBMITTED, var assessment: RiskAssessment? = null, var decisionReason: String? = null, val audits: MutableList<AuditEvent> = mutableListOf())

class DeviationWorkflow(private val clock: Clock = Clock.systemUTC()) {
    private val deviations = linkedMapOf<String, Deviation>()
    private fun requireRule(value: Boolean, code: String, message: String) { if (!value) throw DeviationException(code, message) }
    private fun requireRole(actor: Actor, role: String) = requireRule(actor.role == role, "FORBIDDEN", "$role role is required")
    private fun audit(deviation: Deviation, action: String, actor: Actor, details: String) { deviation.audits += AuditEvent(action = action, actorId = actor.id, actorRole = actor.role, at = clock.instant(), details = details) }
    private fun currentDay() = LocalDate.now(clock.withZone(ZoneOffset.UTC))
    private fun active(deviation: Deviation) { if (deviation.state == DeviationState.APPROVED && deviation.expiresOn.isBefore(currentDay())) { deviation.state = DeviationState.EXPIRED; deviation.audits += AuditEvent(action = "deviation.expired", actorId = "system", actorRole = "system", at = clock.instant(), details = "Approval expired") } }
    fun submit(actor: Actor, id: String, supplierId: String, description: String, severity: String, expiresOn: String): Deviation {
        requireRole(actor, "quality-engineer"); val expiry = runCatching { LocalDate.parse(expiresOn) }.getOrElse { throw DeviationException("VALIDATION", "expiresOn must be an ISO date") }
        requireRule(id.startsWith("DEV-") && supplierId.startsWith("SUP-") && description.trim().length >= 20 && severity in setOf("moderate", "major", "critical") && !expiry.isBefore(currentDay()), "VALIDATION", "deviation fields are invalid")
        requireRule(id !in deviations, "CONFLICT", "deviation already exists")
        return Deviation(id, supplierId, description.trim(), severity, actor.id, expiry).also { deviations[id] = it; audit(it, "deviation.submitted", actor, "severity=$severity") }
    }
    fun assess(actor: Actor, id: String, mitigation: String, residualRisk: String): Deviation {
        requireRole(actor, "risk-analyst"); val deviation = get(id); active(deviation); requireRule(deviation.state == DeviationState.SUBMITTED, "CONFLICT", "only submitted deviation can be assessed"); requireRule(mitigation.trim().length >= 20 && residualRisk in setOf("low", "medium", "high"), "VALIDATION", "risk assessment fields are invalid")
        deviation.assessment = RiskAssessment(mitigation.trim(), residualRisk, actor.id, clock.instant()); deviation.state = DeviationState.ASSESSED; audit(deviation, "deviation.assessed", actor, "residualRisk=$residualRisk"); return deviation
    }
    fun decide(actor: Actor, id: String, approve: Boolean, reason: String): Deviation {
        requireRole(actor, "quality-director"); val deviation = get(id); active(deviation); requireRule(deviation.state == DeviationState.ASSESSED, "CONFLICT", "only assessed deviation can be decided"); requireRule(reason.trim().length >= 12, "VALIDATION", "decision reason is required")
        deviation.state = if (approve) DeviationState.APPROVED else DeviationState.REJECTED; deviation.decisionReason = reason.trim(); audit(deviation, if (approve) "deviation.approved" else "deviation.rejected", actor, "reason=${reason.trim()}"); return deviation
    }
    fun withdraw(actor: Actor, id: String, reason: String): Deviation { val deviation = get(id); requireRule(actor.id == deviation.requestedBy || actor.role == "quality-director", "FORBIDDEN", "requestor or quality-director role is required"); active(deviation); requireRule(deviation.state in setOf(DeviationState.SUBMITTED, DeviationState.ASSESSED), "CONFLICT", "only open deviations can be withdrawn"); requireRule(reason.trim().length >= 12, "VALIDATION", "withdrawal reason is required"); deviation.state = DeviationState.WITHDRAWN; audit(deviation, "deviation.withdrawn", actor, reason.trim()); return deviation }
    fun get(id: String): Deviation { val deviation = deviations[id] ?: throw DeviationException("NOT_FOUND", "deviation was not found"); active(deviation); return deviation }
    fun list(supplierId: String? = null): List<Deviation> = deviations.values.filter { supplierId == null || it.supplierId == supplierId }.onEach { active(it) }
}
