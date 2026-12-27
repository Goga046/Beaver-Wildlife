package ru.beaverwildlife.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import ru.beaverwildlife.BeaverWildlife;

public class BeaverEntity extends Animal {
    private static final int MAX_STORED_LOGS = 24;
    private int storedLogs = 0;
    private int gatherCooldown = 0;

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
        goalSelector.addGoal(6, new RandomSwimmingGoal(this, 1.35, 40));
        goalSelector.addGoal(7, new RandomStrollGoal(this, 0.9));
        goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0F));
        goalSelector.addGoal(9, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new AvoidEntityGoal<>(this, Player.class, 8.0F, 1.2, 1.4));
    }

    @Override public boolean isFood(ItemStack stack) { return stack.is(ItemTags.LOGS); }

    @Override public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
        return BeaverWildlife.BEAVER.create(level, EntitySpawnReason.BREEDING);
    }

    public int getStoredLogs() { return storedLogs; }

    @Override public void aiStep() {
        super.aiStep();
        // Beavers are strong swimmers; keep the land speed unchanged.
        var movement = getAttribute(Attributes.MOVEMENT_SPEED);
        if (movement != null) {
            movement.setBaseValue(isInWaterOrBubble() ? 0.34 : 0.22);
        }
    }

    @Override protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        storedLogs = Math.max(0, Math.min(MAX_STORED_LOGS, input.getIntOr("StoredLogs", 0)));
    }

    @Override protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("StoredLogs", storedLogs);
    }

    @Override protected SoundEvent getAmbientSound() { return SoundEvents.RABBIT_AMBIENT; }
    @Override protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.RABBIT_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.RABBIT_DEATH; }

    @Override public void tick() {
        super.tick();
        if (level().isClientSide() || isBaby()) return;
        if (gatherCooldown > 0) gatherCooldown--;

        // A beaver only gathers wood when it has room in its own persistent stock.
        if (storedLogs < MAX_STORED_LOGS && gatherCooldown == 0 && random.nextInt(80) == 0) {
            BlockPos treeLog = findNearbyTreeLog(8);
            if (treeLog != null && level().getBlockState(treeLog).is(BlockTags.LOGS)) {
                // Do not create item drops: the harvested log is transferred into the beaver's stock.
                if (level().destroyBlock(treeLog, false, this)) {
                    storedLogs++;
                    gatherCooldown = 240;
                }
            }
        }
    }

    private BlockPos findNearbyTreeLog(int radius) {
        BlockPos origin = blockPosition();
        for (BlockPos pos : BlockPos.betweenClosed(
                origin.offset(-radius, -2, -radius), origin.offset(radius, 5, radius))) {
            BlockState state = level().getBlockState(pos);
            if (!state.is(BlockTags.LOGS)) continue;
            // Only consider logs with nearby leaf blocks: isolated player-placed logs and log piles
            // are not treated as trees. This is a conservative vanilla-world heuristic.
            boolean hasLeaves = false;
            for (BlockPos leafPos : BlockPos.betweenClosed(
                    pos.offset(-3, -3, -3), pos.offset(3, 3, 3))) {
                if (level().getBlockState(leafPos).is(BlockTags.LEAVES)) {
                    hasLeaves = true;
                    break;
                }
            }
            if (hasLeaves && !level().getBlockState(pos.above()).is(BlockTags.LOGS)) {
                return pos.immutable();
            }
        }
        return null;
    }
}
