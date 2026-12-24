package za.co.neroland.neroagriculture.machine;

import java.util.Optional;
import java.util.UUID;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
//? if >=1.21 {
import net.minecraft.world.item.crafting.SingleRecipeInput;
//?} else {
/*import net.minecraft.world.SimpleContainer;
*///?}
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import org.jetbrains.annotations.Nullable;

import za.co.neroland.neroagriculture.automation.AutomationOwner;
import za.co.neroland.neroagriculture.automation.ErasedOwners;
import za.co.neroland.neroagriculture.catalog.MaterialCatalog;
import za.co.neroland.neroagriculture.catalog.ResolvedMaterial;
import za.co.neroland.neroagriculture.config.AgricultureConfig;
import za.co.neroland.neroagriculture.content.FragmentCharge;
import za.co.neroland.nerolandcore.upgrade.UpgradeModules;
import za.co.neroland.neroagriculture.content.FragmentTier;
import za.co.neroland.neroagriculture.content.MaterialVariant;
import za.co.neroland.neroagriculture.menu.FoundationMachineMenu;
import za.co.neroland.neroagriculture.network.AgricultureNetwork;
import za.co.neroland.neroagriculture.network.MachineMenuPositionPayload;
import za.co.neroland.neroagriculture.recipe.FabricationRecipe;
import za.co.neroland.neroagriculture.registry.ModBlockEntities;
import za.co.neroland.neroagriculture.registry.ModDataComponents;
import za.co.neroland.neroagriculture.registry.ModItems;
import za.co.neroland.neroagriculture.registry.ModRecipeSerializers;
import za.co.neroland.nerolandcore.fluid.FluidBuffer;
import za.co.neroland.nerolandcore.fluid.NeroFluidStorage;
import za.co.neroland.nerolandcore.machine.AbstractMachineBlockEntity;
import za.co.neroland.nerolandcore.progression.MaterialMilestoneDefinitions;
import za.co.neroland.nerolandcore.progression.MaterialMilestones;
import za.co.neroland.nerolandcore.progression.MaterialObservation;
import za.co.neroland.nerolandcore.progression.ProgressionGates;
import za.co.neroland.nerolandcore.sideconfig.Channel;
import za.co.neroland.nerolandcore.sideconfig.SideConfig;
import za.co.neroland.nerolandcore.sideconfig.SideMode;
import za.co.neroland.nerolandcore.sideconfig.SidePreset;
import za.co.neroland.nerolandcore.sideconfig.SlotGroup;

