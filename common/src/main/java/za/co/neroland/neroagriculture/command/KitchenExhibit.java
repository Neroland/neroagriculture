package za.co.neroland.neroagriculture.command;

import java.util.List;
import java.util.function.BiConsumer;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HopperBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.SlabType;

import za.co.neroland.neroagriculture.NeroAgricultureCommon;
import za.co.neroland.neroagriculture.kitchen.CookbookItem;
import za.co.neroland.neroagriculture.kitchen.CrewFeastBlock;
import za.co.neroland.neroagriculture.kitchen.GalleyStoveBlockEntity;
import za.co.neroland.neroagriculture.kitchen.KnownMeals;
import za.co.neroland.neroagriculture.kitchen.Meal;
import za.co.neroland.neroagriculture.kitchen.MealCatalog;
import za.co.neroland.neroagriculture.kitchen.ServingCounterBlockEntity;
import za.co.neroland.neroagriculture.registry.ModBlocks;
import za.co.neroland.neroagriculture.registry.ModItems;

/** A working kitchen and a small restaurant, for the gallery and the demo world. Nothing in them has an owner. */
public final class KitchenExhibit {
    public static final int WIDTH = 13;
    public static final int DEPTH = 8;

    private KitchenExhibit() { }

    /**
     * A galley that looks south and is open on that side: two stoves cooking from the pantries beside them.
     * {@code corner} is its north-west floor block; every block goes through {@code place}.
     */
    public static void kitchen(ServerLevel level, BlockPos corner, BiConsumer<BlockPos, BlockState> place) {
        BlockState wall = Blocks.SMOOTH_QUARTZ.defaultBlockState();
        for (int x = 0; x < WIDTH; x++) {
            for (int z = 0; z < DEPTH; z++) {
                boolean light = (x + z) % 2 == 0;
                place.accept(corner.offset(x, 0, z),
                        (light ? Blocks.POLISHED_DIORITE : Blocks.POLISHED_ANDESITE).defaultBlockState());
            }
            for (int y = 1; y <= 4; y++) {
                boolean window = y == 3 && x % 4 != 0;
                place.accept(corner.offset(x, y, 0), window ? ModBlocks.GREENHOUSE_GLASS.get().defaultBlockState() : wall);
            }
            place.accept(corner.offset(x, 4, 1), x % 4 == 2 ? Blocks.SEA_LANTERN.defaultBlockState() : wall);
        }
        for (int side : new int[] {0, WIDTH - 1}) {
            for (int z = 1; z < 5; z++) {
                for (int y = 1; y <= (z == 1 ? 4 : 1); y++) place.accept(corner.offset(side, y, z), wall);
            }
        }
        row(level, corner.offset(1, 1, 1), place, dish("field_stew"), false);
        row(level, corner.offset(7, 1, 1), place, dish("harvest_pie"), true);
        BlockState island = facing(ModBlocks.PREP_COUNTER.get(), Direction.SOUTH);
        for (int x = 4; x <= 8; x++) {
            place.accept(corner.offset(x, 1, 4), x % 2 == 0 ? island : Blocks.QUARTZ_BLOCK.defaultBlockState());
        }
        place.accept(corner.offset(5, 2, 4), Blocks.POTTED_FERN.defaultBlockState());
        place.accept(corner.offset(7, 2, 4), feast(5));
    }

    /** Pantry, stove and two worktops side by side, with whatever the stove cooks going into the Trash Can behind it. */
    private static void row(ServerLevel level, BlockPos start, BiConsumer<BlockPos, BlockState> place, Identifier dish,
            boolean packed) {
        BlockPos stove = start.east(2);
        place.accept(start, facing(ModBlocks.PANTRY.get(), Direction.SOUTH));
        place.accept(start.east(), facing(ModBlocks.PREP_COUNTER.get(), Direction.SOUTH));
        place.accept(start.east(3), facing(ModBlocks.PREP_COUNTER.get(), Direction.SOUTH));
        place.accept(start.east(4), facing(ModBlocks.PANTRY.get(), Direction.SOUTH));
        place.accept(stove.north(), za.co.neroland.nerolandcore.registry.ModBlocks.CREATIVE_BATTERY.get()
                .defaultBlockState());
        place.accept(stove.below().north(), za.co.neroland.nerolandcore.registry.ModBlocks.TRASH_CAN.get()
                .defaultBlockState());
        place.accept(stove.below(), Blocks.HOPPER.defaultBlockState().setValue(HopperBlock.FACING, Direction.NORTH));
        place.accept(stove, facing(ModBlocks.GALLEY_STOVE.get(), Direction.SOUTH));
        List<Item> goods = packed ? List.of(Items.WHEAT, Items.PUMPKIN, Items.EGG)
                : List.of(Items.POTATO, Items.CARROT, Items.BEETROOT);
        for (BlockPos pantry : new BlockPos[] {start, start.east(4)}) {
            if (!(level.getBlockEntity(pantry) instanceof Container shelves)) continue;
            for (int slot = 0; slot < shelves.getContainerSize(); slot++) {
                Item item = goods.get(slot % goods.size());
                shelves.setItem(slot, new ItemStack(item, new ItemStack(item).getMaxStackSize()));
            }
        }
        AgricultureGallery.charge(level, stove);
        if (!(level.getBlockEntity(stove) instanceof GalleyStoveBlockEntity cooker)) return;
        KnownMeals known = KnownMeals.EMPTY;
        for (Identifier meal : MealCatalog.forServer(level.getServer()).keySet()) known = known.with(meal);
        ItemStack book = new ItemStack(ModItems.COOKBOOK.get());
        CookbookItem.teach(book, known);
        cooker.setItem(GalleyStoveBlockEntity.BOOK, book);
        if (packed) cooker.setItem(GalleyStoveBlockEntity.WRAPS, new ItemStack(ModItems.RATION_WRAP.get(), 64));
        cooker.pick(dish);
    }

