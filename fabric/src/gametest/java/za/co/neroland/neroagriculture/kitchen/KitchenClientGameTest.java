package za.co.neroland.neroagriculture.kitchen;

import java.util.function.Predicate;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.gui.screens.worldselection.WorldCreationUiState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import za.co.neroland.neroagriculture.NeroAgricultureCommon;
import za.co.neroland.neroagriculture.registry.ModItems;

/**
 * Plays a kitchen and a restaurant in the real game and fails when a dish, a guest's payment or an effect goes missing.
 * Opt-in: {@code ./gradlew :fabric:26.4.1:checkKitchen}.
 */
@SuppressWarnings("UnstableApiUsage")
public final class KitchenClientGameTest implements FabricClientGameTest {
    private static final String LOG = "[kitchen-check] ";
    private static final BlockPos STOVE = new BlockPos(2, 201, 4);
    private static final BlockPos PANTRY = STOVE.east();
    private static final BlockPos COUNTER = new BlockPos(-4, 201, 4);
    private static final BlockPos FEAST = new BlockPos(0, 201, 2);
    private static final Identifier STEW = Identifier.fromNamespaceAndPath(NeroAgricultureCommon.MOD_ID, "field_stew");

    /** What a check looks at: the overworld and the one player in it. */
    private record Scene(ServerLevel level, ServerPlayer player) {
        ItemStack in(BlockPos pos, int slot) {
            return level.getBlockEntity(pos) instanceof Container box ? box.getItem(slot) : ItemStack.EMPTY;
        }

        void put(BlockPos pos, int slot, ItemStack stack) {
            ((Container) level.getBlockEntity(pos)).setItem(slot, stack);
        }
    }

    @Override
    public void runTest(ClientGameTestContext context) {
        if (!Boolean.getBoolean("neroland.kitchen.check")) {
            return; // another client game test run of this source set
        }
        try (TestSingleplayerContext world = context.worldBuilder()
                .adjustSettings(settings -> {
                    settings.setGameMode(WorldCreationUiState.SelectedGameMode.SURVIVAL);
                    settings.setAllowCommands(true);
                })
                .create()) {
            world.getConnection().waitForChunksRender();
            for (String command : new String[] {"time set noon", "gamerule spawn_mobs false", "gamerule random_tick_speed 0",
                    "fill -12 200 -12 12 200 12 stone", "fill -12 201 -12 12 206 12 air", "tp @a 0.5 201 0.5",
                    "setblock 2 200 4 nerolandcore:creative_battery", "setblock 2 201 4 neroagriculture:galley_stove",
                    "setblock 3 201 4 neroagriculture:pantry", "setblock 4 201 4 neroagriculture:prep_counter",
                    "setblock -4 201 4 neroagriculture:serving_counter", "setblock 0 201 2 neroagriculture:crew_feast"}) {
                world.getServer().runCommand(command);
            }
            context.waitTicks(40);
            stove(context, world);
            eating(context, world);
            counter(context, world);
            System.out.println(LOG + "finished");
        }
    }

    private static void stove(ClientGameTestContext context, TestSingleplayerContext world) {
        // Nobody picks a dish: the right ingredients alone are enough, and the book in the stove learns it.
        act(world, scene -> {
            scene.put(STOVE, 0, new ItemStack(Items.POTATO, 2));
            scene.put(STOVE, 1, new ItemStack(Items.CARROT));
            scene.put(STOVE, 2, new ItemStack(Items.BEETROOT));
            scene.put(STOVE, GalleyStoveBlockEntity.BOOK, new ItemStack(ModItems.COOKBOOK.get()));
        });
        await(context, world, "a stew nobody asked for", scene -> scene.in(STOVE, GalleyStoveBlockEntity.OUTPUT)
                .is(ModItems.MEALS.get(Meal.FIELD_STEW).get()));
        check(world, "the ingredients are used up", scene -> scene.in(STOVE, 0).isEmpty() && scene.in(STOVE, 1).isEmpty()
                && scene.in(STOVE, 2).isEmpty());
        check(world, "one batch is four bowls", scene -> scene.in(STOVE, GalleyStoveBlockEntity.OUTPUT).getCount() == 4);
        check(world, "the book learnt it", scene -> CookbookItem.known(scene.in(STOVE, GalleyStoveBlockEntity.BOOK)).knows(STEW));

        // The same dish picked on the screen, cooked from the pantry and packed.
        act(world, scene -> {
            scene.put(STOVE, GalleyStoveBlockEntity.OUTPUT, ItemStack.EMPTY);
            scene.put(STOVE, GalleyStoveBlockEntity.WRAPS, new ItemStack(ModItems.RATION_WRAP.get(), 5));
            scene.put(PANTRY, 0, new ItemStack(Items.POTATO, 2));
            scene.put(PANTRY, 1, new ItemStack(Items.CARROT));
            scene.put(PANTRY, 2, new ItemStack(Items.BEETROOT));
        });
        context.waitTicks(40);
        check(world, "a pantry waits for an order", scene -> scene.in(PANTRY, 0).getCount() == 2);
        open(context, STOVE);
        context.runOnClient(mc -> {
            int index = java.util.List.copyOf(MealCatalog.current().keySet()).indexOf(STEW);
            mc.gameMode.handleInventoryButtonClick(mc.player.containerMenu.containerId, (byte) (index + 1));
        });
        await(context, world, "a packed stew from the pantry", scene -> scene.in(STOVE, GalleyStoveBlockEntity.OUTPUT)
                .is(ModItems.PACKED_MEALS.get(Meal.FIELD_STEW).get()));
        check(world, "a wrap for every bowl", scene -> scene.in(STOVE, GalleyStoveBlockEntity.WRAPS).getCount() == 1);
        check(world, "the pantry gave its goods", scene -> scene.in(PANTRY, 0).isEmpty() && scene.in(PANTRY, 2).isEmpty());
        close(context);
    }

