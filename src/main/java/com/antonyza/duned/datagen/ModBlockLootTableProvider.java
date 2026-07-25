package com.antonyza.duned.datagen;

import com.antonyza.duned.features.campfirepot.block.CampfirePotBlock;
import com.antonyza.duned.registry.ModBlocks;
import com.antonyza.duned.registry.ModItems;
import net.minecraft.advancements.critereon.EnchantmentPredicate;
import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.advancements.critereon.MinMaxBounds;
import net.minecraft.advancements.critereon.StatePropertiesPredicate;
import net.minecraft.data.PackOutput;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.AlternativesEntry;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.ApplyBonusCount;
import net.minecraft.world.level.storage.loot.functions.ApplyExplosionDecay;
import net.minecraft.world.level.storage.loot.functions.CopyNbtFunction;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.predicates.LootItemBlockStatePropertyCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.MatchTool;
import net.minecraft.world.level.storage.loot.providers.nbt.ContextNbtProvider;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraftforge.registries.RegistryObject;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Set;

public class ModBlockLootTableProvider extends BlockLootSubProvider {

    public ModBlockLootTableProvider(){
        super(Set.of(), FeatureFlags.REGISTRY.allFlags());
    }

    public static LootTableProvider create(PackOutput output){
        return new LootTableProvider(output, Set.of(), List.of(new LootTableProvider.SubProviderEntry(ModBlockLootTableProvider::new, LootContextParamSets.BLOCK)));
    }

    @Override
    protected void generate(){
        this.add(ModBlocks.SPICE_SAND_OXIDIZED.get(), block -> createSpiceOreDrop(ModItems.SPICE_MELANGE_OXIDIZED.get()));
        this.dropSelf(ModBlocks.WAXED_SPICE_SAND_OXIDIZED.get());

        this.add(ModBlocks.SPICE_SAND_FRESH.get(), block -> createSpiceOreDrop(ModItems.SPICE_MELANGE_FRESH.get()));
        this.dropSelf(ModBlocks.WAXED_SPICE_SAND_FRESH.get());

        this.add(ModBlocks.BOILING_POT.get(), noDrop()); // custom drop in block class
        this.add(ModBlocks.SPICY_CAMPFIRE.get(), block ->
                createSilkTouchDispatchTable(block,
                        this.applyExplosionDecay(block, LootItem.lootTableItem(Items.CHARCOAL).apply(SetItemCountFunction.setCount(ConstantValue.exactly(2.0F))))
                )
        );
        this.add(ModBlocks.CAMPFIRE_POT.get(), this::createCampfirePotTable);
        this.dropSelf(ModBlocks.STILLSUIT_UPGRADER.get());

        this.dropSelf(ModBlocks.BASIN_CONTROLLER.get());
        this.dropSelf(ModBlocks.BASIN_PORT.get());
        this.dropSelf(ModBlocks.BASIN_VALVE.get());

        this.dropSelf(ModBlocks.SOLAR_PANEL.get());

    }

    @Override
    protected @NotNull Iterable<Block> getKnownBlocks(){
        return ModBlocks.BLOCKS.getEntries().stream().map(RegistryObject::get)::iterator;
    }





    protected LootTable.Builder createSpiceOreDrop(Item item) {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1.0F))
                        .add(LootItem.lootTableItem(item)
                                .apply(ApplyBonusCount.addOreBonusCount(Enchantments.BLOCK_FORTUNE))
                                .apply(ApplyExplosionDecay.explosionDecay())
                        ));
    }

    protected LootTable.Builder createCampfirePotTable(Block block){
        LootItemCondition.Builder hasSilkTouch = MatchTool.toolMatches(ItemPredicate.Builder.item()
                .hasEnchantment(new EnchantmentPredicate(Enchantments.SILK_TOUCH, MinMaxBounds.Ints.atLeast(1))));

        LootItemCondition.Builder isSpicy = LootItemBlockStatePropertyCondition.hasBlockStateProperties(block)
                .setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(CampfirePotBlock.SPICY_FIRE, true));

        return LootTable.lootTable()
                // always drop the Boiling Pot Item with each water level AND fluid type
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(ModBlocks.BOILING_POT.get())
                                .apply(CopyNbtFunction.copyData(ContextNbtProvider.BLOCK_ENTITY)
                                        .copy("waterLevel", "waterLevel")
                                        .copy("fluid", "fluid"))))

                // Campfire
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(AlternativesEntry.alternatives(
                                // Option A: Spicy Campfire (Silk Touch + Spicy)
                                LootItem.lootTableItem(ModBlocks.SPICY_CAMPFIRE.get())
                                        .when(hasSilkTouch)
                                        .when(isSpicy),

                                // Option B: Vanilla Campfire (Silk Touch + Not Spicy)
                                LootItem.lootTableItem(Blocks.CAMPFIRE)
                                        .when(hasSilkTouch),

                                // Option C: Charcoal (Fallback)
                                LootItem.lootTableItem(Items.CHARCOAL)
                                        .apply(SetItemCountFunction.setCount(ConstantValue.exactly(2.0f)))
                        ))
                );
    }
}
