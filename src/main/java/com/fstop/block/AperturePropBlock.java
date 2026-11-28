package com.fstop.block;

import com.fstop.FStopMod;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class AperturePropBlock extends HorizontalDirectionalBlock {
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
    public static final IntegerProperty NOTE_ID = IntegerProperty.create("note_id", 0, 11);
    private final VoxelShape shape;
    private final int propKind; // 0 = computer, 1 = mug, 2 = notepad

    private static final String[] NOTES = {
        "§e[Запись #01] §fНикогда не смотрите прямо в объектив F-Stop при включённой вспышке.",
        "§e[Запись #02] §fТестовые манекены не жалуются, даже если уменьшить их вдвое.",
        "§e[Запись #03] §fУтяжелённые кубы любят, когда их ставят на красные кнопки.",
        "§e[Запись #04] §fНапоминание персоналу: не выносить кружки с кофе за пределы офисного сектора.",
        "§e[Запись #05] §fПрототип F-Stop успешно перенёс целый диван через два коридора без потерь.",
        "§e[Запись #06] §fКейв Джонсон распорядился покрасить все стены 7-го сектора в горчичный цвет.",
        "§e[Запись #07] §fЕсли шлюз 2x2 не открывается — проверьте подключение кабеля Мультитулом.",
        "§e[Запись #08] §fПопытка сфотографировать саму камеру F-Stop через зеркало строго запрещена.",
        "§e[Запись #09] §fБелые портальные панели покрыты лунной пылью. Не вдыхать!",
        "§e[Запись #10] §fБюджет отдела оптики на этот квартал: 4 рулона плёнки и один тостер.",
        "§7[Страница #11] §8(Пустой лист — здесь ничего не написано)",
        "§c[Страница #12] §8(Страница аккуратно вырвана из планшета)"
    };

    public AperturePropBlock(Properties properties, VoxelShape shape, int propKind) {
        super(properties);
        this.shape = shape;
        this.propKind = propKind;
        this.registerDefaultState(this.stateDefinition.any()
            .setValue(FACING, Direction.NORTH)
            .setValue(POWERED, false)
            .setValue(NOTE_ID, 0));
    }

    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, POWERED, NOTE_ID);
    }

    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return this.defaultBlockState().setValue(FACING, ctx.getHorizontalDirection().getOpposite());
    }

    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return shape;
    }

    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
        if (player.getItemInHand(hand).is(FStopMod.FSTOP_CAMERA)) return InteractionResult.PASS;

        if (!level.isClientSide) {
            if (propKind == 0) {
                boolean next = !state.getValue(POWERED);
                level.setBlockAndUpdate(pos, state.setValue(POWERED, next));
                level.playSound(null, pos, SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.BLOCKS, 0.7f, next ? 1.4f : 0.8f);
                player.displayClientMessage(Component.literal(next ? "§a[Терминал Aperture] Система загружена" : "§7[Терминал Aperture] Питание отключено"), true);
            } else if (propKind == 1) {
                level.playSound(null, pos, SoundEvents.GENERIC_DRINK, SoundSource.PLAYERS, 0.7f, 1.1f);
                player.displayClientMessage(Component.literal("§6[Aperture] Бодрящий кофе «Заряд науки»"), true);
            } else {
                if (player.getItemInHand(hand).is(FStopMod.APERTURE_WRENCH)) {
                    int nextNote = (state.getValue(NOTE_ID) + 1) % 12;
                    level.setBlockAndUpdate(pos, state.setValue(NOTE_ID, nextNote));
                    level.playSound(null, pos, SoundEvents.BOOK_PAGE_TURN, SoundSource.BLOCKS, 0.8f, 1.3f);
                    player.displayClientMessage(Component.literal("§b[Мультитул] Выбрана страница #" + (nextNote + 1) + " из 12"), true);
                } else {
                    int id = state.getValue(NOTE_ID);
                    level.playSound(null, pos, SoundEvents.BOOK_PAGE_TURN, SoundSource.BLOCKS, 0.8f, 1.0f);
                    player.displayClientMessage(Component.literal(NOTES[id]), true);
                }
            }
        }
        return InteractionResult.SUCCESS;
    }
}
