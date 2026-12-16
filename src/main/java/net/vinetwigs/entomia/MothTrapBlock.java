package net.vinetwigs.entomia;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.BlockGetter;

public class MothTrapBlock extends Block {
    public static final int CAPACITY = 4;
    public static final IntegerProperty MOTHS = IntegerProperty.create("moths", 0, CAPACITY);
    private static final VoxelShape SHAPE = Block.box(2, 0, 2, 14, 13, 14);

    public MothTrapBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(MOTHS, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(MOTHS);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        int moths = state.getValue(MOTHS);
        if (moths == 0) return InteractionResult.PASS;
        if (!level.isClientSide) {
            popResource(level, pos.above(), new ItemStack(Entomia.MOTH_ITEM.get(), moths));
            level.setBlockAndUpdate(pos, state.setValue(MOTHS, 0));
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
