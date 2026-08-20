package com.equisaas.deviation

import java.time.Instant

class DeviationException(val code: String, message: String) : RuntimeException(message)
data class Audit(val action: String, val role: String, val at: Instant = Instant.now())
data class Deviation(val id: String, val supplierId: String, val description: String, val severity: String, var state: String = "submitted", val audits: MutableList<Audit> = mutableListOf())

class DeviationWorkflow {
    private val deviations = mutableMapOf<String, Deviation>()
    private fun requireRule(value: Boolean, code: String, message: String) { if (!value) throw DeviationException(code, message) }
    private fun audit(deviation: Deviation, action: String, role: String) { deviation.audits += Audit(action, role) }
    fun submit(role: String, id: String, supplierId: String, description: String, severity: String): Deviation {
        requireRule(role == "quality-engineer", "FORBIDDEN", "quality-engineer role is required")
        requireRule(id.startsWith("DEV-") && supplierId.startsWith("SUP-") && description.trim().length >= 10 && severity in setOf("moderate", "major", "critical"), "VALIDATION", "deviation fields are invalid")
        requireRule(id !in deviations, "CONFLICT", "deviation already exists")
        return Deviation(id, supplierId, description.trim(), severity).also { deviations[id] = it; audit(it, "deviation.submitted", role) }
    }
    fun assess(role: String, id: String, mitigation: String): Deviation {
        requireRule(role == "risk-analyst", "FORBIDDEN", "risk-analyst role is required")
        val deviation = get(id); requireRule(deviation.state == "submitted", "CONFLICT", "only submitted deviation can be assessed"); requireRule(mitigation.trim().length >= 10, "VALIDATION", "risk mitigation is required")
        deviation.state = "assessed"; audit(deviation, "deviation.assessed", role); return deviation
    }
    fun approve(role: String, id: String): Deviation {
        requireRule(role == "quality-director", "FORBIDDEN", "quality-director role is required")
        val deviation = get(id); requireRule(deviation.state == "assessed", "CONFLICT", "only assessed deviation can be approved")
        deviation.state = "approved"; audit(deviation, "deviation.approved", role); return deviation
    }
    fun get(id: String): Deviation = deviations[id] ?: throw DeviationException("NOT_FOUND", "deviation was not found")
}
