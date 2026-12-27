package za.co.neroland.neroagriculture.kitchen;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.function.BiPredicate;
import java.util.function.ToIntFunction;

import org.jetbrains.annotations.Nullable;

/**
 * Finds what a kitchen can cook from the stacks it holds. It works on any kind of stack, so its rules are tested
 * without a game.
 */
public final class MealMatcher {
    private MealMatcher() { }

    /**
     * How many to take from each stack for one batch, or null when something is missing. The most exact ingredients
     * choose first, so an ingredient that takes any vegetable leaves the potatoes to the one that needs potatoes.
     */
    public static <S> int @Nullable [] plan(MealDefinition meal, List<S> stacks, BiPredicate<MealIngredient, S> matches,
            ToIntFunction<S> count) {
        int[] taken = new int[stacks.size()];
        for (MealIngredient line : inOrder(meal)) {
            int missing = line.count();
            for (int i = 0; i < taken.length && missing > 0; i++) {
                S stack = stacks.get(i);
                int left = count.applyAsInt(stack) - taken[i];
                if (left <= 0 || !matches.test(line, stack)) continue;
                int part = Math.min(left, missing);
                taken[i] += part;
                missing -= part;
            }
            if (missing > 0) return null;
        }
        return taken;
    }

    /**
     * The dish these stacks make when nobody chose one: everything it needs is there and nothing lies beside it that
     * it does not use. The dish with the most ingredients wins, then the first by name.
     */
    public static <S> @Nullable MealDefinition discover(Collection<MealDefinition> meals, List<S> stacks,
            BiPredicate<MealIngredient, S> matches, ToIntFunction<S> count) {
        return meals.stream()
                .filter(meal -> usesEverything(meal, stacks, matches, count))
                .filter(meal -> plan(meal, stacks, matches, count) != null)
                .min(Comparator.<MealDefinition>comparingInt(meal -> -meal.ingredients().size())
                        .thenComparing(meal -> meal.id().toString()))
                .orElse(null);
    }

    private static <S> boolean usesEverything(MealDefinition meal, List<S> stacks, BiPredicate<MealIngredient, S> matches,
            ToIntFunction<S> count) {
        boolean any = false;
        for (S stack : stacks) {
            if (count.applyAsInt(stack) <= 0) continue;
            any = true;
            if (meal.ingredients().stream().noneMatch(line -> matches.test(line, stack))) return false;
        }
        return any;
    }

    private static List<MealIngredient> inOrder(MealDefinition meal) {
        List<MealIngredient> lines = new ArrayList<>(meal.ingredients());
        lines.sort(Comparator.comparing(MealIngredient::kind));
        return lines;
    }
}
