package za.co.neroland.neroagriculture.kitchen;

import java.util.function.Consumer;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
//? if >=1.21.5 {
import net.minecraft.world.item.component.TooltipDisplay;
//?}
import net.minecraft.world.level.Level;

import za.co.neroland.neroagriculture.progression.AgricultureMilestones;

/** A cooked dish, fresh from the stove or packed for a journey. */
public final class MealItem extends Item {
    private final Meal meal;
    private final boolean packed;

    public MealItem(Meal meal, boolean packed, Properties properties) {
        super(properties.food(MealEffects.food(meal)));
        this.meal = meal;
        this.packed = packed;
    }

    public Meal meal() { return meal; }
    public boolean packed() { return packed; }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        ItemStack result = super.finishUsingItem(stack, level, entity);
        if (!level.isClientSide()) {
            MealEffects.apply(entity, meal, packed);
            if (entity instanceof ServerPlayer player) {
                AgricultureMilestones.record(player, AgricultureMilestones.FIRST_MEAL_SERVED);
            }
        }
        return result;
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
        MealEffects.describe(meal, packed, tooltip);
        if (packed) {
            tooltip.accept(Component.translatable("tooltip.neroagriculture.meal.packed").withStyle(ChatFormatting.DARK_GRAY));
        }
    }
}
