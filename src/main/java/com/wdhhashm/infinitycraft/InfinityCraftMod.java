package com.wdhhashm.infinitycraft;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.Team;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;

import java.util.EnumMap;
import java.util.Map;

public class InfinityCraftMod implements ModInitializer {

    public static final String MOD_ID = "infinity_craft";

    public enum StoneType {
        RED("red_stone", StatusEffects.REGENERATION, 1, Formatting.RED, "ic_glow_red"),
        YELLOW("yellow_stone", StatusEffects.STRENGTH, 1, Formatting.YELLOW, "ic_glow_yellow"),
        GREEN("green_stone", StatusEffects.SATURATION, 0, Formatting.GREEN, "ic_glow_green"),
        BLACK("black_stone", StatusEffects.RESISTANCE, 1, Formatting.DARK_GRAY, "ic_glow_black"),
        BLUE("blue_stone", StatusEffects.SPEED, 1, Formatting.BLUE, "ic_glow_blue");

        public final String itemId;
        public final RegistryEntry<StatusEffect> effect;
        public final int amplifier;
        public final Formatting color;
        public final String teamName;
        public Item item;

        StoneType(String itemId, RegistryEntry<StatusEffect> effect, int amplifier, Formatting color, String teamName) {
            this.itemId = itemId;
            this.effect = effect;
            this.amplifier = amplifier;
            this.color = color;
            this.teamName = teamName;
        }
    }

    @Override
    public void onInitialize() {
        for (StoneType stone : StoneType.values()) {
            stone.item = Registry.register(
                Registries.ITEM,
                Identifier.of(MOD_ID, stone.itemId),
                new Item(new Item.Settings().maxCount(1))
            );
            ItemGroupEvents.modifyEntriesEvent(ItemGroups.INGREDIENTS).register(entries -> entries.add(stone.item));
        }

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
                updatePlayerStones(player);
            }
        });
    }

    private void updatePlayerStones(ServerPlayerEntity player) {
        Map<StoneType, Boolean> activeStones = new EnumMap<>(StoneType.class);
        for (StoneType stone : StoneType.values()) {
            activeStones.put(stone, false);
        }

        // فحص الإنفنتوري الرئيسي فقط (الفتحات 9 إلى 35)
        for (int slot = 9; slot <= 35; slot++) {
            ItemStack stack = player.getInventory().getStack(slot);
            if (stack.isEmpty()) continue;

            for (StoneType stone : StoneType.values()) {
                if (stack.isOf(stone.item)) {
                    activeStones.put(stone, true);
                }
            }
        }

        StoneType highestPriorityStone = null;

        for (StoneType stone : StoneType.values()) {
            boolean hasStone = activeStones.get(stone);
            if (hasStone) {
                highestPriorityStone = stone;
                player.addStatusEffect(new StatusEffectInstance(
                    stone.effect,
                    40,
                    stone.amplifier,
                    true,
                    false,
                    true
                ));
            } else {
                // إزالة الميزة فوراً عند إخراج الحجر من الفتحات 9..35
                StatusEffectInstance current = player.getStatusEffect(stone.effect);
                if (current != null && current.isAmbient()) {
                    player.removeStatusEffect(stone.effect);
                }
            }
        }

        Scoreboard scoreboard = player.getServer().getScoreboard();
        String entityName = player.getNameForScoreboard();

        if (highestPriorityStone != null) {
            player.addStatusEffect(new StatusEffectInstance(
                StatusEffects.GLOWING,
                40,
                0,
                true,
                false,
                false
            ));

            Team targetTeam = scoreboard.getTeam(highestPriorityStone.teamName);
            if (targetTeam == null) {
                targetTeam = scoreboard.addTeam(highestPriorityStone.teamName);
                targetTeam.setColor(highestPriorityStone.color);
            }

            Team currentTeam = scoreboard.getScoreHolderTeam(entityName);
            if (currentTeam != targetTeam) {
                scoreboard.addScoreHolderToTeam(entityName, targetTeam);
            }
        } else {
            // إزالة تأثير التوهج (Glowing) واللون فوراً عند عدم وجود أي حجر في 9..35
            StatusEffectInstance currentGlow = player.getStatusEffect(StatusEffects.GLOWING);
            if (currentGlow != null && currentGlow.isAmbient()) {
                player.removeStatusEffect(StatusEffects.GLOWING);
            }

            Team currentTeam = scoreboard.getScoreHolderTeam(entityName);
            if (currentTeam != null && currentTeam.getName().startsWith("ic_glow_")) {
                scoreboard.removeScoreHolderFromTeam(entityName, currentTeam);
            }
        }
    }
}
