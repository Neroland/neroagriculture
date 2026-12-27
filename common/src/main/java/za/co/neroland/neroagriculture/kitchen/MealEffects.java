package za.co.neroland.neroagriculture.kitchen;

import java.util.function.Consumer;

import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.entity.LivingEntity;

/** What a meal does to whoever eats it. */
public final class MealEffects {
    /** Well Fed looks after a player this often. */
    private static final int WELL_FED_EVERY = 80;
    private static final float WELL_FED_SATURATION = 0.3F;
    private static final float WELL_FED_MOST = 4.0F;

    private MealEffects() { }

    public static FoodProperties food(Meal meal) {
        FoodProperties.Builder food = new FoodProperties.Builder().nutrition(meal.nutrition())
                .saturationModifier(meal.saturation());
        // A meal eaten for its effect can be eaten on a full stomach.
        return meal.effects().isEmpty() ? food.build() : food.alwaysEdible().build();
    }

    public static void apply(LivingEntity eater, Meal meal, boolean packed) {
        for (Meal.Effect effect : meal.effects()) apply(eater, effect, packed);
    }

    public static void apply(LivingEntity eater, Meal.Effect effect, boolean packed) {
        int ticks = seconds(effect, packed) * 20;
        MobEffect kind = kind(effect);
        if (kind == null) return;
        //? if >=1.20.5 {
        eater.addEffect(new MobEffectInstance(BuiltInRegistries.MOB_EFFECT.wrapAsHolder(kind), ticks, effect.amplifier()));
        //?} else {
        /*eater.addEffect(new MobEffectInstance(kind, ticks, effect.amplifier()));
        *///?}
    }

    /** One line for each effect: its name, its strength above the first level and how long it lasts. */
    public static void describe(Meal meal, boolean packed, Consumer<Component> lines) {
        for (Meal.Effect effect : meal.effects()) {
            MobEffect kind = kind(effect);
            if (kind == null) continue;
            int seconds = seconds(effect, packed);
            String time = seconds / 60 + ":" + (seconds % 60 < 10 ? "0" : "") + seconds % 60;
            lines.accept(Component.translatable(effect.amplifier() > 0
                    ? "tooltip.neroagriculture.meal.effect_strong" : "tooltip.neroagriculture.meal.effect",
                    kind.getDisplayName(), time).withStyle(ChatFormatting.BLUE));
        }
    }

    /** Well Fed: a slow trickle of saturation, so a good dinner lasts, but never more than a snack's worth. */
    public static void keepFed(ServerPlayer player) {
        if (player.tickCount % WELL_FED_EVERY != 0) return;
        FoodData food = player.getFoodData();
        float saturation = food.getSaturationLevel();
        if (saturation >= WELL_FED_MOST || saturation >= food.getFoodLevel()) return;
        food.setSaturation(Math.min(saturation + WELL_FED_SATURATION, Math.min(WELL_FED_MOST, food.getFoodLevel())));
    }

    private static int seconds(Meal.Effect effect, boolean packed) {
        return packed ? KitchenRules.packedSeconds(effect.seconds()) : effect.seconds();
    }

    private static MobEffect kind(Meal.Effect effect) {
        return BuiltInRegistries.MOB_EFFECT.getOptional(effect.id()).orElse(null);
    }
}
