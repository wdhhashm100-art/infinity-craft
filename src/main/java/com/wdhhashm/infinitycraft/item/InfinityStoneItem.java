package com.wdhhashm.infinitycraft.item;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

public class InfinityStoneItem extends Item {
    private final RegistryEntry<StatusEffect> passiveEffect;
    private final int amplifier;

    public InfinityStoneItem(Settings settings, RegistryEntry<StatusEffect> passiveEffect, int amplifier) {
        super(settings);
        this.passiveEffect = passiveEffect;
        this.amplifier = amplifier;
    }

    @Override
    public void inventoryTick(ItemStack stack, World world, Entity entity, int slot, boolean selected) {
        if (!world.isClient() && entity instanceof LivingEntity living) {
            boolean isHolding = selected || living.getOffHandStack() == stack;
            if (isHolding) {
                living.addStatusEffect(new StatusEffectInstance(passiveEffect, 60, amplifier, true, false, true));
                living.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING, 60, 0, true, false, false));
            }
        }
        super.inventoryTick(stack, world, entity, slot, selected);
    }

    @Override
    public ActionResult use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (!world.isClient()) {
            user.addStatusEffect(new StatusEffectInstance(passiveEffect, 200, amplifier, false, true, true));
            user.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING, 200, 0, false, false, false));
            world.playSound(null, user.getX(), user.getY(), user.getZ(),
                SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, SoundCategory.PLAYERS, 1.0f, 1.2f);
            user.getItemCooldownManager().set(stack, 40);
        }
        return ActionResult.SUCCESS;
    }
}
