package za.co.neroland.neroagriculture.demo;

//? if >=26.3 {
import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.HopperBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

import za.co.neroland.nerolandcore.demo.DemoBuildContext;
import za.co.neroland.nerolandcore.demo.DemoFootprint;
import za.co.neroland.nerolandcore.demo.DemoModule;
import za.co.neroland.nerolandcore.demo.DemoRegistry;
import za.co.neroland.nerolandcore.sideconfig.Channel;
import za.co.neroland.nerolandcore.sideconfig.SideConfigured;
import za.co.neroland.nerolandcore.sideconfig.SideMode;
import za.co.neroland.nerolandcore.storage.CreativeItemStoreBlockEntity;

import za.co.neroland.neroagriculture.NeroAgricultureCommon;
import za.co.neroland.neroagriculture.automation.AreaMachineBlockEntity;
import za.co.neroland.neroagriculture.command.AgricultureGallery;
import za.co.neroland.neroagriculture.command.KitchenExhibit;
import za.co.neroland.neroagriculture.content.FragmentTier;
import za.co.neroland.neroagriculture.crop.CropVariantState;
import za.co.neroland.neroagriculture.crop.CropVisuals;
import za.co.neroland.neroagriculture.crop.GrowBedBlockEntity;
import za.co.neroland.neroagriculture.crop.ResourceCropBlock;
import za.co.neroland.neroagriculture.crop.ResourceCropBlockEntity;
import za.co.neroland.neroagriculture.crop.SpeciesCropBlock;
import za.co.neroland.neroagriculture.crop.SpeciesCropBlockEntity;
import za.co.neroland.neroagriculture.genetics.GeneticsStationBlockEntity;
import za.co.neroland.neroagriculture.genetics.Genetics;
import za.co.neroland.neroagriculture.registry.ModBlocks;
import za.co.neroland.neroagriculture.registry.ModDataComponents;
import za.co.neroland.neroagriculture.registry.ModItems;

// NeroAgriculture's exhibit in a Neroland Core Nero Mods Demo world: seven stops facing the path through the middle
// of the plot. North: a walk-in greenhouse, a Crop Tower and a genetics corner. South: a farm of ore crops and the
// fragment machines. East: a kitchen and,
// across the path, a restaurant. Fixed offsets only; every block is unowned and nothing about the player is read or stored.
public final class NeroAgricultureDemoModule implements DemoModule {

    private static final DemoFootprint FOOTPRINT = DemoFootprint.of(45, 25);

    // Ores that grow under the open sky, one column each in the farm.
    private static final List<String> FARM_ORES = List.of("c:coal", "c:copper", "c:iron", "c:gold", "c:redstone",
            "c:lapis", "c:quartz");

    // Greenhouse planting. No two species in this list breed with each other, so nothing drops in there.
    private static final List<Plant> GREENHOUSE_PLANTS = List.of(
            new Plant("food/earth_grain_loaf", FragmentTier.TERRITE),
            new Plant("food/greenxertz_driftmelon", FragmentTier.FORGITE),
            new Plant("alien/voidchorus", FragmentTier.ORBITE),
            new Plant("food/cindara_emberroot", FragmentTier.ORBITE),
            new Plant("food/glacira_frostberry", FragmentTier.ORBITE),
            new Plant("alien/greenxertz_sporepod", FragmentTier.COLONITE),
            new Plant("food/greenxertz_lungmoss", FragmentTier.FORGITE),
            new Plant("alien/hybrid_gloomvine", FragmentTier.COLONITE),
            new Plant("food/greenxertz_oxyvine", FragmentTier.FORGITE));

    private record Plant(String species, FragmentTier tier) { }

    public static void register() {
        try {
            DemoRegistry.register(new NeroAgricultureDemoModule());
        } catch (RuntimeException | LinkageError e) {
            NeroAgricultureCommon.LOGGER.warn("[NeroAgriculture] demo module not registered: {}",
                    e.getClass().getSimpleName());
        }
    }

    @Override
    public String modId() {
        return NeroAgricultureCommon.MOD_ID;
    }

    @Override
    public Component displayName() {
        return Component.translatable("demo.neroagriculture.name");
    }

    @Override
    public Identifier icon() {
        return Identifier.fromNamespaceAndPath(NeroAgricultureCommon.MOD_ID, "textures/item/engineered_food.png");
    }