/** Persistent, automatable Stage 5 fabrication machine shared by the finite machine ids. */
public final class FoundationMachineBlockEntity extends AbstractMachineBlockEntity
        implements WorldlyContainer, MenuProvider, AutomationOwner.Owned {
    public static final int SLOT_COUNT = 5;
    public static final int PRIMARY = 0;
    public static final int SECONDARY = 1;
    public static final int TERTIARY = 2;
    public static final int OUTPUT = 3;
    public static final int SECONDARY_OUTPUT = 4;
    public static final int UPGRADE_START = 5;
    public static final int TOTAL_MENU_SLOTS = 7;
    private static final int[] SLOTS = {0, 1, 2, 3, 4};
    /** Idle machines re-resolve on this fallback cadence when nothing marked the inputs dirty. */
    private static final int IDLE_RECHECK_TICKS = 20;
    private final NonNullList<ItemStack> items = NonNullList.withSize(SLOT_COUNT, ItemStack.EMPTY);
    private final FluidBuffer fluid;
    private int fabricationProgress;
    private int fabricationMax;
    private MachineBlockedReason blockedReason = MachineBlockedReason.IDLE;
    private String activeRecipe = "";
    /** Placing player (progression owner); opt-out via {@code automation.track_owner}, erasure-aware. */
    @Nullable private UUID owner;
    private boolean inputsDirty = true;
    private int idleRecheck;
    private static final int GENERATOR_RATE = 8;
    private static final int GENERATOR_BURN_TICKS = 400;
    private int burnTicks;

    // Gauge slots ship as permille fractions: ContainerData syncs shorts, and both the configured
    // energy capacity and datapack recipe ticks can exceed 32,767 (see menu.GaugeData).
    private final ContainerData menuData = new ContainerData() {
        @Override public int get(int index) {
            return switch (index) {
                case 0 -> za.co.neroland.neroagriculture.menu.GaugeData.permille(fabricationProgress, fabricationMax);
                case 1 -> za.co.neroland.neroagriculture.menu.GaugeData.SCALE;
                case 2 -> za.co.neroland.neroagriculture.menu.GaugeData.permille(
                        getEnergy().getAmount(), getEnergy().getCapacity());
                case 3 -> blockedReason.ordinal();
                case 4 -> kind().ordinal();
                default -> 0;
            };
        }
        // set() is only ever invoked on the client's SimpleContainerData copy, never on this
        // server-side view — and the gauge slots are scaled fractions, not raw state — so no-op.
        @Override public void set(int index, int value) { }
        @Override public int getCount() { return 5; }
    };

    public FoundationMachineBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.FOUNDATION_MACHINE.get(), pos, state,
                AgricultureConfig.MACHINE_ENERGY_CAPACITY.get(), AgricultureConfig.MACHINE_ENERGY_RATE.get(),
                2, UpgradeModules.CLASSIFIER);
        this.fluid = new FluidBuffer(AgricultureConfig.MACHINE_FLUID_CAPACITY.get(), this::setChanged);
        boolean generator = kind() == MachineKind.GENERATOR;
        installSideConfig(SideConfig.builder()
                .channel(Channel.ITEM, SlotGroup.of("input", PRIMARY, SECONDARY, TERTIARY),
                        SlotGroup.of("output", OUTPUT, SECONDARY_OUTPUT))
                .channel(Channel.FLUID).channel(Channel.ENERGY)
                .defaultPreset(generator ? SidePreset.GENERATOR : SidePreset.PROCESSOR)
                .autoEject(Channel.ENERGY, generator)
                .allow(Channel.ENERGY, generator ? SideMode.INPUT : SideMode.OUTPUT, false).build())
                .withItems(() -> this).withFluid(this::getFluid);
    }

    public NeroFluidStorage getFluid() { return fluid; }
    public MachineKind kind() { return MachineKind.of(getBlockState().getBlock()); }
    public MachineBlockedReason blockedReason() { return blockedReason; }
    public int fabricationProgress() { return fabricationProgress; }
    public int fabricationMax() { return fabricationMax; }

    public static void tick(Level level, BlockPos pos, BlockState state, FoundationMachineBlockEntity machine) {
        AbstractMachineBlockEntity.tick(level, pos, state, machine);
        SideConfigMigration.tick(machine);
        if (level instanceof ServerLevel serverLevel) machine.tickFabrication(serverLevel);
    }

    private void tickFabrication(ServerLevel level) {
        if (kind() == MachineKind.GENERATOR) {
            tickGenerator();
            return;
        }
        if (kind() == MachineKind.RESEARCH_BENCH) return;
        if (kind() == MachineKind.OTHER) {
            stop(MachineBlockedReason.IDLE);
            return;
        }
        // Idle gate: while nothing is fabricating, re-resolving (recipe index + catalog walk) only
        // happens when the inventory changed or on a slow fallback cadence, never every tick.
        boolean active = fabricationProgress > 0 || blockedReason == MachineBlockedReason.RUNNING;
        if (!active && !inputsDirty && --idleRecheck > 0) return;
        idleRecheck = IDLE_RECHECK_TICKS;
        inputsDirty = false;
        Resolution resolution = resolve(level);
        if (resolution.operation == null) {
            stop(resolution.reason);
            return;
        }
        Operation operation = resolution.operation;
        if (!activeRecipe.equals(operation.key)) {
            fabricationProgress = 0;
            activeRecipe = operation.key;
        }
        var modifiers = modifiers();
        fabricationMax = Math.max(1, (int) Math.round(operation.ticks / modifiers.speedMultiplier()));
        int totalEnergy = Math.max(0, (int) Math.round(operation.energy * modifiers.energyMultiplier()));
        int energyPerTick = FabricationRules.energyPerTick(totalEnergy, fabricationMax);
        if (getEnergy().extract(energyPerTick, true) < energyPerTick) {
            blockedReason = MachineBlockedReason.NO_POWER;
            return;
        }
        getEnergy().extract(energyPerTick, false);
        fabricationProgress++;
        blockedReason = MachineBlockedReason.RUNNING;
        if (fabricationProgress >= fabricationMax) {
            Resolution finalCheck = resolve(level);
            if (finalCheck.operation == null) {
                stop(finalCheck.reason);
                return;
            }
            apply(finalCheck.operation);
            unlockNextTier(level, finalCheck.operation.output);
            fabricationProgress = 0;
            blockedReason = MachineBlockedReason.COMPLETE;
        }
        setChanged();
    }

    private void tickGenerator() {
        if (!FabricationRules.canGenerate(energy.getAmount(), energy.getCapacity(), GENERATOR_RATE)) {
            blockedReason = MachineBlockedReason.OUTPUT_FULL;
            return;
        }
        if (burnTicks == 0) {
            ItemStack fuel = items.get(PRIMARY);
            if (!fuel.is(net.minecraft.world.item.Items.COAL) && !fuel.is(net.minecraft.world.item.Items.CHARCOAL)) {
                blockedReason = MachineBlockedReason.IDLE;
                return;
            }
            fuel.shrink(1);
            burnTicks = GENERATOR_BURN_TICKS;
        }
        energy.generate(GENERATOR_RATE);
        burnTicks--;
        fabricationProgress = GENERATOR_BURN_TICKS - burnTicks;
        fabricationMax = GENERATOR_BURN_TICKS;
        blockedReason = MachineBlockedReason.RUNNING;
        setChanged();
    }

    private Resolution resolve(ServerLevel level) {
        return switch (kind()) {
            case EXTRACTOR -> resolveExtraction(level);
            case INFUSER -> resolveInfusion(level);
            case SYNTHESIZER -> items.get(PRIMARY).is(ModItems.RESOURCE_FRAGMENT.get())
                    ? resolveConversion(level) : resolveSynthesis(level);
            default -> new Resolution(MachineBlockedReason.IDLE, null);
        };
    }

    private Resolution resolveExtraction(ServerLevel level) {
        var catalog = MaterialCatalog.forServer(level.getServer());
        Optional<ResolvedMaterial> match = MaterialOperations.matchAny(items.get(PRIMARY), catalog);
        if (match.isEmpty()) return fail(MachineBlockedReason.NO_RECIPE);
        var definition = match.get().definition();
        if (!catalog.lookup(definition.id()).permitsGrowth()) return fail(MachineBlockedReason.CATALOG_DISABLED);
        FabricationRecipe recipe = findRecipe(level, ModRecipeSerializers.EXTRACTION.get(),
                candidate -> candidate.material().isEmpty() || candidate.material().get().equals(definition.id()));
        boolean fallback = recipe == null && fallbackAllowed(level, ModRecipeSerializers.EXTRACTION.get(), match.get());
        if (recipe == null && !fallback) return fail(MachineBlockedReason.NO_RECIPE);
        ItemStack neutral = new ItemStack(MaterialOperations.neutralFragment(definition.tier()),
                recipe == null ? 2 : recipe.resultTemplate().count());
        ItemStack material = new ItemStack(ModItems.RESOURCE_FRAGMENT.get());
        ModDataComponents.MATERIAL_VARIANT.set(material, MaterialVariant.of(definition.id(), definition.tier()));
        za.co.neroland.neroagriculture.content.MaterialTints.apply(material, definition.color(), definition.visualFamily());
        Operation operation = recipe == null ? catalogOperation("extract", definition, 1, 0, 0, neutral, material)
                : operation(recipe, recipe.inputCount(), 0, 0, neutral, material);
        return canOutput(operation) ? ok(operation) : fail(MachineBlockedReason.OUTPUT_FULL);
    }

    private Resolution resolveInfusion(ServerLevel level) {
        // A Resource Fragment in the primary slot means the player is fusing an alloy seed; a Tier
        // Fragment means the ordinary upgrade/charge step. Fusion owns the outcome once it starts.
        if (items.get(PRIMARY).is(ModItems.RESOURCE_FRAGMENT.get())) return resolveFusion(level);
        boolean charging = items.get(SECONDARY).is(ModItems.BLANK_SEED.get());
        FabricationRecipe recipe = findRecipe(level, ModRecipeSerializers.INFUSING.get(), candidate ->
                candidate.resultTemplate().create().is(ModItems.CHARGED_SEED.get()) == charging);
        if (recipe == null || recipe.family().isEmpty()) return fail(MachineBlockedReason.NO_RECIPE);
        FragmentTier family = recipe.family().get();
        if (!gateOpen(level, family)) return fail(MachineBlockedReason.GATE_CLOSED);
        ItemStack result = recipe.assemble(new SingleRecipeInput(items.get(PRIMARY)));
        int secondary = 0;
        if (result.is(ModItems.CHARGED_SEED.get())) {
            if (!items.get(SECONDARY).is(ModItems.BLANK_SEED.get())) return fail(MachineBlockedReason.NO_RECIPE);
            ModDataComponents.FRAGMENT_CHARGE.set(result, FragmentCharge.of(family));
            secondary = 1;
        }
        Operation operation = operation(recipe, recipe.inputCount(), secondary, 0, result, ItemStack.EMPTY);
        return canOutput(operation) ? ok(operation) : fail(MachineBlockedReason.OUTPUT_FULL);
    }

    /**
     * Fuse two resources into a combined/alloy seed (e.g. Iron Fragment + Coal → Steel Seed). Unlike
     * ordinary synthesis, fusion does not consume the alloy resource as an input, but requires the
     * player's discovery and research of it when research is enabled. The alloy must exist in the
     * catalog (a mod provides it) for the seed to grow and convert, so
     * fusion is dormant-safe when the alloy is absent. The alloy seed inherits the alloy resource's own
     * catalog tier so the downstream grow → fragments → resource loop stays consistent.
     */
    private Resolution resolveFusion(ServerLevel level) {
        if (!AgricultureConfig.FUSION_ENABLED.get()) return fail(MachineBlockedReason.NO_RECIPE);
        MaterialVariant primary = ModDataComponents.MATERIAL_VARIANT.get(items.get(PRIMARY));
        if (primary == null) return fail(MachineBlockedReason.INVALID_COMPONENT);
        var primaryLookup = MaterialCatalog.forServer(level.getServer()).lookup(primary.material());
        if (!primaryLookup.permitsGrowth()) return fail(MachineBlockedReason.CATALOG_DISABLED);
        FragmentTier primaryTier = primaryLookup.material().orElseThrow().definition().tier();
        if (!FabricationRules.materialMatches(primary, primary.material(), primaryTier)) {
            return fail(MachineBlockedReason.INVALID_COMPONENT);
        }
        FabricationRecipe recipe = findRecipe(level, ModRecipeSerializers.FUSION.get(), candidate ->
                candidate.material().isPresent() && candidate.material().get().equals(primary.material())
                        && candidate.resultMaterial().isPresent() && candidate.secondary().isPresent()
                        && candidate.secondary().get().test(items.get(SECONDARY)));
        if (recipe == null) return fail(MachineBlockedReason.NO_RECIPE);
        if (items.get(SECONDARY).getCount() < recipe.secondaryCount()) {
            return fail(MachineBlockedReason.INVALID_COMPONENT);
        }
        var alloy = recipe.resultMaterial().get();
        var lookup = MaterialCatalog.forServer(level.getServer()).lookup(alloy);
        if (!lookup.permitsGrowth()) return fail(MachineBlockedReason.CATALOG_DISABLED);
        var definition = lookup.material().orElseThrow().definition();
        FragmentTier tier = definition.tier();
        if (tier.ordinal() > fusionMaxTier().ordinal()) return fail(MachineBlockedReason.CATALOG_DISABLED);
        MachineBlockedReason progressionBlock = progressionBlock(level, tier, definition.gate(), alloy);
        if (progressionBlock != null) return fail(progressionBlock);
        ItemStack seed = new ItemStack(ModItems.RESOURCE_SEED.get());
        ModDataComponents.MATERIAL_VARIANT.set(seed, MaterialVariant.of(alloy, tier));
        za.co.neroland.neroagriculture.content.MaterialTints.apply(seed, definition.color(), definition.visualFamily());
        Operation operation = operation(recipe, recipe.inputCount(), recipe.secondaryCount(), 0, seed, ItemStack.EMPTY);
        return canOutput(operation) ? ok(operation) : fail(MachineBlockedReason.OUTPUT_FULL);
    }

    private static FragmentTier fusionMaxTier() {
        try {
            return FragmentTier.valueOf(AgricultureConfig.FUSION_MAX_TIER.get().toUpperCase(java.util.Locale.ROOT));
        } catch (IllegalArgumentException e) {
            return FragmentTier.VOIDITE;
        }
    }

    private Resolution resolveSynthesis(ServerLevel level) {
        var catalog = MaterialCatalog.forServer(level.getServer());
        Optional<ResolvedMaterial> match = MaterialOperations.matchAny(items.get(PRIMARY), catalog);
        if (match.isEmpty()) return fail(MachineBlockedReason.NO_RECIPE);
        var definition = match.get().definition();
        if (!catalog.lookup(definition.id()).permitsGrowth()) return fail(MachineBlockedReason.CATALOG_DISABLED);
        FabricationRecipe recipe = findRecipe(level, ModRecipeSerializers.SYNTHESIZING.get(), candidate ->
                (candidate.material().isEmpty() || candidate.material().get().equals(definition.id()))
                        && (candidate.family().isEmpty() || candidate.family().get() == definition.tier()));
        boolean fallback = recipe == null && fallbackAllowed(level, ModRecipeSerializers.SYNTHESIZING.get(), match.get());
        if (recipe == null && !fallback) return fail(MachineBlockedReason.NO_RECIPE);
        // Resource seed = the real resource (PRIMARY) + N matching Tier Fragments (SECONDARY) + a Prospora
        // Seed base (TERTIARY). Requiring the real resource keeps seeds an amplifier, never a way to obtain
        // a resource the player has never seen; the Tier Fragment ties seed cost to ladder progress.
        int fragmentCost = FabricationRules.fragmentsPerSeed(definition.tier());
        var tierFragment = MaterialOperations.neutralFragment(definition.tier());
        if (!items.get(SECONDARY).is(tierFragment)
                || items.get(SECONDARY).getCount() < fragmentCost
                || !items.get(TERTIARY).is(ModItems.PROSPORA_SEED.get())) {
            return fail(MachineBlockedReason.INVALID_COMPONENT);
        }
        MachineBlockedReason progressionBlock =
                progressionBlock(level, definition.tier(), definition.gate(), definition.id());
        if (progressionBlock != null) return fail(progressionBlock);
        ItemStack seed = new ItemStack(ModItems.RESOURCE_SEED.get());
        ModDataComponents.MATERIAL_VARIANT.set(seed, MaterialVariant.of(definition.id(), definition.tier()));
        za.co.neroland.neroagriculture.content.MaterialTints.apply(seed, definition.color(), definition.visualFamily());
        Operation operation = recipe == null ? catalogOperation("synthesize", definition, 1, fragmentCost, 1, seed, ItemStack.EMPTY)
                : operation(recipe, recipe.inputCount(), fragmentCost, 1, seed, ItemStack.EMPTY);
        return canOutput(operation) ? ok(operation) : fail(MachineBlockedReason.OUTPUT_FULL);
    }

    /**
     * What the owner's progression still blocks for {@code material}, or null when it may be made. A machine without
     * an owner has no progression to check: see {@link FabricationRules#ownerlessMayRun}. An owner who is offline
     * keeps it closed.
     */
    @Nullable
    private MachineBlockedReason progressionBlock(ServerLevel level, FragmentTier tier,
            net.minecraft.resources.@Nullable Identifier gate, net.minecraft.resources.Identifier material) {
        ServerPlayer player = gatePlayer(level);
        if (player == null) {
            boolean gated = gate != null || MachineProgression.gate(tier) != null
                    || !za.co.neroland.neroagriculture.progression.SiblingOverlays.tierSatisfied(null, tier);
            return FabricationRules.ownerlessMayRun(owner != null, gated, AgricultureConfig.REQUIRE_RESEARCH.get(),
                    AutomationOwner.trackingEnabled()) ? null : MachineBlockedReason.GATE_CLOSED;
        }
        if (!gateOpen(player, tier) || gate != null && !ProgressionGates.isOpen(player, gate)) {
            return MachineBlockedReason.GATE_CLOSED;
        }
        return researchBlock(player, material);
    }

    @Nullable
    private static MachineBlockedReason researchBlock(ServerPlayer player, net.minecraft.resources.Identifier material) {
        return FabricationRules.researchBlock(AgricultureConfig.REQUIRE_RESEARCH.get(),
                MaterialMilestones.isObserved(player, MaterialMilestoneDefinitions.MATERIAL_DISCOVERED, material),
                MaterialMilestones.isObserved(player, MachineProgression.RESOURCE_RESEARCH, material));
    }

    private Resolution resolveConversion(ServerLevel level) {
        MaterialVariant variant = ModDataComponents.MATERIAL_VARIANT.get(items.get(PRIMARY));
        if (variant == null) return fail(MachineBlockedReason.INVALID_COMPONENT);
        var lookup = MaterialCatalog.forServer(level.getServer()).lookup(variant.material());
        if (!lookup.permitsGrowth()) return fail(MachineBlockedReason.CATALOG_DISABLED);
        var definition = lookup.material().orElseThrow().definition();
        if (variant.family() != definition.tier()) return fail(MachineBlockedReason.INVALID_COMPONENT);
        MachineBlockedReason progressionBlock =
                progressionBlock(level, definition.tier(), definition.gate(), definition.id());
        if (progressionBlock != null) return fail(progressionBlock);
        // Prefer a material-specific conversion recipe; otherwise fall back to the generic one so EVERY
        // catalog material (auto-discovered included) can convert — output and cost come from the catalog.
        FabricationRecipe recipe = findRecipe(level, ModRecipeSerializers.CONVERSION.get(), candidate ->
                candidate.material().isPresent() && candidate.material().get().equals(definition.id()));
        boolean specific = recipe != null;
        if (recipe == null) {
            if (!CatalogFabrication.genericConversionAllowed(lookup.material().orElseThrow().source(), definition)) {
                return fail(MachineBlockedReason.NO_RECIPE);
            }
            recipe = findRecipe(level, ModRecipeSerializers.CONVERSION.get(), candidate -> candidate.material().isEmpty());
        }
        if (recipe == null) return fail(MachineBlockedReason.NO_RECIPE);
        int cost = Math.max(definition.conversion(), specific ? recipe.inputCount() : 0);
        if (items.get(PRIMARY).getCount() < cost) return fail(MachineBlockedReason.NO_RECIPE);
        ItemStack result;
        if (specific) {
            result = recipe.assemble(new SingleRecipeInput(items.get(PRIMARY)));
            if (!BuiltInRegistries.ITEM.getKey(result.getItem()).equals(definition.output())) {
                return fail(MachineBlockedReason.INVALID_COMPONENT);
            }
        } else {
            var output = BuiltInRegistries.ITEM.getValue(definition.output());
            if (output == null || output == net.minecraft.world.item.Items.AIR) {
                return fail(MachineBlockedReason.NO_RECIPE);
            }
            result = new ItemStack(output);
        }
        Operation operation = operation(recipe, cost, 0, 0, result, ItemStack.EMPTY);
        return canOutput(operation) ? ok(operation) : fail(MachineBlockedReason.OUTPUT_FULL);
    }

    public boolean tryResearch(ServerPlayer player) {
        if (kind() != MachineKind.RESEARCH_BENCH || !stillValid(player)) return false;
        //? if >=1.21.6 {
        ServerLevel level = player.level();
        //?} else {
        /*ServerLevel level = player.serverLevel();
        *///?}
        FabricationRecipe recipe = findRecipe(level, ModRecipeSerializers.RESEARCHING.get(), candidate -> true);
        var match = MaterialOperations.matchAny(items.get(PRIMARY), MaterialCatalog.forServer(level.getServer()));
        boolean fallback = recipe == null && match.isPresent()
                && fallbackAllowed(level, ModRecipeSerializers.RESEARCHING.get(), match.get());
        if (!fallback && (recipe == null || recipe.material().isEmpty())) {
            stop(MachineBlockedReason.NO_RECIPE);
            return false;
        }
        var subject = recipe == null ? match.orElseThrow().definition().id() : recipe.material().orElseThrow();
        ItemStack displayResult = recipe == null ? new ItemStack(ModItems.RESOURCE_SEED.get())
                : recipe.assemble(new SingleRecipeInput(items.get(PRIMARY)));
        var milestone = displayResult.is(ModItems.FOOD_SEED.get()) ? MachineProgression.FOOD_RESEARCH
                : displayResult.is(ModItems.ALIEN_SEED.get()) ? MachineProgression.ALIEN_RESEARCH
                : MachineProgression.RESOURCE_RESEARCH;
        if (milestone == MachineProgression.RESOURCE_RESEARCH) {
            var lookup = MaterialCatalog.forServer(level.getServer()).lookup(subject);
            if (!lookup.permitsGrowth()) {
                stop(MachineBlockedReason.CATALOG_DISABLED);
                return false;
            }
            var definition = lookup.material().orElseThrow().definition();
            if (!MaterialMilestones.isObserved(player, MaterialMilestoneDefinitions.MATERIAL_DISCOVERED, subject)) {
                if (definition.worldRestriction() != null
                        && definition.worldRestriction().dimension().getNamespace().equals("nerospace")) {
                    stop(MachineBlockedReason.MILESTONE_REQUIRED);
                    return false;
                }
                String sampleNamespace = BuiltInRegistries.ITEM.getKey(items.get(PRIMARY).getItem()).getNamespace();
                MaterialObservation observation = sampleNamespace.equals(definition.output().getNamespace())
                        ? MaterialObservation.OWNER_MOD : MaterialObservation.PLAYER_PICKUP;
                MaterialMilestones.observe(player, MaterialMilestoneDefinitions.MATERIAL_DISCOVERED,
                        subject, observation);
            }
            if (!MaterialMilestones.isObserved(player, MaterialMilestoneDefinitions.MATERIAL_DISCOVERED, subject)) {
                stop(MachineBlockedReason.MILESTONE_REQUIRED);
                return false;
            }
        }
        if (!MaterialMilestones.isObserved(player, milestone, subject)) {
            MaterialMilestones.observe(player, milestone, subject, MaterialObservation.OWNER_MOD);
        }
        if (!MaterialMilestones.isObserved(player, milestone, subject)) {
            stop(MachineBlockedReason.RESEARCH_REQUIRED);
            return false;
        }
        items.get(PRIMARY).shrink(recipe == null ? 1 : recipe.inputCount());
        if (milestone == MachineProgression.FOOD_RESEARCH || milestone == MachineProgression.ALIEN_RESEARCH) {
            za.co.neroland.neroagriculture.food.FoodCatalog.lookup(level.getServer(), subject).ifPresent(definition -> {
                ItemStack seed = new ItemStack(definition.kind() == za.co.neroland.neroagriculture.food.FoodDefinition.Kind.ALIEN
                        ? ModItems.ALIEN_SEED.get() : ModItems.FOOD_SEED.get());
                ModDataComponents.SPECIES_VARIANT.set(seed,
                        za.co.neroland.neroagriculture.content.SpeciesVariant.of(definition.id()));
                //? if >=26.3 {
                if (!player.getInventory().add(seed)) player.drop(seed, false, net.minecraft.util.Prediction.SERVER_ONLY);
                //?} else {
                /*if (!player.getInventory().add(seed)) player.drop(seed, false);
                *///?}
            });
        }
        blockedReason = MachineBlockedReason.COMPLETE;
        // Personal record for quest packs and other Core listeners; gates nothing (see AgricultureMilestones).
        za.co.neroland.neroagriculture.progression.AgricultureMilestones.record(player,
                za.co.neroland.neroagriculture.progression.AgricultureMilestones.FIRST_RESEARCH);
        setChanged();
        return true;
    }

    @Nullable
    private FabricationRecipe findRecipe(ServerLevel level, RecipeType<FabricationRecipe> type,
            java.util.function.Predicate<FabricationRecipe> extra) {
        SingleRecipeInput input = new SingleRecipeInput(items.get(PRIMARY));
        for (FabricationRecipe recipe : FabricationRecipeCache.recipes(level, type)) {
            if (recipe.matches(input, level) && extra.test(recipe)) return recipe;
        }
        return null;
    }

    private boolean fallbackAllowed(ServerLevel level, RecipeType<FabricationRecipe> type, ResolvedMaterial material) {
        boolean explicit = FabricationRecipeCache.recipes(level, type).stream()
                .anyMatch(recipe -> recipe.material().filter(material.definition().id()::equals).isPresent()
                        || recipe.material().isEmpty() && recipe.ingredient().test(items.get(PRIMARY)));
        return CatalogFabrication.eligible(material.source(), material.definition(), explicit)
                && MaterialCatalog.forServer(level.getServer()).lookup(material.definition().id()).permitsGrowth();
    }

    private boolean gateOpen(ServerLevel level, FragmentTier family) {
        if (MachineProgression.gate(family) == null) return true;
        ServerPlayer player = gatePlayer(level);
        return player != null && gateOpen(player, family);
    }

    /**
     * When the machine finishes producing a tier fragment, open the next tier's native gate for the
     * machine's owner (respecting the gate's
     * prerequisites via {@link ProgressionGates#tryOpen}). This is the standalone unlock: extracting
     * Territe opens Refinement, condensing Forgite opens Synthesis, and so on up the ladder — no sibling
     * mod required.
     */
    private void unlockNextTier(ServerLevel level, ItemStack output) {
        FragmentTier produced = fragmentTierOf(output);
        if (produced == null) return;
        var gate = za.co.neroland.neroagriculture.progression.AgricultureGates.gateUnlockedByProducing(produced);
        if (gate == null) return;
        ServerPlayer player = gatePlayer(level);
        if (player != null) ProgressionGates.tryOpen(player, gate);
    }

    @Nullable
    private static FragmentTier fragmentTierOf(ItemStack stack) {
        if (stack.is(ModItems.TERRITE_FRAGMENT.get())) return FragmentTier.TERRITE;
        if (stack.is(ModItems.FORGITE_FRAGMENT.get())) return FragmentTier.FORGITE;
        if (stack.is(ModItems.ORBITE_FRAGMENT.get())) return FragmentTier.ORBITE;
        if (stack.is(ModItems.COLONITE_FRAGMENT.get())) return FragmentTier.COLONITE;
        if (stack.is(ModItems.VOIDITE_FRAGMENT.get())) return FragmentTier.VOIDITE;
        return null;
    }

    private static boolean gateOpen(ServerPlayer player, FragmentTier family) {
        var gate = MachineProgression.gate(family);
        return (gate == null || ProgressionGates.isOpen(player, gate))
                && za.co.neroland.neroagriculture.progression.SiblingOverlays.tierSatisfied(player, family);
    }

    /** Owner-first (nearest-player fallback only when no owner is recorded) — see {@link AutomationOwner#gatePlayer}. */
    @Nullable
    private ServerPlayer gatePlayer(ServerLevel level) {
        return AutomationOwner.gatePlayer(level, owner);
    }

    @Override public @Nullable UUID automationOwner() { return owner; }
    @Override public void clearAutomationOwner() { owner = null; setChanged(); }
    public void setOwner(@Nullable UUID owner) {
        this.owner = AutomationOwner.trackingEnabled() ? owner : null;
        setChanged();
    }

    @Override public void setRemoved() { AutomationOwner.untrack(this); super.setRemoved(); }
    @Override public void clearRemoved() {
        super.clearRemoved();
        AutomationOwner.track(this);
        if (owner != null && level instanceof ServerLevel serverLevel) {
            owner = ErasedOwners.filter(owner, serverLevel.getServer());
        }
    }

    /** Breaking/replacing the machine (any cause, creative and explosions included) drops the contents. */
    //? if >=1.21.5 {
    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        super.preRemoveSideEffects(pos, state);
    //?} else {
    /*// Before 1.21.5 there is no block-entity removal hook; the block's onRemove calls this.
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
    *///?}
        if (this.level instanceof ServerLevel) Containers.dropContents(this.level, pos, this);
    }

    private boolean canOutput(Operation operation) {
        return canMerge(OUTPUT, operation.output) && canMerge(SECONDARY_OUTPUT, operation.secondaryOutput);
    }

    private boolean canMerge(int slot, ItemStack addition) {
        if (addition.isEmpty()) return true;
        ItemStack existing = items.get(slot);
        return existing.isEmpty() || ItemStack.isSameItemSameComponents(existing, addition)
                && existing.getCount() + addition.getCount() <= existing.getMaxStackSize();
    }

    private void apply(Operation operation) {
        merge(OUTPUT, operation.output);
        merge(SECONDARY_OUTPUT, operation.secondaryOutput);
        items.get(PRIMARY).shrink(operation.consumePrimary);
        items.get(SECONDARY).shrink(operation.consumeSecondary);
        items.get(TERTIARY).shrink(operation.consumeTertiary);
        inputsDirty = true; // consumed/produced in place — re-resolve next tick, not on the idle cadence
    }

    private void merge(int slot, ItemStack addition) {
        if (addition.isEmpty()) return;
        if (items.get(slot).isEmpty()) items.set(slot, addition.copy());
        else items.get(slot).grow(addition.getCount());
    }

    private static Operation operation(FabricationRecipe recipe, int primary, int secondary, int tertiary,
            ItemStack output, ItemStack secondaryOutput) {
        String key = recipe.getType() + "|" + recipe.material().map(Object::toString).orElse("") + "|"
                + recipe.family().map(Enum::name).orElse("") + "|"
                + BuiltInRegistries.ITEM.getKey(recipe.resultTemplate().item().value()) + "|"
                + recipe.resultTemplate().count() + "|" + recipe.inputCount() + "|" + recipe.energy()
                + "|" + recipe.ticks() + "|" + BuiltInRegistries.ITEM.getKey(output.getItem());
        return new Operation(key, recipe.energy(), recipe.ticks(), primary, secondary, tertiary, output, secondaryOutput);
    }

    private static Operation catalogOperation(String action, za.co.neroland.neroagriculture.catalog.MaterialDefinition definition,
            int primary, int secondary, int tertiary, ItemStack output, ItemStack secondaryOutput) {
        int energy = CatalogFabrication.extractionEnergy(definition.tier());
        int ticks = CatalogFabrication.extractionTicks(definition.tier());
        if (action.equals("synthesize")) { energy *= 2; ticks += 40; }
        String key = "catalog|" + action + "|" + definition.id() + "|" + definition.tier();
        return new Operation(key, energy, ticks, primary, secondary, tertiary, output, secondaryOutput);
    }

    private static Resolution ok(Operation operation) { return new Resolution(MachineBlockedReason.RUNNING, operation); }
    private static Resolution fail(MachineBlockedReason reason) { return new Resolution(reason, null); }
    private void stop(MachineBlockedReason reason) {
        if (fabricationProgress != 0 || fabricationMax != 0 || blockedReason != reason) {
            fabricationProgress = 0;
            fabricationMax = 0;
            activeRecipe = "";
            blockedReason = reason;
            setChanged();
        }
    }

    //? if >=1.21.6 {
    @Override protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
    //?} else {
    /*@Override protected void saveAdditional(net.minecraft.nbt.CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ValueOutput output = ValueOutput.of(tag, registries);
    *///?}
        //? if >=1.21.6 {
        ContainerHelper.saveAllItems(output, items);
        //?} else {
        /*ContainerHelper.saveAllItems(output.tag(), items, output.registries());
        *///?}
        output.putInt("FluidAmount", fluid.getRawAmount());
        output.putString("Fluid", BuiltInRegistries.FLUID.getKey(fluid.getRawFluid()).toString());
        output.putInt("FabricationProgress", fabricationProgress);
        output.putInt("FabricationMax", fabricationMax);
        output.putInt("BlockedReason", blockedReason.ordinal());
        output.putString("ActiveRecipe", activeRecipe);
        output.putInt("GeneratorBurnTicks", burnTicks);
        AutomationOwner.save(output, owner);
        SideConfigMigration.save(output);
    }

    //? if >=1.21.6 {
    @Override protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
    //?} else {
    /*@Override protected void loadAdditional(net.minecraft.nbt.CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        ValueInput input = ValueInput.of(tag, registries);
    *///?}
        SideConfigMigration.load(this, input);
        //? if >=1.21.6 {
        ContainerHelper.loadAllItems(input, items);
        //?} else {
        /*ContainerHelper.loadAllItems(input.tag(), items, input.registries());
        *///?}
        fluid.setRaw(BuiltInRegistries.FLUID.getValue(
                net.minecraft.resources.Identifier.parse(input.getStringOr("Fluid", "minecraft:empty"))),
                input.getIntOr("FluidAmount", 0));
        fabricationProgress = Math.max(0, input.getIntOr("FabricationProgress", 0));
        fabricationMax = Math.max(0, input.getIntOr("FabricationMax", 0));
        blockedReason = MachineBlockedReason.byOrdinal(input.getIntOr("BlockedReason", 0));
        activeRecipe = input.getStringOr("ActiveRecipe", "");
        burnTicks = Math.clamp(input.getIntOr("GeneratorBurnTicks", 0), 0, GENERATOR_BURN_TICKS);
        owner = AutomationOwner.load(input);
        inputsDirty = true;
    }

    @Override public Component getDisplayName() { return getBlockState().getBlock().getName(); }
    @Override public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        if (player instanceof ServerPlayer serverPlayer) {
            AgricultureNetwork.sendToPlayer(serverPlayer, new MachineMenuPositionPayload(id, worldPosition.asLong()));
        }
        return new FoundationMachineMenu(id, inventory, this, za.co.neroland.neroagriculture.menu.GaugeData.withRaw(menuData,
                () -> getEnergy().getAmount(), () -> getEnergy().getCapacity()), worldPosition);
    }
    @Override public int[] getSlotsForFace(net.minecraft.core.Direction side) { return SLOTS.clone(); }
    @Override public boolean canPlaceItemThroughFace(int slot, ItemStack stack,
            @Nullable net.minecraft.core.Direction side) { return slot <= TERTIARY && canPlaceItem(slot, stack); }
    @Override public boolean canTakeItemThroughFace(int slot, ItemStack stack,
            net.minecraft.core.Direction side) { return slot >= OUTPUT; }
    @Override public int getContainerSize() { return TOTAL_MENU_SLOTS; }
    @Override public boolean isEmpty() {
        return items.stream().allMatch(ItemStack::isEmpty)
                && upgrades.items().stream().allMatch(ItemStack::isEmpty);
    }
    @Override public ItemStack getItem(int slot) {
        return slot < SLOT_COUNT ? items.get(slot) : upgrades.getStack(slot - UPGRADE_START);
    }
    @Override public ItemStack removeItem(int slot, int amount) {
        ItemStack out = slot < SLOT_COUNT ? ContainerHelper.removeItem(items, slot, amount)
                : upgrades.getStack(slot - UPGRADE_START).split(amount);
        if (!out.isEmpty()) {
            inputsDirty = true;
            setChanged();
        }
        return out;
    }
    @Override public ItemStack removeItemNoUpdate(int slot) {
        inputsDirty = true;
        if (slot < SLOT_COUNT) return ContainerHelper.takeItem(items, slot);
        ItemStack out = upgrades.getStack(slot - UPGRADE_START);
        upgrades.setStack(slot - UPGRADE_START, ItemStack.EMPTY);
        return out;
    }
    @Override public void setItem(int slot, ItemStack stack) {
        ItemStack bounded = stack.copyWithCount(Math.min(stack.getCount(), getMaxStackSize(stack)));
        if (slot < SLOT_COUNT) items.set(slot, bounded);
        else upgrades.setStack(slot - UPGRADE_START, bounded);
        inputsDirty = true;
        setChanged();
    }
    @Override public boolean canPlaceItem(int slot, ItemStack stack) {
        if (slot >= UPGRADE_START) return upgrades.isModule(stack);
        if (slot >= OUTPUT) return false;
        return switch (kind()) {
            case GENERATOR -> slot == PRIMARY && (stack.is(net.minecraft.world.item.Items.COAL)
                    || stack.is(net.minecraft.world.item.Items.CHARCOAL));
            case EXTRACTOR, RESEARCH_BENCH -> slot == PRIMARY;
            case INFUSER -> slot == PRIMARY || slot == SECONDARY && stack.is(ModItems.BLANK_SEED.get());
            // Mirrors what the resolvers actually consume: synthesis (resolveSynthesis) takes neutral
            // Tier Fragments in SECONDARY and a Prospora Seed in TERTIARY; conversion (resolveConversion)
            // takes only the PRIMARY resource fragment. The old filter accepted RESOURCE_FRAGMENT /
            // CHARGED_SEED here, which no synthesizer recipe reads — hoppers could never feed it.
            case SYNTHESIZER -> slot == PRIMARY || slot == SECONDARY && fragmentTierOf(stack) != null
                    || slot == TERTIARY && stack.is(ModItems.PROSPORA_SEED.get());
            default -> slot <= TERTIARY;
        };
    }
    @Override public boolean stillValid(Player player) { return !isRemoved() && player.distanceToSqr(
            getBlockPos().getX() + 0.5, getBlockPos().getY() + 0.5, getBlockPos().getZ() + 0.5) <= 64.0; }
    @Override public void clearContent() {
        items.clear();
        for (int index = 0; index < upgrades.slots(); index++) upgrades.setStack(index, ItemStack.EMPTY);
        inputsDirty = true;
        setChanged();
    }

    private record Operation(String key, int energy, int ticks, int consumePrimary, int consumeSecondary,
            int consumeTertiary, ItemStack output, ItemStack secondaryOutput) { }
    private record Resolution(MachineBlockedReason reason, @Nullable Operation operation) { }
}
