package com.antonyza.duned.features.transmutation;

import com.antonyza.duned.features.transmutation.item.SpiceMassItem;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.*;

public class SpiceWeavingResolver {

    // Resolves a Spice Mass into its converged item result based on the intersection of all its woven strand item pool tags.
    // Nothing (air) if no intersection.
    // Random item if unbound spice mass or any other item.
    public static ItemStack resolveConvergence(ItemStack spiceMass, Level level, RandomSource random) {
        List<SpiceWeavingStrand> strands = SpiceMassItem.getStrands(spiceMass);
        if (strands.isEmpty()) { // unbound or other item
            return getRandomItemStack(level);
        }

        // Collect item set from the first strand
        Set<Item> possibleItems = getItemsInTag(strands.get(0).getItemPoolTag());

        // Perform intersection across all additional strands
        for (int i = 1; i < strands.size(); i++) {
            TagKey<Item> tag = strands.get(i).getItemPoolTag();
            if (tag != null) {
                Set<Item> tagItems = getItemsInTag(tag);
                possibleItems.retainAll(tagItems); // Keep only items present in both sets
            }
        }

        // If intersection is empty (no overlapping items) -> junk
        if (possibleItems.isEmpty()) {
            return ItemStack.EMPTY;
        }

        // Choose a random item from the intersection
        List<Item> candidateList = new ArrayList<>(possibleItems);
        Item selectedItem = candidateList.get(random.nextInt(candidateList.size()));

        return new ItemStack(selectedItem);
    }

    private static Set<Item> getItemsInTag(TagKey<Item> tag) {
        if (tag == null) return Collections.emptySet();

        Set<Item> items = new HashSet<>();
        for (Holder<Item> holder : BuiltInRegistries.ITEM.getTagOrEmpty(tag)) {
            items.add(holder.value());
        }
        return items;
    }


    public static ItemStack getRandomItemStack(Level level) {
        List<Item> registeredItems = ForgeRegistries.ITEMS.getValues().stream()
                .filter(item -> item != Items.AIR)
                .toList();
        if (registeredItems.isEmpty()) return ItemStack.EMPTY;

        Item randomItem = registeredItems.get(level.random.nextInt(registeredItems.size()));
        return new ItemStack(randomItem);
    }
}
