package xyz.phanta.tconmodmod.mutator.impl;

import c4.conarm.lib.utils.RecipeMatchHolder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.JsonUtils;
import org.jspecify.annotations.Nullable;
import slimeknights.mantle.util.RecipeMatch;
import slimeknights.tconstruct.library.modifiers.Modifier;
import xyz.phanta.tconmodmod.TconModMod;
import xyz.phanta.tconmodmod.mutator.MutationStrategy;
import xyz.phanta.tconmodmod.util.TconReflect;

import java.util.Collection;
import java.util.PriorityQueue;

@MutationStrategy.Register
public class MutationMaterial implements MutationStrategy<Modifier> {

    @Override
    public String getIdentifier() {
        return "material";
    }

    @Override
    public Class<Modifier> getTargetClass() {
        return Modifier.class;
    }

    @Override
    public void mutate(Modifier modifier, JsonElement data) {
        JsonArray matDto = data.getAsJsonArray();
        PriorityQueue<RecipeMatch> matchers = TconReflect.getRecipeMatchers(modifier);
        matchers.clear();
        for (JsonElement elem : matDto) {
            RecipeMatch matcher = parseMatcher(elem.getAsJsonObject());
            if (matcher != null) {
                matchers.add(matcher);
            }
        }
    }

    @Override
    public void mutateConArm(Modifier modifier, JsonElement data) {
        JsonArray matDto = data.getAsJsonArray();
        RecipeMatchHolder.getRecipes(modifier).ifPresent(Collection::clear);
        for (JsonElement elem : matDto) {
            RecipeMatch matcher = parseMatcher(elem.getAsJsonObject());
            if (matcher != null) {
                RecipeMatchHolder.addRecipeMatch(modifier, matcher);
            }
        }
    }

    @Nullable
    private static RecipeMatch parseMatcher(final JsonObject dto) {
        final String type = dto.get("type").getAsString();
        switch (type) {
            case "ore":
                return new RecipeMatch.Oredict(
                        JsonUtils.getString(dto, "ore"),
                        JsonUtils.getInt(dto, "amount", 1),
                        JsonUtils.getInt(dto, "value", 1));
            case "item": {
                final ItemStack templateStack = parseMatcherStack(dto);
                if (templateStack == null || templateStack.isEmpty()) return null;
                return new RecipeMatch.Item(
                        templateStack,
                        JsonUtils.getInt(dto, "amount", 1),
                        JsonUtils.getInt(dto, "value", 1));
            }
            case "item_combination": {
                final JsonArray stacksDto = JsonUtils.getJsonArray(dto, "items");
                final ItemStack[] stacks = new ItemStack[stacksDto.size()];
                if (stacks.length == 0) {
                    TconModMod.LOGGER.warn("Ignoring empty item combination!"); // TODO this message could be better
                    return null;
                }
                int i = 0;
                for (final JsonElement stackDto : stacksDto) {
                    final ItemStack stack = parseMatcherStack(stackDto.getAsJsonObject());
                    if (stack == null) return null;
                    stacks[i++] = stack;
                }
                return new RecipeMatch.ItemCombination(JsonUtils.getInt(dto, "value", 1), stacks);
            }
        }
        TconModMod.LOGGER.warn("Unknown item matcher type: {}", type);
        return null;
    }

    @Nullable
    private static ItemStack parseMatcherStack(final JsonObject dto) {
        final String itemName = JsonUtils.getString(dto, "item");
        final Item item = Item.getByNameOrId(itemName);
        if (item != null) {
            return new ItemStack(item, 1, JsonUtils.getInt(dto, "meta", 0));
        } else {
            TconModMod.LOGGER.warn("Unknown item: {}", itemName);
            return null;
        }
    }

}
