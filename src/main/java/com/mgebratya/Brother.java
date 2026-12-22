package com.mgebratya;

import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import java.util.EnumSet;

public class Brother extends PathfinderMob {
    private LivingEntity leader;
    private int trainTicks;

    public Brother(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder attributes(double hp, double speed, double damage) {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, hp)
                .add(Attributes.MOVEMENT_SPEED, speed)
                .add(Attributes.ATTACK_DAMAGE, damage);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new TrainGoal());
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.2, true));
        goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8));
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8f));
        goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
    }

    public void joinTrain(LivingEntity newLeader) {
        leader = newLeader;
        trainTicks = 20 * 30;
        setTarget(null);
        setLastHurtByMob(null);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!level().isClientSide && trainTicks > 0) {
            trainTicks--;
            if (tickCount % 20 == 0) playSound(SoundEvents.NOTE_BLOCK_FLUTE.value(), 0.6f, 0.7f);
        }
    }

    private void say(Player player, String key) {
        player.sendSystemMessage(Component.literal("<").append(getDisplayName()).append("> ")
                .append(Component.translatable(key)));
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND || !player.getItemInHand(hand).isEmpty())
            return super.mobInteract(player, hand);
        if (!level().isClientSide) {
            if (getType() == MgeMod.FURRY.get()) {
                say(player, "chat.mgebratya.furry" + random.nextInt(3));
                heal(4);
            } else {
                say(player, "chat.mgebratya.duel");
                trainTicks = 0;
                if (!player.isCreative()) setTarget(player);
            }
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    @Override
    public void playAmbientSound() {
        Player p = level().getNearestPlayer(this, 8);
        if (p != null && random.nextInt(3) == 0) {
            String group = getType() == MgeMod.FURRY.get() ? "furry" : "idle";
            say(p, "chat.mgebratya." + group + random.nextInt(3));
        }
    }

    @Override
    public int getAmbientSoundInterval() {
        return 400;
    }

    @Override
    protected void dropCustomDeathLoot(DamageSource source, int looting, boolean recentlyHit) {
        super.dropCustomDeathLoot(source, looting, recentlyHit);
        if (!recentlyHit) return;
        if (getType() != MgeMod.FURRY.get()) spawnAtLocation(MgeMod.MEDAL.get());
        if (random.nextBoolean()) spawnAtLocation(MgeMod.SHAKE.get());
    }

    private class TrainGoal extends Goal {
        TrainGoal() {
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            return trainTicks > 0 && leader != null && leader.isAlive();
        }

        @Override
        public void tick() {
            getLookControl().setLookAt(leader, 30f, 30f);
            if (distanceToSqr(leader) > 3.0) getNavigation().moveTo(leader, 1.35);
            else getNavigation().stop();
        }

        @Override
        public void stop() {
            getNavigation().stop();
        }
    }
}
