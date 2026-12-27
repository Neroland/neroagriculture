package za.co.neroland.neroagriculture.kitchen;

import java.util.List;
import java.util.function.Consumer;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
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

import za.co.neroland.neroagriculture.registry.ModDataComponents;
import za.co.neroland.neroagriculture.registry.ModItems;

/** A single dish written on a card. Using it copies the dish into a Cookbook the player carries. */
public final class RecipeCardItem extends Item {
    public RecipeCardItem(Properties properties) { super(properties); }

    public static ItemStack of(Identifier meal) {
        ItemStack card = new ItemStack(ModItems.RECIPE_CARD.get());
        ModDataComponents.KNOWN_MEALS.set(card, new KnownMeals(List.of(meal)));
        return card;
    }

    @Override
    //? if >=1.21.2 {
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
    //?} else {
    /*public net.minecraft.world.InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
    *///?}
        ItemStack card = player.getItemInHand(hand);
        if (player instanceof ServerPlayer cook) read(cook, card);
        //? if >=1.21.2 {
        return InteractionResult.SUCCESS;
        //?} else {
        /*return net.minecraft.world.InteractionResultHolder.sidedSuccess(card, level.isClientSide());
        *///?}
    }

    private static void read(ServerPlayer player, ItemStack card) {
        KnownMeals written = ModDataComponents.KNOWN_MEALS.getOrDefault(card, KnownMeals.EMPTY);
        if (written.meals().isEmpty()) {
            CookbookItem.say(player, Component.translatable("message.neroagriculture.recipe_card.blank"));
            return;
        }
        ItemStack book = CookbookItem.carriedWithout(player, written);
        if (book.isEmpty()) {
            CookbookItem.say(player, Component.translatable("message.neroagriculture.recipe_card.no_book"));
            return;
        }
        CookbookItem.teach(book, written);
        CookbookItem.say(player, Component.translatable("message.neroagriculture.cookbook.learned",
                CookbookItem.dishName(written.meals().get(0))));
        CookbookItem.checkHeadChef(player, book);
        if (!player.getAbilities().instabuild) card.shrink(1);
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
        for (Identifier meal : ModDataComponents.KNOWN_MEALS.getOrDefault(stack, KnownMeals.EMPTY).meals()) {
            tooltip.accept(CookbookItem.dishName(meal).copy().withStyle(ChatFormatting.GOLD));
        }
        tooltip.accept(Component.translatable("tooltip.neroagriculture.recipe_card").withStyle(ChatFormatting.GRAY));
    }
}
