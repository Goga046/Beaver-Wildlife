package ru.beaverwildlife.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.BiomeTags;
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
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import ru.beaverwildlife.BeaverWildlife;
import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Set;

public class BeaverEntity extends Animal {
    private static final int MAX_STORED_LOGS = 24;
    private static final int CHEW_DURATION = 100;
    private static final int LOG_STRIP_INTERVAL = 24;

    private int storedLogs;
    // Wood species used for the next dam section; updated from the logs the beaver harvests.
    private BlockState storedLogState = Blocks.OAK_LOG.defaultBlockState();
    private int chewTicks;
    private int stripTicks;
    private int buildCooldown;
    private BlockPos targetTreeBase;
    private BlockPos strippingPos;
    private int approachRetryTicks;
    private int targetSearchCooldown;
    private int diveCooldown;
    private int woodGoal = 10;
    private BlockPos damApproach;
    private final ArrayDeque<BlockPos> branchLogs = new ArrayDeque<>();

    public BeaverEntity(EntityType<? extends Animal> type, Level level) { super(type, level); }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createAnimalAttributes()
                .add(Attributes.MAX_HEALTH, 16.0)
                .add(Attributes.MOVEMENT_SPEED, 0.22)
                .add(Attributes.STEP_HEIGHT, 1.0)
                .add(Attributes.FOLLOW_RANGE, 24.0);
    }

    @Override protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new PanicGoal(this, 1.45));
        goalSelector.addGoal(2, new BreedGoal(this, 1.0));
        goalSelector.addGoal(3, new TemptGoal(this, 1.1, stack -> stack.is(ItemTags.LOGS), false));
        goalSelector.addGoal(4, new FollowParentGoal(this, 1.15));
        goalSelector.addGoal(5, new FollowMobGoal(this, 1.1, 8.0F, 16.0F));
        goalSelector.addGoal(6, new RandomSwimmingGoal(this, 1.5, 30));
        goalSelector.addGoal(7, new RandomStrollGoal(this, 0.9));
        goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0F));
        goalSelector.addGoal(9, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new AvoidEntityGoal<>(this, Player.class, 8.0F, 1.2, 1.4));
    }

    @Override public boolean isFood(ItemStack stack) { return stack.is(ItemTags.LOGS); }

    public static boolean canSpawnNearWater(ServerLevelAccessor level, BlockPos feet) {
        if (level.getFluidState(feet).is(net.minecraft.tags.FluidTags.WATER)
                || !level.getBlockState(feet.below()).isSolid()) return false;
        for (BlockPos pos : BlockPos.betweenClosed(
                feet.offset(-8, -2, -8), feet.offset(8, 2, 8))) {
            if (level.getFluidState(pos).is(net.minecraft.tags.FluidTags.WATER)) return true;
        }
        return false;
    }

    @Override public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
        return BeaverWildlife.BEAVER.create(level, EntitySpawnReason.BREEDING);
    }

    public int getStoredLogs() { return storedLogs; }

    @Override public int getMaxAirSupply() { return 1200; }

    @Override public void aiStep() {
        super.aiStep();
        var movement = getAttribute(Attributes.MOVEMENT_SPEED);
        if (movement != null) movement.setBaseValue(isInWater() ? 0.50 : 0.22);
        // Actively initiate dives from the surface, then explore submerged river space.
        if (!level().isClientSide() && !isBaby()) {
            if (diveCooldown > 0) diveCooldown--;
            if (isInWater() && diveCooldown <= 0) {
                int depth = isUnderWater() ? 2 + random.nextInt(2) : 1 + random.nextInt(2);
                BlockPos below = blockPosition().below(depth);
                if (level().getFluidState(below).is(net.minecraft.tags.FluidTags.WATER)) {
                    getNavigation().moveTo(below.getX() + 0.5, below.getY() + 0.2, below.getZ() + 0.5, 1.15);
                    diveCooldown = isUnderWater() ? 100 : 35;
                } else {
                    diveCooldown = 40;
                }
            } else if (!isInWater() && diveCooldown <= 0) {
                diveCooldown = 60;
            }
        }
    }

    @Override protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        storedLogs = Math.max(0, Math.min(MAX_STORED_LOGS, input.getIntOr("StoredLogs", 0)));
        chewTicks = Math.max(0, input.getIntOr("ChewTicks", 0));
        stripTicks = Math.max(0, input.getIntOr("StripTicks", 0));
        buildCooldown = Math.max(0, input.getIntOr("BuildCooldown", 0));
        woodGoal = Math.max(10, Math.min(15, input.getIntOr("WoodGoal", 10)));
        damApproach = input.getInt("DamX").isPresent()
                ? new BlockPos(input.getIntOr("DamX", 0), input.getIntOr("DamY", 0), input.getIntOr("DamZ", 0)) : null;
        targetTreeBase = input.getInt("TreeX").isPresent()
                ? new BlockPos(input.getIntOr("TreeX", 0), input.getIntOr("TreeY", 0), input.getIntOr("TreeZ", 0)) : null;
        strippingPos = input.getInt("StripX").isPresent()
                ? new BlockPos(input.getIntOr("StripX", 0), input.getIntOr("StripY", 0), input.getIntOr("StripZ", 0)) : null;
    }

    @Override protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("StoredLogs", storedLogs);
        output.putInt("ChewTicks", chewTicks);
        output.putInt("StripTicks", stripTicks);
        output.putInt("BuildCooldown", buildCooldown);
        output.putInt("WoodGoal", woodGoal);
        if (damApproach != null) {
            output.putInt("DamX", damApproach.getX());
            output.putInt("DamY", damApproach.getY());
            output.putInt("DamZ", damApproach.getZ());
        }
        if (targetTreeBase != null) {
            output.putInt("TreeX", targetTreeBase.getX());
            output.putInt("TreeY", targetTreeBase.getY());
            output.putInt("TreeZ", targetTreeBase.getZ());
        }
        if (strippingPos != null) {
            output.putInt("StripX", strippingPos.getX());
            output.putInt("StripY", strippingPos.getY());
            output.putInt("StripZ", strippingPos.getZ());
        }
    }

    @Override protected SoundEvent getAmbientSound() { return SoundEvents.RABBIT_AMBIENT; }
    @Override protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.RABBIT_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.RABBIT_DEATH; }

    @Override public void tick() {
        super.tick();
        if (level().isClientSide() || isBaby()) return;

        if (buildCooldown > 0) buildCooldown--;

        // A material quota gives the beaver a clear work cycle: harvest, travel
        // to a river bank, then spend its stored logs on a dam.
        if (damApproach != null || storedLogs >= woodGoal) {
            if (damApproach == null) {
                clearHarvestTarget();
                damApproach = findDamApproach(32);
            }
            if (damApproach != null) {
                double damDistance = distanceToSqr(damApproach.getX() + 0.5,
                        damApproach.getY(), damApproach.getZ() + 0.5);
                if (damDistance > 9.0) {
                    if (getNavigation().isDone() || tickCount % 40 == 0) {
                        getNavigation().moveTo(damApproach.getX() + 0.5,
                                damApproach.getY(), damApproach.getZ() + 0.5, 1.0);
                    }
                    return;
                }
                getNavigation().stop();
                if (buildCooldown == 0) {
                    if (tryBuildDamSection()) {
                        buildCooldown = 40;
                        if (storedLogs < 5) {
                            damApproach = null;
                            woodGoal = 10 + random.nextInt(6);
                        }
                    } else {
                        damApproach = null;
                        buildCooldown = 100;
                    }
                }
                return;
            }
            if (buildCooldown == 0) buildCooldown = 100;
            if (storedLogs >= MAX_STORED_LOGS) return;
        }

        if (storedLogs >= MAX_STORED_LOGS) {
            clearHarvestTarget();
            return;
        }

        if (targetSearchCooldown > 0) targetSearchCooldown--;
        if (targetTreeBase == null) {
            if (targetSearchCooldown <= 0) {
                targetTreeBase = findNearbyTreeBase(16);
                targetSearchCooldown = targetTreeBase == null ? 20 : 0;
            }
            if (targetTreeBase == null) return;
        }

        if (strippingPos != null) {
            stripFelledTrunk();
            return;
        }

        BlockState baseState = level().getBlockState(targetTreeBase);
        if (!baseState.is(BlockTags.LOGS) || !isTreeBase(targetTreeBase)) {
            clearHarvestTarget();
            return;
        }

        double distance = distanceToSqr(
                targetTreeBase.getX() + 0.5, targetTreeBase.getY() + 0.5, targetTreeBase.getZ() + 0.5);
        if (distance > 4.0) {
            chewTicks = 0;
            if (getNavigation().isDone() && approachRetryTicks-- <= 0) {
                BlockPos approach = findApproachPosition(targetTreeBase);
                if (approach != null) {
                    getNavigation().moveTo(approach.getX() + 0.5, approach.getY(), approach.getZ() + 0.5, 1.15);
                    approachRetryTicks = 20;
                } else {
                    clearHarvestTarget();
                }
            }
            return;
        }

        getNavigation().stop();
        getLookControl().setLookAt(targetTreeBase.getX() + 0.5, targetTreeBase.getY() + 0.5, targetTreeBase.getZ() + 0.5);
        chewTicks++;
        level().destroyBlockProgress(getId(), targetTreeBase, Math.min(9, chewTicks * 10 / CHEW_DURATION));

        if (chewTicks >= CHEW_DURATION) {
            level().destroyBlockProgress(getId(), targetTreeBase, -1);
            if (level().getBlockState(targetTreeBase).is(BlockTags.LOGS)) {
                BlockPos firstTrunkLog = targetTreeBase;
                collectConnectedTreeLogs(firstTrunkLog);
                if (level().destroyBlock(targetTreeBase, false, this)) {
                    storedLogState = baseState;
                    storedLogs++;
                    strippingPos = firstTrunkLog.above();
                    stripTicks = 0;
                    chewTicks = 0;
                } else clearHarvestTarget();
            } else clearHarvestTarget();
        }
    }

    private void collectConnectedTreeLogs(BlockPos base) {
        branchLogs.clear();
        ArrayDeque<BlockPos> pending = new ArrayDeque<>();
        Set<BlockPos> visited = new HashSet<>();
        pending.add(base);
        visited.add(base.immutable());
        while (!pending.isEmpty() && branchLogs.size() < 96) {
            BlockPos current = pending.removeFirst();
            for (int dx = -1; dx <= 1; dx++) {
                for (int dy = -4; dy <= 2; dy++) {
                    for (int dz = -1; dz <= 1; dz++) {
                        if (dx == 0 && dy == 0 && dz == 0) continue;
                        BlockPos next = current.offset(dx, dy, dz);
                        if (Math.abs(next.getX() - base.getX()) > 8
                                || Math.abs(next.getZ() - base.getZ()) > 8
                                || next.getY() < base.getY() - 1
                                || next.getY() > base.getY() + 16
                                || !visited.add(next.immutable())) continue;
                        if (!level().getBlockState(next).is(BlockTags.LOGS)) continue;
                        branchLogs.addLast(next.immutable());
                        pending.addLast(next.immutable());
                    }
                }
            }
        }
    }

    private void stripFelledTrunk() {
        if (storedLogs >= MAX_STORED_LOGS) {
            branchLogs.clear();
            strippingPos = null;
            targetTreeBase = null;
            return;
        }
        if (stripTicks++ < LOG_STRIP_INTERVAL) return;
        stripTicks = 0;
        BlockPos current = null;
        while (!branchLogs.isEmpty() && current == null) {
            BlockPos candidate = branchLogs.removeFirst();
            if (level().getBlockState(candidate).is(BlockTags.LOGS)) current = candidate;
        }
        if (current == null && strippingPos != null
                && level().getBlockState(strippingPos).is(BlockTags.LOGS)) current = strippingPos;
        if (current == null) {
            branchLogs.clear();
            strippingPos = null;
            targetTreeBase = null;
            return;
        }
        BlockState harvestedState = level().getBlockState(current);
        if (level().destroyBlock(current, false, this)) {
            storedLogState = harvestedState;
            storedLogs++;
        }
        strippingPos = current.above();
    }

    /**
     * Chooses a reachable dry bank beside a river. The dam placement routine
     * then validates the actual channel crossing before changing any blocks.
     */
    private BlockPos findDamApproach(int radius) {
        BlockPos origin = blockPosition();
        BlockPos best = null;
        double bestDistance = Double.MAX_VALUE;
        for (BlockPos water : BlockPos.betweenClosed(
                origin.offset(-radius, -6, -radius), origin.offset(radius, 6, radius))) {
            if (!level().getFluidState(water).is(net.minecraft.tags.FluidTags.WATER)
                    || !isRiverBiome(water)) continue;
            for (Direction direction : Direction.Plane.HORIZONTAL) {
                BlockPos bank = water.relative(direction);
                BlockPos above = bank.above();
                if (!isBank(bank) || !level().getBlockState(above).getCollisionShape(level(), above).isEmpty()
                        || !level().getFluidState(above).isEmpty()) continue;
                double distance = origin.distSqr(bank);
                if (distance < bestDistance) {
                    bestDistance = distance;
                    best = above.immutable();
                }
            }
        }
        return best;
    }

    /**
     * Adds one real log to a narrow, natural water channel. A crossing is only
     * accepted when both ends are solid banks and every cell between them is water.
     * This is deliberately conservative: it will not replace terrain or player blocks.
     */
    private boolean tryBuildDamSection() {
        BlockPos origin = blockPosition();
        for (int dy = -3; dy <= 3; dy++) {
            for (int dx = -12; dx <= 12; dx++) {
                for (int dz = -12; dz <= 12; dz++) {
                    BlockPos center = origin.offset(dx, dy, dz);
                    if (tryBuildAcross(center, Direction.EAST, Direction.Axis.X, Direction.NORTH)) return true;
                    if (tryBuildAcross(center, Direction.SOUTH, Direction.Axis.Z, Direction.WEST)) return true;
                }
            }
        }
        return false;
    }

    private boolean tryBuildAcross(BlockPos center, Direction direction, Direction.Axis logAxis,
                                   Direction riverFlow) {
        // Beaver dams belong in river channels, not ponds, lakes, or the sea.
        if (!isRiverBiome(center) || !hasRiverChannel(center, riverFlow)) return false;
        for (int width = 3; width <= 7; width++) {
            BlockPos start = center.relative(direction, -width / 2);
            BlockPos end = start.relative(direction, width - 1);
            if (!isBank(end.relative(direction)) || !isBank(start.relative(direction.getOpposite()))) continue;
            if (width > storedLogs) continue;
            boolean valid = true;
            for (int i = 0; i < width; i++) {
                BlockPos pos = start.relative(direction, i);
                if (!level().getFluidState(pos).is(net.minecraft.tags.FluidTags.WATER)
                        || !isRiverBiome(pos)
                        || !level().getBlockState(pos).getCollisionShape(level(), pos).isEmpty()) {
                    valid = false;
                    break;
                }
            }
            if (!valid) continue;
            // Reuse the species actually harvested by this beaver (oak, spruce, birch,
            // jungle, acacia, dark oak, mangrove, cherry, pale oak, and nether stems).
            BlockState log = storedLogState.hasProperty(RotatedPillarBlock.AXIS)
                    ? storedLogState.setValue(RotatedPillarBlock.AXIS, logAxis)
                    : storedLogState;
            boolean placedAny = false;
            for (int i = 0; i < width; i++) {
                if (level().setBlock(start.relative(direction, i), log, 3)) {
                    storedLogs--;
                    placedAny = true;
                }
            }
            if (placedAny) return true;
        }
        return false;
    }

    private boolean isRiverBiome(BlockPos pos) {
        // Use the vanilla river biome tag; avoids relying on ResourceKey internals
        // and also supports frozen rivers and datapack-defined river biomes.
        return level().getBiome(pos).is(BiomeTags.IS_RIVER);
    }

    /**
     * Confirms that water continues along the river beyond the proposed crossing.
     * This rejects isolated pools and most lake/shoreline locations even if their
     * shape happens to resemble a narrow channel.
     */
    private boolean hasRiverChannel(BlockPos center, Direction flow) {
        for (int sign : new int[]{-1, 1}) {
            for (int distance = 1; distance <= 4; distance++) {
                BlockPos sample = center.relative(sign < 0 ? flow.getOpposite() : flow, distance);
                if (!level().getFluidState(sample).is(net.minecraft.tags.FluidTags.WATER)
                        || !isRiverBiome(sample)) return false;
            }
        }
        return true;
    }

    private boolean isBank(BlockPos pos) {
        BlockState state = level().getBlockState(pos);
        return state.isSolid() && !state.is(BlockTags.LOGS) && !state.is(BlockTags.LEAVES);
    }

    private BlockPos findNearbyTreeBase(int radius) {
        BlockPos origin = blockPosition();
        BlockPos best = null;
        double bestDistance = Double.MAX_VALUE;
        for (BlockPos pos : BlockPos.betweenClosed(
                origin.offset(-radius, -2, -radius), origin.offset(radius, 3, radius))) {
            if (!isTreeBase(pos)) continue;
            double distance = origin.distSqr(pos);
            if (distance < bestDistance) {
                bestDistance = distance;
                best = pos.immutable();
            }
        }
        return best;
    }

    private boolean isTreeBase(BlockPos pos) {
        if (!level().getBlockState(pos).is(BlockTags.LOGS)) return false;
        if (level().getBlockState(pos.below()).is(BlockTags.LOGS)) return false;
        for (BlockPos leafPos : BlockPos.betweenClosed(
                pos.offset(-3, -1, -3), pos.offset(3, 4, 3))) {
            if (level().getBlockState(leafPos).is(BlockTags.LEAVES)) return true;
        }
        return false;
    }

    private BlockPos findApproachPosition(BlockPos logPos) {
        BlockPos best = null;
        double bestDistance = Double.MAX_VALUE;
        // Search a small ring: leaves, roots and uneven riverbanks can block adjacent cells.
        for (BlockPos candidate : BlockPos.betweenClosed(
                logPos.offset(-2, -1, -2), logPos.offset(2, 1, 2))) {
            if (!level().getBlockState(candidate).getCollisionShape(level(), candidate).isEmpty()
                    || !level().getBlockState(candidate.below()).isSolid()) continue;
            double distance = distanceToSqr(candidate.getX() + 0.5, candidate.getY(), candidate.getZ() + 0.5);
            if (distance < bestDistance) {
                bestDistance = distance;
                best = candidate.immutable();
            }
        }
        return best;
    }

    private void clearHarvestTarget() {
        if (targetTreeBase != null) level().destroyBlockProgress(getId(), targetTreeBase, -1);
        targetTreeBase = null;
        strippingPos = null;
        branchLogs.clear();
        chewTicks = 0;
        stripTicks = 0;
        approachRetryTicks = 0;
        targetSearchCooldown = 10;
        getNavigation().stop();
    }
}
