package za.co.neroland.neroagriculture.kitchen;

import java.util.function.Consumer;

import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetActionBarTextPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
//? if >=1.21.5 {
import net.minecraft.world.item.component.TooltipDisplay;
//?}
import net.minecraft.world.level.Level;

import org.jetbrains.annotations.Nullable;

import za.co.neroland.neroagriculture.progression.AgricultureMilestones;
import za.co.neroland.neroagriculture.registry.ModDataComponents;
import za.co.neroland.neroagriculture.registry.ModItems;

/**
 * The book of dishes a kitchen has cooked. What it knows is written on the book itself, never kept for a player, so a
 * book can be lent, copied into another and handed on.
 */
public final class CookbookItem extends Item {
    /** Opens the book on the reader's own screen; set by the client. */
    @Nullable private static Consumer<ItemStack> opener;

    public CookbookItem(Properties properties) { super(properties); }

    public static void setOpener(Consumer<ItemStack> screen) { opener = screen; }

    public static KnownMeals known(ItemStack book) {
        return ModDataComponents.KNOWN_MEALS.getOrDefault(book, KnownMeals.EMPTY);
    }

    /** Writes dishes into a book; true when any of them was new to it. */
    public static boolean teach(ItemStack book, KnownMeals dishes) {
        KnownMeals before = known(book);
        KnownMeals after = before.merge(dishes);
        if (after.equals(before)) return false;
        ModDataComponents.KNOWN_MEALS.set(book, after);
        return true;
    }

    @Override
    //? if >=1.21.2 {
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
    //?} else {
    /*public net.minecraft.world.InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
    *///?}
        ItemStack book = player.getItemInHand(hand);
        ItemStack other = player.getItemInHand(hand == InteractionHand.MAIN_HAND
                ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND);
        if (player.isShiftKeyDown() && other.is(ModItems.COOKBOOK.get())) {
            if (player instanceof ServerPlayer reader) copyBoth(reader, book, other);
        } else if (level.isClientSide()) {
            if (opener != null) opener.accept(book);
        } else if (player instanceof ServerPlayer reader) {
            checkHeadChef(reader, book);
        }
        //? if >=1.21.2 {
        return InteractionResult.SUCCESS;
        //?} else {
        /*return net.minecraft.world.InteractionResultHolder.sidedSuccess(book, level.isClientSide());
        *///?}
    }

    private static void copyBoth(ServerPlayer player, ItemStack book, ItemStack other) {
        boolean changed = teach(book, known(other)) | teach(other, known(book));
        say(player, Component.translatable(changed ? "message.neroagriculture.cookbook.copied"
                : "message.neroagriculture.cookbook.same"));
        checkHeadChef(player, book);
    }

    /** The first Cookbook the player carries that misses one of these dishes. */
    static ItemStack carriedWithout(Player player, KnownMeals dishes) {
        for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
            ItemStack stack = player.getInventory().getItem(slot);
            if (stack.is(ModItems.COOKBOOK.get()) && !known(stack).merge(dishes).equals(known(stack))) return stack;
        }
        return ItemStack.EMPTY;
    }

    public static void checkHeadChef(ServerPlayer player, ItemStack book) {
        if (known(book).meals().size() >= KitchenRules.HEAD_CHEF_DISHES) {
            AgricultureMilestones.record(player, AgricultureMilestones.HEAD_CHEF);
        }
    }

    static void say(ServerPlayer player, Component text) {
        player.connection.send(new ClientboundSetActionBarTextPacket(text));
    }

    /** A dish's name: the name of what comes out of the oven. */
    public static Component dishName(Identifier meal) {
        MealDefinition known = MealCatalog.current().get(meal);
        if (known == null) known = ClientMealCatalog.byId(meal);
        Identifier item = known == null ? meal : known.result();
        return BuiltInRegistries.ITEM.getOptional(item)
                .map(found -> new ItemStack(found).getHoverName())
                .orElseGet(() -> Component.literal(meal.getPath()));
    }

    //? if >=1.21.5 {
    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
            Consumer<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, display, tooltip, flag);
    //?} else {
    /*@Override
    public void appendHoverText(ItemStack stack, TooltipContext context, java.util.List<Component> lines, TooltipFlag flag) {
        super.appendHoverText(stack, context, lines, flag);
        Consumer<Component> tooltip = lines::add;
    *///?}
        int dishes = known(stack).meals().size();
        tooltip.accept(Component.translatable("tooltip.neroagriculture.cookbook.dishes", dishes)
                .withStyle(ChatFormatting.GOLD));
        tooltip.accept(Component.translatable("tooltip.neroagriculture.cookbook").withStyle(ChatFormatting.GRAY));
    }
}
