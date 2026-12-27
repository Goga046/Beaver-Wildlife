package ru.beaverwildlife.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.server.level.ServerLevel;
import ru.beaverwildlife.BeaverWildlife;

import java.util.EnumSet;
import java.util.List;
import java.util.Random;

public class BeaverEntity extends Animal {
    private int damCooldown = 0;
    private int chewCooldown = 0;
    private int tailSlapCooldown = 0;

    public BeaverEntity(EntityType<? extends Animal> type, Level level) { super(type, level); }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createAnimalAttributes()
                .add(Attributes.MAX_HEALTH, 16.0)
                .add(Attributes.MOVEMENT_SPEED, 0.22)
                .add(Attributes.STEP_HEIGHT, 1.0)
                .add(Attributes.FOLLOW_RANGE, 20.0);
    }

    @Override protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new PanicGoal(this, 1.45));
        goalSelector.addGoal(2, new BreedGoal(this, 1.0));
        goalSelector.addGoal(3, new TemptGoal(this, 1.1, stack -> stack.is(ItemTags.LOGS), false));
        goalSelector.addGoal(4, new FollowParentGoal(this, 1.15));
        goalSelector.addGoal(5, new FollowMobGoal(this, 1.0, 5.0F, 10.0F));
        goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.9));
        goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8.0F));
        goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new AvoidEntityGoal<>(this, Player.class, 8.0F, 1.2, 1.4));
    }

    @Override public boolean isFood(ItemStack stack) { return stack.is(ItemTags.LOGS); }

    @Override public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
        return BeaverWildlife.BEAVER.create(level);
    }

    @Override protected SoundEvent getAmbientSound() { return SoundEvents.RABBIT_AMBIENT; }
    @Override protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.RABBIT_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.RABBIT_DEATH; }

    @Override public void tick() {
        super.tick();
        if (level().isClientSide || isBaby()) return;
        if (damCooldown > 0) damCooldown--;
        if (chewCooldown > 0) chewCooldown--;
        if (tailSlapCooldown > 0) tailSlapCooldown--;

        // Beaver gnaws nearby natural logs. It removes one log occasionally, without dropping wood.
        if (chewCooldown == 0 && random.nextInt(160) == 0) {
            BlockPos log = findNearbyLog(3);
            if (log != null && level().getBlockState(log).is(BlockTags.LOGS)) {
                level().destroyBlock(log, false, this);
                chewCooldown = 500;
            }
        }
        // A small group gradually creates a short, natural-looking obstruction near flowing water.
        if (damCooldown == 0 && random.nextInt(100) == 0 && isNearRiver()) {
            buildDamStep();
            damCooldown = 900 + random.nextInt(900);
        }
    }

    private BlockPos findNearbyLog(int radius) {
        BlockPos origin = blockPosition();
        for (BlockPos pos : BlockPos.betweenClosed(origin.offset(-radius, -1, -radius), origin.offset(radius, 2, radius))) {
            if (level().getBlockState(pos).is(BlockTags.LOGS)) return pos.immutable();
        }
        return null;
    }

    private boolean isNearRiver() {
        BlockPos origin = blockPosition();
        for (BlockPos pos : BlockPos.betweenClosed(origin.offset(-4, -1, -4), origin.offset(4, 1, 4))) {
            if (level().getBlockState(pos).is(Blocks.WATER)) return true;
        }
        return false;
    }

    private void buildDamStep() {
        BlockPos origin = blockPosition();
        // Try the four cardinal directions; place only on water, so terrain is not overwritten.
        BlockPos[] candidates = {origin.north(), origin.south(), origin.east(), origin.west(),
                origin.north(2), origin.south(2), origin.east(2), origin.west(2)};
        for (BlockPos pos : candidates) {
            if (level().getBlockState(pos).is(Blocks.WATER) && level().getBlockState(pos.above()).isAir()) {
                level().setBlockAndUpdate(pos, BeaverWildlife.BEAVER_DAM.defaultBlockState());
                return;
            }
        }
    }

    @Override public void die(DamageSource source) {
        super.die(source);
        // No item drops are defined; vanilla experience remains enabled.
    }
}
