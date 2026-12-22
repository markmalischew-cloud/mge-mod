package com.mgebratya;

import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import java.util.Comparator;
import java.util.List;

public class WhistleItem extends Item {
    public WhistleItem(Properties props) {
        super(props);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            level.playSound(null, player.blockPosition(), SoundEvents.NOTE_BLOCK_FLUTE.value(),
                    SoundSource.PLAYERS, 2f, 1.5f);
            List<Brother> list = level.getEntitiesOfClass(Brother.class, player.getBoundingBox().inflate(24));
            list.sort(Comparator.comparingDouble(b -> b.distanceToSqr(player)));
            LivingEntity previous = player;
            for (Brother b : list) {
                b.joinTrain(previous);
                previous = b;
            }
            player.displayClientMessage(Component.translatable("chat.mgebratya.train", list.size()), true);
            player.getCooldowns().addCooldown(this, 60);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
