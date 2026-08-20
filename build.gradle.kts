plugins {
    kotlin("jvm") version "2.1.0"
    application
}
repositories { mavenCentral() }
application { mainClass.set("com.equisaas.deviation.AppKt") }
kotlin { jvmToolchain(21) }
tasks.register<JavaExec>("workflowTest") {
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("com.equisaas.deviation.DeviationWorkflowTestKt")
}
