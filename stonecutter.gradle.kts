import za.co.neroland.gradle.jsonMap

// Stonecutter controller: the root project's build script (Stonecutter repoints rootProject.buildFileName here).
// The shared node configuration (Java release per line, repositories, common/ processing and renames, resource
// overlays, legacy datapack rewrites, Eclipse projects, syncModels/genAssets) is za.co.neroland.controller; this
// file holds what NeroAgriculture does differently.
plugins {
    id("za.co.neroland.controller")
}

// The version checked out in the IDE / used by a plain `build`. Switch with the generated
// `stonecutterSwitchTo<v>` tasks (or the IDE button). A string LITERAL: Stonecutter rewrites it in place on switch.
stonecutter active "26.4.1"

neroland {
    dependsOnCore = true
    // Nerospace (optional, compileOnly, public api package only): mavenLocal() or its GitHub Packages repository.
    sibling("nerospace")
    // Optional Nerospace dependency, floored at the API version this build compiles against.
    val nerospaceVersion = property("nerospace_version").toString()
    metadataTokens["nerospace_version"] = nerospaceVersion
    metadataTokens["nerospace_version_range"] = "[$nerospaceVersion,3.0)"
    // NeoForge mods.toml uses `mandatory` below 1.20.5.
    legacyDependencyBelow = "1.20.5"
    forgeJarJarMetadataSplit = false
    fabricLegacyAccessWidener = { "legacy.accesswidener" }
    legacyItemModels = false
    legacyLootMatchTool = false
    legacyRecipes {
        // The fabrication recipes' optional `secondary` is an Ingredient too.
        ingredientKeys += "secondary"
        // Below 1.20.5 only the vanilla crafting recipes take `result.item`; NeroAgriculture's own recipe types read
        // `result.id` on every line, so the key is put back (same position) for them.
        transform { json, _ ->
            val result = json["result"]
            if (json["type"] !in listOf<Any?>("minecraft:crafting_shaped", "minecraft:crafting_shapeless") &&
                    result is Map<*, *> && result["item"] != null && result["id"] == null) {
                json["result"] = jsonMap(result).entries.associateTo(LinkedHashMap()) {
                    (if (it.key == "item") "id" else it.key) to it.value
                }
            }
        }
    }

    // Mechanical renames for older lines, applied after Neroland Core's baseline.
    rename("1.20.5", """new (?:Registry)?FriendlyByteBuf\(Unpooled\.buffer\(\), RegistryAccess\.EMPTY\)""", "new FriendlyByteBuf(Unpooled.buffer())")
    rename("1.20.5", """MaterialOperations\.sortedMaterials\(catalog\)\.getFirst\(\)""", "MaterialOperations.sortedMaterials(catalog).get(0)")
    rename("1.20.5", """\b(assemble|getResultItem)(\([^)]*?)net\.minecraft\.core\.HolderLookup\.Provider registries""", "\$1\$2net.minecraft.core.RegistryAccess registries")
    rename("1.20.5", """\bsaveCustomOnly\(registries\)""", "saveWithoutMetadata()")
    rename("1.20.5", """\bgetMaxStackSize\(stack\)""", "Math.min(getMaxStackSize(), stack.getMaxStackSize())")
    rename("1.20.5", """\.saturationModifier\(""", ".saturationMod(")
    rename("1.20.5", """\.alwaysEdible\(""", ".alwaysEat(")
    rename("1.20.5", """ContainerHelper\.(saveAllItems|loadAllItems)\((input|output)\.tag\(\), (\w+), \2\.registries\(\)\)""", "ContainerHelper.\$1(\$2.tag(), \$3)")
    rename("1.20.5", """\bprotected (boolean (?:isRandomlyTicking|canSurvive|skipRendering|propagatesSkylightDown)\()""", "public \$1")
    rename("1.20.5", """RAW_CODEC\.validate\((MaterialVariant|SpeciesVariant)::validate\)""", "RAW_CODEC.comapFlatMap(\$1::validate, java.util.function.Function.identity())")
    rename("1.20.5", """\bTooltipContext context,""", "net.minecraft.world.level.Level tooltipLevel,")
    rename("1.20.5", """\b(candidates|outputs|recipes|matches)\.getFirst\(\)""", "\$1.get(0)")
    rename("1.20.2", """boolean mouseScrolled\(double ([a-zA-Z]\w*), double ([a-zA-Z]\w*), double ([a-zA-Z]\w*), double ([a-zA-Z]\w*)\)""", "boolean mouseScrolled(double \$1, double \$2, double \$4)")
    rename("1.20.2", """\.mouseScrolled\((\w+), (\w+), (?:\w+), (\w+)\)""", ".mouseScrolled(\$1, \$2, \$3)")
    rename("1.20.5", """\bprotected ([\w.]+ (?:getRenderShape|getShape|getCollisionShape|getVisualShape|getDestroyProgress|rotate|mirror|onRemove|updateShape|tick|randomTick|attack)\()""", "public \$1")
    rename("1.20.5", """void saveAdditional\(((?:net\.minecraft\.nbt\.)?CompoundTag \w+), (?:net\.minecraft\.core\.)?HolderLookup\.Provider registries\)""", "void saveAdditional(\$1)")
    rename("1.20.5", """protected void loadAdditional\(((?:net\.minecraft\.nbt\.)?CompoundTag \w+), (?:net\.minecraft\.core\.)?HolderLookup\.Provider registries\)""", "public void load(\$1)")
    rename("1.20.5", """super\.saveAdditional\((\w+), registries\)""", "super.saveAdditional(\$1)")
    rename("1.20.5", """super\.loadAdditional\((\w+), registries\)""", "super.load(\$1)")
    rename("1.20.5", """CompoundTag getUpdateTag\((?:net\.minecraft\.core\.)?HolderLookup\.Provider registries\)""", "CompoundTag getUpdateTag()")
    rename("1.20.5", """super\.getUpdateTag\(registries\)""", "super.getUpdateTag()")
    rename("1.20.5", """ContainerHelper\.(saveAllItems|loadAllItems)\((\w+), ([\w.]+(?:\(\))?), registries\)""", "ContainerHelper.\$1(\$2, \$3)")
    rename("1.20.5", """Value(Input|Output)\.of\(tag, registries\)""", "Value\$1.of(tag, null)")
    rename("1.20.5", """ItemStack\.isSameItemSameComponents\(""", "ItemStack.isSameItemSameTags(")
    rename("1.20.5", """\b\w*Math\.clamp\(""", "net.minecraft.util.Mth.clamp(")
    rename("1.20.5", """Item\.TooltipContext (?:context|ctx),""", "net.minecraft.world.level.Level tooltipLevel,")
    rename("1.20.5", """\.appendHoverText\(stack, (?:context|ctx),""", ".appendHoverText(stack, tooltipLevel,")
    rename("1.20.5", """\.getOrThrow\(\)""", ".result().orElseThrow()")
    rename("1.21", """\bSingleRecipeInput (?=input = new SingleRecipeInput)""", "SimpleContainer ")
    rename("1.21", """new SingleRecipeInput\(items\.get\(PRIMARY\)\)""", "new SimpleContainer(items.get(PRIMARY))")
    rename("1.21.2", """\.setId\(key\)""", "")
    rename("1.21.2", """\.useBlockDescriptionPrefix\(\)""", "")
    rename("26.1", """import net\.minecraft\.world\.item\.ItemStackTemplate;""", "import za.co.neroland.neroagriculture.recipe.compat.ItemStackTemplate;")
    rename("1.21.2", """\.recipeAccess\(\)""", ".getRecipeManager()")
    rename("1.21.9", """\.noCollision\(\)""", ".noCollission()")
    rename("26.1", """\.entityTags\(\)""", ".getTags()")
    rename("1.21.5", """\bMobEffects\.HASTE\b""", "MobEffects.DIG_SPEED")
    rename("1.21.2", """import mezz\.jei\.api\.recipe\.types\.IRecipeType;""", "")
    rename("1.21.2", """\bIRecipeType\b""", "mezz.jei.api.recipe.RecipeType")
    rename("26.1", """\bextractLabels\(""", "renderLabels(")
    rename("1.21.9", """\bnet\.minecraft\.client\.input\.MouseButtonEvent\b""", "za.co.neroland.neroagriculture.client.compat.MouseButtonEvent")
}