    /**
     * A little restaurant that looks north: Serving Counters under an awning and tables laid with Crew Feasts.
     * {@code corner} is its north-west floor block.
     */
    public static void restaurant(ServerLevel level, BlockPos corner, BiConsumer<BlockPos, BlockState> place) {
        for (int x = 0; x < WIDTH; x++) {
            for (int z = 0; z < DEPTH; z++) {
                boolean edge = x == 0 || x == WIDTH - 1 || z == 0 || z == DEPTH - 1;
                place.accept(corner.offset(x, 0, z),
                        (edge ? Blocks.STRIPPED_SPRUCE_WOOD : Blocks.SPRUCE_PLANKS).defaultBlockState());
            }
        }
        Meal[] menu = Meal.values();
        for (int x = 1; x < WIDTH - 1; x++) {
            boolean post = x == 1 || x == WIDTH - 2;
            BlockPos spot = corner.offset(x, 1, 5);
            if (post) {
                place.accept(spot, Blocks.QUARTZ_PILLAR.defaultBlockState());
                place.accept(spot.above(), Blocks.QUARTZ_PILLAR.defaultBlockState());
                place.accept(spot.above(2), Blocks.QUARTZ_PILLAR.defaultBlockState());
            } else if (x % 2 == 0) {
                place.accept(spot, facing(ModBlocks.SERVING_COUNTER.get(), Direction.NORTH));
                if (level.getBlockEntity(spot) instanceof ServingCounterBlockEntity counter) {
                    counter.setExhibit();
                    for (int slot = 0; slot < 3; slot++) {
                        Meal meal = menu[((x / 2 - 1) * 3 + slot) % menu.length];
                        counter.setItem(slot, new ItemStack(ModItems.MEALS.get(meal).get(), 16));
                        counter.setItem(slot + 3, new ItemStack(ModItems.PACKED_MEALS.get(meal).get(), 16));
                    }
                }
            } else {
                place.accept(spot, Blocks.QUARTZ_BLOCK.defaultBlockState());
            }
            BlockState cloth = awning(x % 2 == 0);
            place.accept(corner.offset(x, 4, 5), cloth);
            place.accept(corner.offset(x, 4, 6), cloth);
            for (int y = 1; y <= 3; y++) {
                boolean lamp = y == 3 && x % 4 == 2;
                place.accept(corner.offset(x, y, 7), (lamp ? Blocks.SEA_LANTERN : y == 1 ? Blocks.STRIPPED_SPRUCE_WOOD
                        : Blocks.SMOOTH_QUARTZ).defaultBlockState());
            }
            place.accept(corner.offset(x, 4, 7), cloth);
        }
        table(corner.offset(2, 1, 2), place, 8, 6);
        table(corner.offset(8, 1, 2), place, 3, 7);
    }

    /** Three blocks of table with a feast at each end, a lantern between them and a seat at either side. */
    private static void table(BlockPos start, BiConsumer<BlockPos, BlockState> place, int first, int second) {
        for (int x = 0; x < 3; x++) {
            place.accept(start.east(x), Blocks.SPRUCE_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.TOP));
        }
        place.accept(start.above(), feast(first));
        place.accept(start.east().above(), Blocks.LANTERN.defaultBlockState());
        place.accept(start.east(2).above(), feast(second));
        BlockState seat = Blocks.SPRUCE_STAIRS.defaultBlockState();
        for (int x = 0; x < 3; x += 2) {
            place.accept(start.east(x).north(), seat.setValue(StairBlock.FACING, Direction.NORTH));
            place.accept(start.east(x).south(), seat.setValue(StairBlock.FACING, Direction.SOUTH));
        }
    }

    private static BlockState awning(boolean lime) {
        //? if >=26.2 {
        return (lime ? Blocks.WOOL.lime() : Blocks.WOOL.white()).defaultBlockState();
        //?} else {
        /*return (lime ? Blocks.LIME_WOOL : Blocks.WHITE_WOOL).defaultBlockState();
        *///?}
    }

    private static BlockState feast(int servings) {
        return ModBlocks.CREW_FEAST.get().defaultBlockState().setValue(CrewFeastBlock.SERVINGS, servings);
    }

    private static BlockState facing(Block block, Direction side) {
        return block.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, side);
    }

    private static Identifier dish(String name) {
        return Identifier.fromNamespaceAndPath(NeroAgricultureCommon.MOD_ID, name);
    }
}
