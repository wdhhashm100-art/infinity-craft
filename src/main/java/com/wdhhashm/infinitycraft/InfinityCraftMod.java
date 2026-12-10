package com.wdhhashm.infinitycraft;

import com.wdhhashm.infinitycraft.item.InfinityStoneItem;
import net.fabricmc.api.ModInitializer;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;

public class InfinityCraftMod implements ModInitializer {
    public static final String MOD_ID = "infinitycraft";

    public static final Item RED_STONE = registerStone("red_stone",
        new InfinityStoneItem(stoneSettings("red_stone"), StatusEffects.REGENERATION, 1));

    public static final Item YELLOW_STONE = registerStone("yellow_stone",
        new InfinityStoneItem(stoneSettings("yellow_stone"), StatusEffects.STRENGTH, 1));

    public static final Item BLACK_STONE = registerStone("black_stone",
        new InfinityStoneItem(stoneSettings("black_stone"), StatusEffects.RESISTANCE, 1));

    public static final Item GREEN_STONE = registerStone("green_stone",
        new InfinityStoneItem(stoneSettings("green_stone"), StatusEffects.SATURATION, 1));

    public static final Item BLUE_STONE = registerStone("blue_stone",
        new InfinityStoneItem(stoneSettings("blue_stone"), StatusEffects.SPEED, 1));

    private static Item.Settings stoneSettings(String name) {
        RegistryKey<Item> key = RegistryKey.of(RegistryKeys.ITEM, Identifier.of(MOD_ID, name));
        return new Item.Settings().registryKey(key).maxCount(1);
    }

    private static Item registerStone(String name, Item item) {
        return Registry.register(Registries.ITEM, Identifier.of(MOD_ID, name), item);
    }

    @Override
    public void onInitialize() {
    }
}
