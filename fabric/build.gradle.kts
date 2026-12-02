import za.co.neroland.gradle.nerolandNode

// A Fabric node (:fabric:<mc>). Everything shared - Loom (loom-remap on obfuscated lines), common/ source, Maven
// publishing, Neroland Core, Sentry, JEI/EMI, fabric.mod.json tokens, the access widener, runs, ecjCheck - is
// za.co.neroland.fabric; this file holds what NeroAgriculture does differently.
plugins {
    id("za.co.neroland.fabric")
}

val node = nerolandNode
val jeiVersion = node.prop("jei_version_${node.mc}")
val emi = node.prop("emi_file_fabric_${node.mc}") != null || node.prop("emi_version_${node.mc}") != null

dependencies {
    // Nerospace - OPTIONAL sibling, compileOnly against its public api package; never shipped or required.
    node.siblingCompileOnly("nerospace", rootProject.property("nerospace_version").toString())
}

// compat/jei and compat/emi compile only where that recipe viewer has an API for this Minecraft line.
if (jeiVersion == null) {
    sourceSets.main.get().java.exclude("za/co/neroland/neroagriculture/compat/jei/**")
}
if (!emi) {
    sourceSets.main.get().java.exclude("za/co/neroland/neroagriculture/compat/emi/**")
}

// The recipe-viewer plugins are listed only where their API exists.
node.tokens["recipe_viewer_entrypoints"] = (if (jeiVersion != null) """,
    "jei_mod_plugin": ["za.co.neroland.neroagriculture.compat.jei.NeroAgricultureJeiPlugin"]""" else "") + (if (emi) """,
    "emi": ["za.co.neroland.neroagriculture.compat.emi.NeroAgricultureEmiPlugin"]""" else "")
