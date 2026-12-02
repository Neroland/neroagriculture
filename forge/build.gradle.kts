import za.co.neroland.gradle.nerolandNode

// A MinecraftForge node (:forge:<mc>). Everything shared - ForgeGradle, JarJar, the legacy renamer, common/ source,
// Maven publishing, Neroland Core, Sentry, JEI/EMI, mods.toml tokens, runs, ecjCheck - is za.co.neroland.forge; this
// file holds what NeroAgriculture does differently.
plugins {
    id("za.co.neroland.forge")
}

val node = nerolandNode

dependencies {
    // Nerospace - OPTIONAL sibling, compileOnly against its public api package; never shipped or required.
    node.siblingCompileOnly("nerospace", rootProject.property("nerospace_version").toString())
}

// compat/jei and compat/emi compile only where that recipe viewer has an API for this Minecraft line.
if (node.prop("jei_version_${node.mc}") == null) {
    sourceSets.main.get().java.exclude("za/co/neroland/neroagriculture/compat/jei/**")
}
if (node.prop("emi_file_neoforge_${node.mc}") == null && node.prop("emi_version_${node.mc}") == null) {
    sourceSets.main.get().java.exclude("za/co/neroland/neroagriculture/compat/emi/**")
}
