package com.fstop.block;

import com.fstop.FStopMod;
import com.fstop.entity.ApertureCubeEntity;
import com.fstop.entity.ApertureMannequinEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import java.util.List;

public class AperturePuzzleBlock extends HorizontalDirectionalBlock {
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    public static final BooleanProperty ATTRACT = BooleanProperty.create("attract");
    // 0 = air_vent, 1 = geyser (каждые 3 сек = 60 тиков), 2 = mousetrap, 3 = monopole, 4 = swap, 5 = reflect
    private final int kind;

    public AperturePuzzleBlock(Properties properties, int kind) {
        super(properties);
        this.kind = kind;
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(ATTRACT, true));
    }

    public int getPuzzleKind() { return kind; }

    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, ATTRACT);
    }

    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return this.defaultBlockState().setValue(FACING, ctx.getHorizontalDirection().getOpposite()).setValue(ATTRACT, true);
    }

    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {
        if (!level.isClientSide && (kind == 0 || kind == 1 || kind == 3)) {
            level.scheduleTick(pos, this, kind == 1 ? 60 : 2);
        }
    }

    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        if (kind == 0 || kind == 1 || kind == 2) return Block.box(1, 0, 1, 15, 4.5, 15);
        if (kind == 3) return Block.box(2, 0, 2, 14, 16, 14);
        return Block.box(4, 0, 4, 12, 13, 12);
    }

    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        if (kind == 2) {
            // Мышеловка (Панель веры): катапультирует вверх и вперёд
            Direction f = state.getValue(FACING);
            Vec3 launch = new Vec3(f.getStepX() * 1.15, 1.05, f.getStepZ() * 1.15);
            entity.setDeltaMovement(launch);
            entity.hurtMarked = true;
            entity.fallDistance = 0.0f;
            if (!level.isClientSide) {
                level.playSound(null, pos, SoundEvents.PISTON_EXTEND, SoundSource.BLOCKS, 0.9f, 1.4f);
            }
        }
    }

    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
        if (player.getItemInHand(hand).is(FStopMod.FSTOP_CAMERA)) return InteractionResult.PASS;

        if (kind == 3) {
            boolean next = !state.getValue(ATTRACT);
            if (!level.isClientSide) {
                level.setBlockAndUpdate(pos, state.setValue(ATTRACT, next));
                level.playSound(null, pos, SoundEvents.BEACON_POWER_SELECT, SoundSource.BLOCKS, 0.8f, next ? 1.3f : 0.7f);
                player.displayClientMessage(Component.literal(next ? "§c[Монополь] Полярность: ПРИТЯЖЕНИЕ (N)" : "§b[Монополь] Полярность: ОТТАЛКИВАНИЕ (S)"), true);
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (kind == 0) {
            // Вентилятор: постоянный поток воздуха вверх на 8 блоков
            AABB wind = new AABB(pos.getX(), pos.getY(), pos.getZ(), pos.getX() + 1, pos.getY() + 8.5, pos.getZ() + 1);
            for (Entity e : level.getEntitiesOfClass(Entity.class, wind, e -> !e.isSpectator())) {
                Vec3 v = e.getDeltaMovement();
                e.setDeltaMovement(v.x, Math.min(0.65, v.y + 0.14), v.z);
                e.hurtMarked = true;
                e.fallDistance = 0.0f;
            }
            if (random.nextInt(3) == 0) {
                level.sendParticles(ParticleTypes.CLOUD, pos.getX() + 0.5, pos.getY() + 0.4, pos.getZ() + 0.5, 1, 0.2, 0.1, 0.2, 0.28);
            }
            level.scheduleTick(pos, this, 2);
        } else if (kind == 1) {
            // Гейзер: мощный выброс каждые 3 секунды (60 тиков)
            AABB jet = new AABB(pos.getX() - 0.2, pos.getY(), pos.getZ() - 0.2, pos.getX() + 1.2, pos.getY() + 9.0, pos.getZ() + 1.2);
            for (Entity e : level.getEntitiesOfClass(Entity.class, jet, e -> !e.isSpectator())) {
                e.setDeltaMovement(e.getDeltaMovement().x, 1.35, e.getDeltaMovement().z);
                e.hurtMarked = true;
                e.fallDistance = 0.0f;
            }
            level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 18, 0.2, 0.5, 0.2, 0.22);
            level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.8f, 0.7f);
            level.scheduleTick(pos, this, 60);
        } else if (kind == 3) {
            // Монополь: магнитное притяжение или отталкивание кубов/манекенов/предметов в радиусе 8 блоков
            boolean attract = state.getValue(ATTRACT);
            Vec3 center = new Vec3(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
            AABB area = new AABB(pos).inflate(8.0);
            List<Entity> targets = level.getEntitiesOfClass(Entity.class, area, e -> ((e instanceof ApertureCubeEntity && !(e instanceof com.fstop.entity.PropBuildingEntity)) && !(e instanceof com.fstop.entity.PropBuildingEntity)) || e instanceof ApertureMannequinEntity || e instanceof ItemEntity);
            for (Entity e : targets) {
                Vec3 dir = attract ? center.subtract(e.position()) : e.position().subtract(center);
                double dist = dir.length();
                if (dist > 0.3) {
                    Vec3 force = dir.normalize().scale(0.18);
                    e.setDeltaMovement(e.getDeltaMovement().scale(0.75).add(force));
                    e.hurtMarked = true;
                }
            }
            level.scheduleTick(pos, this, 2);
        }
    }
}
