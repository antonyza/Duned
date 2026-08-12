package com.antonyza.duned.features.transmutation;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

public class SpiceWeavingStrand {
    private final int hexColor;
    private TagKey<Item> catalystTag;
    private TagKey<Item> itemPoolTag;

    public SpiceWeavingStrand(int hexColor) {
        this.hexColor = hexColor;
    }

    public int getHexColor() {
        return this.hexColor;
    }

    public ResourceLocation getId() {
        if (ModStrands.REGISTRY.get() == null) return null;
        return ModStrands.REGISTRY.get().getKey(this);
    }

    public String getDescriptionId() {
        ResourceLocation id = getId();
        return id != null ? "strand." + id.getNamespace() + "." + id.getPath() : "strand.duned.none";
    }

    public TagKey<Item> getCatalystTag() {
        if (this.catalystTag == null) {
            ResourceLocation id = getId();
            if (id == null) return null; // Safeguard against unregistered or early access
            this.catalystTag = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath(id.getNamespace(), "catalysts/" + id.getPath()));
        }
        return this.catalystTag;
    }

    public TagKey<Item> getItemPoolTag() {
        if (this.itemPoolTag == null) {
            ResourceLocation id = getId();
            if (id == null) return null;
            this.itemPoolTag = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath(id.getNamespace(), "strands/" + id.getPath()));
        }
        return this.itemPoolTag;
    }


    public String getSerializedName() {
        ResourceLocation id = getId();
        return id != null ? id.toString() : "duned:none";
    }
}
