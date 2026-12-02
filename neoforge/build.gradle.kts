import za.co.neroland.gradle.nerolandNode

// A NeoForge node (:neoforge:<mc>). Everything shared - ModDevGradle, common/ source, Maven publishing, Neroland
// Core, Sentry JarJar, JEI/EMI, unit tests, neoforge.mods.toml tokens, runs, ecjCheck - is za.co.neroland.neoforge;
// this file holds what NeroAgriculture does differently.
//
// 26.2 note: until NeoForge 26.2 is on the public Maven, self-build the 26.2.x branch
// (`./gradlew :neoforge:publishToMavenLocal`) and set neo_version_26.2 to the version it prints.
plugins {
    id("za.co.neroland.neoforge")
}

val node = nerolandNode

// The tests also see everything main compiles against (Nerospace, JEI, EMI), plus JOL for the storage benchmark.
sourceSets.test.get().compileClasspath += sourceSets.main.get().compileClasspath
sourceSets.test.get().runtimeClasspath += sourceSets.main.get().runtimeClasspath

dependencies {
    testImplementation("org.openjdk.jol:jol-core:0.17")
    // Nerospace - OPTIONAL sibling, compileOnly against its public api package; never shipped or required.
    // compat/nerospace/NerospaceEnvironmentBridge keeps every Nerospace type behind a lazily loaded holder.
    node.siblingCompileOnly("nerospace", rootProject.property("nerospace_version").toString())
}

tasks.register<JavaExec>("cropStorageBenchmark") {
    group = "verification"
    description = "Gate 3 benchmark for 4096 non-ticking crop storage records."
    dependsOn(tasks.named("testClasses"))
    classpath = sourceSets.test.get().runtimeClasspath
    mainClass = "za.co.neroland.neroagriculture.benchmark.CropStorageBenchmark"
    jvmArgs("-Djol.magicFieldOffset=true", "-Djdk.attach.allowAttachSelf=true")
}

// compat/jei and compat/emi compile only where that recipe viewer has an API for this Minecraft line.
if (node.prop("jei_version_${node.mc}") == null) {
    sourceSets.main.get().java.exclude("za/co/neroland/neroagriculture/compat/jei/**")
}
if (node.prop("emi_file_neoforge_${node.mc}") == null && node.prop("emi_version_${node.mc}") == null) {
    sourceSets.main.get().java.exclude("za/co/neroland/neroagriculture/compat/emi/**")
}