    private static void eating(ClientGameTestContext context, TestSingleplayerContext world) {
        act(world, scene -> {
            scene.player().getFoodData().setFoodLevel(6);
            scene.player().setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.MEALS.get(Meal.FIELD_STEW).get()));
        });
        context.waitTicks(5);
        context.getInput().holdKeyFor(options -> options.keyUse, 60);
        check(world, "the stew is eaten", scene -> scene.player().getMainHandItem().isEmpty());
        check(world, "it feeds", scene -> scene.player().getFoodData().getFoodLevel() > 6);
        check(world, "it has its effect", scene -> !scene.player().getActiveEffects().isEmpty());

        for (int servings = CrewFeastBlock.MOST; servings > 0; servings--) {
            int left = servings;
            check(world, "the feast has " + left + " servings", scene -> scene.level().getBlockState(FEAST)
                    .getValue(CrewFeastBlock.SERVINGS) == left);
            act(world, scene -> scene.player().getFoodData().setFoodLevel(6));
            context.waitTicks(3);
            use(context, FEAST);
        }
        check(world, "an eaten feast is gone", scene -> scene.level().getBlockState(FEAST).isAir());
    }

    private static void counter(ClientGameTestContext context, TestSingleplayerContext world) {
        act(world, scene -> {
            ServingCounterBlockEntity counter = (ServingCounterBlockEntity) scene.level().getBlockEntity(COUNTER);
            counter.setOwner(new java.util.UUID(7L, 7L));
            int slot = 0;
            for (Meal meal : new Meal[] {Meal.FIELD_STEW, Meal.HARVEST_PIE}) {
                counter.setItem(slot++, new ItemStack(ModItems.MEALS.get(meal).get(), 8));
            }
        });
        open(context, COUNTER);
        context.runOnClient(mc -> mc.gameMode.handleInventoryButtonClick(mc.player.containerMenu.containerId,
                ServingCounterMenu.BUY));
        context.waitTicks(5);
        check(world, "a guest without credits still gets a dish", scene -> scene.in(COUNTER, 0).getCount() == 7
                && scene.player().getInventory().countItem(ModItems.MEALS.get(Meal.FIELD_STEW).get()) == 1);
        // Shift-clicking the same meal must not hand it to the shop, though a matching stack stands there.
        context.runOnClient(mc -> {
            var menu = mc.player.containerMenu;
            for (int i = ServingCounterBlockEntity.SIZE; i < menu.slots.size(); i++) {
                if (!menu.getSlot(i).hasItem()) continue;
                mc.gameMode.handleContainerInput(menu.containerId, i, 0,
                        net.minecraft.world.inventory.ContainerInput.QUICK_MOVE, mc.player);
            }
        });
        context.waitTicks(5);
        check(world, "a guest keeps what they shift-click", scene -> scene.in(COUNTER, 0).getCount() == 7
                && scene.player().getInventory().countItem(ModItems.MEALS.get(Meal.FIELD_STEW).get()) == 1);
        close(context);
        world.getServer().runCommand("summon minecraft:villager -4.5 201 -3.5");
        await(context, world, "a villager who pays", scene -> scene.in(COUNTER, ServingCounterBlockEntity.DISHES)
                .is(Items.EMERALD));
        check(world, "the villager ate one dish", scene -> scene.in(COUNTER, 0).getCount()
                + scene.in(COUNTER, 1).getCount() == 14);
        context.waitTicks(240);
        check(world, "and only one a day", scene -> scene.in(COUNTER, 0).getCount() + scene.in(COUNTER, 1).getCount() == 14);
    }

    private static void open(ClientGameTestContext context, BlockPos pos) {
        use(context, pos);
        context.waitFor(mc -> mc.gui.screen() != null, 40);
        context.waitTicks(5);
    }

    private static void use(ClientGameTestContext context, BlockPos pos) {
        context.runOnClient(mc -> mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false)));
        context.waitTicks(3);
    }

    private static void close(ClientGameTestContext context) {
        context.runOnClient(mc -> mc.player.closeContainer());
        context.waitTicks(3);
    }

    private static void act(TestSingleplayerContext world, java.util.function.Consumer<Scene> action) {
        world.getServer().runOnServer(server -> action.accept(
                new Scene(server.overworld(), server.getPlayerList().getPlayers().get(0))));
    }

    private static boolean holds(TestSingleplayerContext world, Predicate<Scene> test) {
        return world.getServer().computeOnServer(server -> test.test(
                new Scene(server.overworld(), server.getPlayerList().getPlayers().get(0))));
    }

    private static void check(TestSingleplayerContext world, String what, Predicate<Scene> test) {
        if (!holds(world, test)) throw new AssertionError(LOG + "failed: " + what);
        System.out.println(LOG + "ok: " + what);
    }

    private static void await(ClientGameTestContext context, TestSingleplayerContext world, String what,
            Predicate<Scene> test) {
        for (int i = 0; i < 60 && !holds(world, test); i++) context.waitTicks(10);
        check(world, what, test);
    }
}
