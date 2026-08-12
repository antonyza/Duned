package com.antonyza.duned.features.transmutation;

import com.antonyza.duned.DunedMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.IForgeRegistry;
import net.minecraftforge.registries.RegistryBuilder;
import net.minecraftforge.registries.RegistryObject;

import javax.annotation.Nullable;
import java.util.function.Supplier;

public class ModStrands {

    public static final ResourceLocation REGISTRY_KEY = ResourceLocation.fromNamespaceAndPath(DunedMod.MOD_ID, "spice_weaving_strands");
    public static final DeferredRegister<SpiceWeavingStrand> STRANDS = DeferredRegister.create(REGISTRY_KEY, DunedMod.MOD_ID);
    public static final Supplier<IForgeRegistry<SpiceWeavingStrand>> REGISTRY = STRANDS.makeRegistry(RegistryBuilder::new);


    public static final RegistryObject<SpiceWeavingStrand> WOOD = STRANDS.register("wood", () -> new SpiceWeavingStrand(0x8B5A2B));
    public static final RegistryObject<SpiceWeavingStrand> FOOD = STRANDS.register("food", () -> new SpiceWeavingStrand(0xFFAA00));
    public static final RegistryObject<SpiceWeavingStrand> OVERWORLD = STRANDS.register("overworld", () -> new SpiceWeavingStrand(0x55FF55));


    public static void register(IEventBus eventBus) {
        STRANDS.register(eventBus);
    }


    @Nullable
    public static SpiceWeavingStrand getByName(String name) {
        if (name == null || name.isBlank()) return null;

        ResourceLocation id = name.contains(":")
                ? ResourceLocation.tryParse(name)
                : ResourceLocation.fromNamespaceAndPath(DunedMod.MOD_ID, name);

        if (id != null && REGISTRY.get() != null && REGISTRY.get().containsKey(id)) {
            return REGISTRY.get().getValue(id);
        }
        return null;
    }

    @Nullable
    public static SpiceWeavingStrand getByCatalyst(ItemStack catalyst) {
        if (catalyst.isEmpty() || REGISTRY.get() == null) {
            return null;
        }

        for (SpiceWeavingStrand strand : REGISTRY.get()) {
            TagKey<Item> tag = strand.getCatalystTag();
            if (tag != null && catalyst.is(tag)) {
                return strand;
            }
        }

        return null;
    }
}