    @Override
    public DemoFootprint footprint() {
        return FOOTPRINT;
    }

    @Override
    public List<Component> guide() {
        return List.of(Component.translatable("demo.neroagriculture.guide.1"),
                Component.translatable("demo.neroagriculture.guide.2"),
                Component.translatable("demo.neroagriculture.guide.3"),
                Component.translatable("demo.neroagriculture.guide.4"));
    }

    @Override
    public void build(DemoBuildContext ctx) {
        greenhouse(ctx);
        cropTower(ctx);
        genetics(ctx);
        oreFarm(ctx);
        fragments(ctx);
        KitchenExhibit.kitchen(ctx.level(), ctx.at(31, 0, 2), (pos, state) -> ctx.set(pos, state));
        sign(ctx, "kitchen", 37, 6, 6);
        KitchenExhibit.restaurant(ctx.level(), ctx.at(31, 0, 15), (pos, state) -> ctx.set(pos, state));
        sign(ctx, "restaurant", 37, 6, 15);
    }

    // A gabled glass house, sealed and powered, full of ripe food and alien crops. The door counts as shell, open or
    // shut, so the climate holds while visitors walk in.
    private static void greenhouse(DemoBuildContext ctx) {
        BlockState frame = ModBlocks.GREENHOUSE_FRAME.get().defaultBlockState();
        BlockState glass = ModBlocks.GREENHOUSE_GLASS.get().defaultBlockState();
        floor(ctx, 2, 1, 14, 10);
        for (int x = 3; x <= 13; x++) {
            boolean end = x == 3 || x == 13;
            boolean rib = end || x == 8;
            for (int z = 2; z <= 9; z++) {
                int roof = Math.min(6, 4 + Math.min(z - 2, 9 - z));
                boolean side = z == 2 || z == 9;
                for (int y = 1; y <= roof; y++) {
                    if (!end && !side && y != roof) {
                        continue;
                    }
                    boolean post = side && (rib || y == 4) || y == roof && rib;
                    ctx.set(ctx.at(x, y, z), post ? frame : glass);
                }
            }
        }
        BlockPos controller = ctx.at(9, 1, 9);
        powered(ctx, controller, ModBlocks.GREENHOUSE_CONTROLLER.get());
        AgricultureGallery.fillNutrient(ctx.level(), controller);
        BlockState door = ModBlocks.GREENHOUSE_DOOR.get().defaultBlockState()
                .setValue(DoorBlock.FACING, Direction.SOUTH);
        ctx.set(ctx.at(8, 1, 9), door.setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER));
        ctx.set(ctx.at(8, 2, 9), door.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER));
        for (int i = 0; i < GREENHOUSE_PLANTS.size(); i++) {
            // The back row stands one step up, so both rows show from the door.
            ctx.set(ctx.at(4 + i, 1, 3), frame);
            species(ctx, ctx.at(4 + i, 2, 3), GREENHOUSE_PLANTS.get(i));
            species(ctx, ctx.at(4 + i, 1, 4), GREENHOUSE_PLANTS.get((i + 4) % GREENHOUSE_PLANTS.size()));
        }
        species(ctx, ctx.at(4, 1, 8), new Plant("food/earth_algae", FragmentTier.TERRITE));
        species(ctx, ctx.at(5, 1, 8), new Plant("food/earth_sunfruit", FragmentTier.TERRITE));
        species(ctx, ctx.at(11, 1, 8), new Plant("food/cindara_magmagourd", FragmentTier.ORBITE));
        species(ctx, ctx.at(12, 1, 8), new Plant("food/greenxertz_oxyvine", FragmentTier.FORGITE));
        sign(ctx, "greenhouse", 8, 5, 10);
    }

    // Seven ores in four rows, sown at every stage from sprout to nearly ripe. The beds sow and reap for themselves
    // and the Harvester in the middle works the same 7 x 7 area, outlined in light.
    private static void oreFarm(DemoBuildContext ctx) {
        floor(ctx, 4, 14, 12, 22);
        for (int row = 0; row < 4; row++) {
            for (int column = 0; column < FARM_ORES.size(); column++) {
                Identifier ore = Identifier.parse(FARM_ORES.get(column));
                oreBed(ctx, ctx.at(5 + column, 1, 15 + row * 2), ore,
                        column == 0 ? FragmentTier.TERRITE : FragmentTier.FORGITE,
                        (column + row * 3) % ResourceCropBlock.MAX_AGE);
            }
        }
        BlockPos harvester = ctx.at(8, 1, 18);
        powered(ctx, harvester, ModBlocks.HARVESTER.get());
        if (ctx.level().getBlockEntity(harvester) instanceof AreaMachineBlockEntity machine) {
            machine.toggleShowArea();
        }
        sign(ctx, "farm", 8, 5, 15);
    }

    // The bench side of the mod: coal broken down into fragments, fragments pressed up a tier, both fed without end
    // by Core's Creative Item Store, then the Research Bench and Seed Synthesizer loaded and waiting for a player.
    private static void fragments(DemoBuildContext ctx) {
        floor(ctx, 15, 14, 27, 18);
        line(ctx, 16, ModBlocks.FRAGMENT_EXTRACTOR.get(), new ItemStack(Items.COAL));
        line(ctx, 20, ModBlocks.FRAGMENT_INFUSER.get(), new ItemStack(ModItems.TERRITE_FRAGMENT.get()));
        ctx.set(ctx.at(24, 1, 16), ModBlocks.TERRITE_FRAGMENT_BLOCK.get().defaultBlockState());
        ctx.set(ctx.at(24, 2, 16), ModBlocks.SEED_RESEARCH_BENCH.get().defaultBlockState());
        stock(ctx, ctx.at(24, 2, 16), 0, new ItemStack(Items.COAL, 64));
        BlockPos synthesizer = ctx.at(26, 2, 16);
        ctx.set(ctx.at(26, 1, 16), ModBlocks.FORGITE_FRAGMENT_BLOCK.get().defaultBlockState());
        backPowered(ctx, synthesizer, ModBlocks.SEED_SYNTHESIZER.get(), Direction.SOUTH);
        stock(ctx, synthesizer, 0, new ItemStack(Items.COAL, 64));
        stock(ctx, synthesizer, 1, new ItemStack(ModItems.TERRITE_FRAGMENT.get(), 64));
        stock(ctx, synthesizer, 2, new ItemStack(ModItems.PROSPORA_SEED.get(), 64));
        sign(ctx, "fragments", 18, 5, 15);
        sign(ctx, "seeds", 25, 4, 15);
    }

    // A tower eight frames high. The Bioreactor beside it turns biomass into nutrient and pushes it across; what the
    // tower grows drains into the barrel below it.
    private static void cropTower(DemoBuildContext ctx) {
        floor(ctx, 16, 5, 20, 9);
        BlockPos tower = ctx.at(19, 2, 7);
        backPowered(ctx, tower, ModBlocks.CROP_TOWER_CONTROLLER.get(), Direction.NORTH);
        for (int y = 3; y <= 10; y++) {
            ctx.set(ctx.at(19, y, 7), ModBlocks.CROP_TOWER_FRAME.get().defaultBlockState());
        }
        AgricultureGallery.fillNutrient(ctx.level(), tower);
        stock(ctx, tower, 0, seeds("c:coal", FragmentTier.TERRITE, 10));
        stock(ctx, tower, 1, seeds("c:copper", FragmentTier.FORGITE, 10));
        stock(ctx, tower, 2, seeds("c:gold", FragmentTier.FORGITE, 16));

        ctx.set(tower.east().below(), ModBlocks.GREENHOUSE_FRAME.get().defaultBlockState());
        output(ctx, tower, Direction.SOUTH, Direction.EAST);

        BlockPos bioreactor = tower.west();
        backPowered(ctx, bioreactor, ModBlocks.OXYGEN_PLANT.get(), Direction.NORTH);
        feed(ctx, bioreactor, Direction.WEST, new ItemStack(ModItems.BIOMASS.get()));
        output(ctx, bioreactor, Direction.SOUTH, Direction.UP);
        sign(ctx, "tower", 18, 5, 9);
    }

    // Two endless seed lines spliced into one better seed, and beside them ripe Sunfruit and Glowcap, a
    // breeding match, dropping Hybrid Gloomvine seeds under a Pollination Beacon.
    private static void genetics(DemoBuildContext ctx) {
        floor(ctx, 22, 5, 29, 9);
        BlockPos station = ctx.at(24, 2, 7);
        backPowered(ctx, station, ModBlocks.GENETICS_STATION.get(), Direction.NORTH);
        ItemStack yielding = bred(new Genetics(5, 0, 1, 0, 0));
        ItemStack quick = bred(new Genetics(1, 5, 0, 0, 0));
        stock(ctx, station, GeneticsStationBlockEntity.INPUT_A, yielding);
        stock(ctx, station, GeneticsStationBlockEntity.INPUT_B, quick);
        feed(ctx, station, Direction.WEST, yielding);
        feed(ctx, station, Direction.EAST, quick);
        output(ctx, station, Direction.SOUTH, Direction.UP);

        species(ctx, ctx.at(27, 1, 8), new Plant("food/earth_sunfruit", FragmentTier.TERRITE));
        species(ctx, ctx.at(28, 1, 8), new Plant("food/glacira_glowcap", FragmentTier.COLONITE));
        species(ctx, ctx.at(29, 1, 8), new Plant("food/earth_sunfruit", FragmentTier.TERRITE));
        ctx.set(ctx.at(28, 1, 6), ModBlocks.GREENHOUSE_FRAME.get().defaultBlockState());
        backPowered(ctx, ctx.at(28, 2, 6), ModBlocks.POLLINATION_BEACON.get(), Direction.NORTH);
        sign(ctx, "genetics", 26, 5, 9);
    }

    // --- building blocks ----------------------------------------------------------------------------------------

    // One fragment machine at eye level: fed from one side, powered from behind, emptied into the barrel below it.
    private static void line(DemoBuildContext ctx, int x, Block machine, ItemStack input) {
        BlockPos pos = ctx.at(x + 1, 2, 16);
        backPowered(ctx, pos, machine, Direction.SOUTH);
        feed(ctx, pos, Direction.WEST, input);
        ctx.set(pos.east().below(), ModBlocks.GREENHOUSE_FRAME.get().defaultBlockState());
        output(ctx, pos, Direction.NORTH, Direction.EAST);
    }

    // The machine ejects into a barrel below it and, once that is full, into Core's Trash Can on the spill side, so an
    // endless supply never jams it. Machines eject downwards first, so the barrel fills before anything is thrown away.
    private static void output(DemoBuildContext ctx, BlockPos machine, Direction front, Direction spill) {
        ctx.set(machine.below(), Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, front));
        ctx.set(machine.relative(spill), za.co.neroland.nerolandcore.registry.ModBlocks.TRASH_CAN.get()
                .defaultBlockState());
        if (ctx.level().getBlockEntity(machine) instanceof SideConfigured configured
                && configured.sideConfig() != null) {
            configured.sideConfig().setModeAbsolute(Channel.ITEM, spill, SideMode.OUTPUT);
            configured.sideConfig().setAutoEject(Channel.ITEM, true);
        }
    }

    // An endless Core Creative Item Store over a hopper that points into the machine, on a frame post.
    private static void feed(DemoBuildContext ctx, BlockPos machine, Direction side, ItemStack input) {
        BlockPos pos = machine.relative(side);
        ctx.set(pos.below(), ModBlocks.GREENHOUSE_FRAME.get().defaultBlockState());
        hopper(ctx, pos, side.getOpposite());
        ctx.set(pos.above(), za.co.neroland.nerolandcore.registry.ModBlocks.CREATIVE_ITEM_STORE.get()
                .defaultBlockState());
        if (ctx.level().getBlockEntity(pos.above()) instanceof CreativeItemStoreBlockEntity store) {
            store.setSource(input);
        }
    }

    // A machine with Core's Creative Battery sunk into the floor below it.
    private static void powered(DemoBuildContext ctx, BlockPos pos, Block machine) {
        battery(ctx, pos.below());
        ctx.set(pos, machine.defaultBlockState());
        AgricultureGallery.charge(ctx.level(), pos);
    }

    // A raised machine with the battery behind it, away from the path.
    private static void backPowered(DemoBuildContext ctx, BlockPos pos, Block machine, Direction back) {
        ctx.set(pos.relative(back).below(), ModBlocks.GREENHOUSE_FRAME.get().defaultBlockState());
        battery(ctx, pos.relative(back));
        ctx.set(pos, machine.defaultBlockState());
        AgricultureGallery.charge(ctx.level(), pos);
    }

    private static void battery(DemoBuildContext ctx, BlockPos pos) {
        ctx.set(pos, za.co.neroland.nerolandcore.registry.ModBlocks.CREATIVE_BATTERY.get().defaultBlockState());
    }

    private static void hopper(DemoBuildContext ctx, BlockPos pos, Direction facing) {
        ctx.set(pos, Blocks.HOPPER.defaultBlockState().setValue(HopperBlock.FACING, facing));
    }

    private static void stock(DemoBuildContext ctx, BlockPos pos, int slot, ItemStack stack) {
        if (ctx.level().getBlockEntity(pos) instanceof Container container) {
            container.setItem(slot, stack);
        }
    }

    private static ItemStack seeds(String material, FragmentTier tier, int count) {
        return AgricultureGallery.resourceSeed(Identifier.parse(material), tier).copyWithCount(count);
    }

    private static ItemStack bred(Genetics genetics) {
        ItemStack seeds = seeds("c:iron", FragmentTier.FORGITE, 64);
        ModDataComponents.GENETICS.set(seeds, genetics);
        return seeds;
    }

    private static void oreBed(DemoBuildContext ctx, BlockPos pos, Identifier ore, FragmentTier tier, int age) {
        powered(ctx, pos, bed(tier));
        AgricultureGallery.fillNutrient(ctx.level(), pos);
        stock(ctx, pos, GrowBedBlockEntity.SEED_SLOT, AgricultureGallery.resourceSeed(ore, tier).copyWithCount(64));
        ctx.set(pos.above(), ModBlocks.RESOURCE_CROP.get().defaultBlockState().setValue(ResourceCropBlock.AGE, age)
                .setValue(ResourceCropBlock.VISUAL, CropVisuals.resolve(ctx.level(), ore)));
        if (ctx.level().getBlockEntity(pos.above()) instanceof ResourceCropBlockEntity crop) {
            crop.setVariant(new CropVariantState(CropVariantState.CURRENT_FORMAT, ore, tier, 0));
        }
    }

    // A ripe food or alien crop on a bed of its own tier. Ripe crops use nothing; the bed is filled so that a
    // harvested one grows back.
    private static void species(DemoBuildContext ctx, BlockPos pos, Plant plant) {
        ctx.set(pos, bed(plant.tier()).defaultBlockState());
        AgricultureGallery.charge(ctx.level(), pos);
        AgricultureGallery.fillNutrient(ctx.level(), pos);
        Block crop = plant.species().startsWith("alien/") ? ModBlocks.ALIEN_CROP.get()
                : ModBlocks.ENGINEERED_FOOD_CROP.get();
        ctx.set(pos.above(), crop.defaultBlockState().setValue(SpeciesCropBlock.AGE, SpeciesCropBlock.MAX_AGE));
        if (ctx.level().getBlockEntity(pos.above()) instanceof SpeciesCropBlockEntity entity) {
            entity.setSpecies(Identifier.fromNamespaceAndPath(NeroAgricultureCommon.MOD_ID, plant.species()), 0);
        }
    }

    private static Block bed(FragmentTier tier) {
        return switch (tier) {
            case TERRITE -> ModBlocks.TERRITE_GROW_BED.get();
            case FORGITE -> ModBlocks.FORGITE_GROW_BED.get();
            case ORBITE -> ModBlocks.ORBITE_GROW_BED.get();
            case COLONITE -> ModBlocks.COLONITE_GROW_BED.get();
            case VOIDITE -> ModBlocks.VOIDITE_GROW_BED.get();
        };
    }

    // Greenhouse Frame under a stop, so each one reads as its own bay.
    private static void floor(DemoBuildContext ctx, int x0, int z0, int x1, int z1) {
        for (int x = x0; x <= x1; x++) {
            for (int z = z0; z <= z1; z++) {
                ctx.set(ctx.at(x, 0, z), ModBlocks.GREENHOUSE_FRAME.get().defaultBlockState());
            }
        }
    }

    private static void sign(DemoBuildContext ctx, String stop, int x, int y, int z) {
        ctx.guide(ctx.at(x, y, z), List.of(Component.translatable("demo.neroagriculture." + stop + ".title"),
                Component.translatable("demo.neroagriculture." + stop + ".try")));
    }
}
//?}
