package com.equisaas.deviation

fun main() {
    fun checkRule(value: Boolean, message: String) { if (!value) error(message) }
    fun fails(action: () -> Unit) { try { action(); error("expected failure") } catch (_: DeviationException) { } }
    val workflow = DeviationWorkflow(); workflow.submit("quality-engineer", "DEV-272", "SUP-272", "Temporary material specification variance", "major"); workflow.assess("risk-analyst", "DEV-272", "Segregate inventory and complete reinspection"); checkRule(workflow.approve("quality-director", "DEV-272").state == "approved", "approval failed")
    val controls = DeviationWorkflow(); fails { controls.submit("supplier-owner", "DEV-272", "SUP-272", "Temporary material specification variance", "major") }; fails { controls.submit("quality-engineer", "bad", "bad", "short", "low") }; controls.submit("quality-engineer", "DEV-273", "SUP-272", "Temporary material specification variance", "critical"); fails { controls.submit("quality-engineer", "DEV-273", "SUP-272", "Temporary material specification variance", "critical") }; fails { controls.approve("quality-director", "DEV-273") }; fails { controls.assess("risk-analyst", "DEV-none", "Segregate inventory and complete reinspection") }
    println("DeviationWorkflowTest passed")
}

