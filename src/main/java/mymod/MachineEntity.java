package mymod;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class MachineEntity extends BlockEntity {
    int fuel;

    public MachineEntity(BlockPos pos, BlockState state) {
        super(DrillMod.MACHINE, pos, state);
    }

    static void tick(Level level, BlockPos pos, BlockState state, MachineEntity m) {
        if (m.fuel <= 0 || level.getGameTime() % 20 != 0 || level.hasNeighborSignal(pos)) return;
        boolean worked = ((MachineBlock) state.getBlock()).drill
                ? drill((ServerLevel) level, pos) : chop((ServerLevel) level, pos);
        if (worked) {
            m.fuel--;
            m.setChanged();
        }
    }

    // Бур: шахта 3x3 под машиной, по одному блоку в секунду
    private static boolean drill(ServerLevel level, BlockPos pos) {
        for (int y = pos.getY() - 1; y >= level.getMinY(); y--) {
            for (int x = -1; x <= 1; x++) {
                for (int z = -1; z <= 1; z++) {
                    BlockPos p = new BlockPos(pos.getX() + x, y, pos.getZ() + z);
                    BlockState s = level.getBlockState(p);
                    if (s.isAir() || s.getBlock() instanceof LiquidBlock || s.hasBlockEntity()
                            || s.getDestroySpeed(level, p) < 0) continue;
                    harvest(level, pos, p, s);
                    return true;
                }
            }
        }
        return false;
    }

    // Лесопилка: рубит бревна в радиусе 4 и сажает саженец на место ствола
    private static boolean chop(ServerLevel level, BlockPos pos) {
        for (BlockPos p : BlockPos.betweenClosed(pos.offset(-4, 0, -4), pos.offset(4, 20, 4))) {
            BlockState s = level.getBlockState(p);
            if (!s.is(BlockTags.LOGS)) continue;
            harvest(level, pos, p, s);
            if (level.getBlockState(p.below()).is(BlockTags.DIRT)) {
                Identifier log = BuiltInRegistries.BLOCK.getKey(s.getBlock());
                Block sapling = BuiltInRegistries.BLOCK.getValue(Identifier.fromNamespaceAndPath(
                        log.getNamespace(), log.getPath().replace("_log", "_sapling")));
                if (sapling.defaultBlockState().is(BlockTags.SAPLINGS))
                    level.setBlockAndUpdate(p, sapling.defaultBlockState());
            }
            return true;
        }
        return false;
    }

    // Добыча идет в сундук над машиной, остальное выпадает сверху
    private static void harvest(ServerLevel level, BlockPos machine, BlockPos target, BlockState state) {
        Container chest = HopperBlockEntity.getContainerAt(level, machine.above());
        for (ItemStack drop : Block.getDrops(state, level, target, null)) {
            ItemStack rest = chest == null ? drop : HopperBlockEntity.addItem(null, chest, drop, Direction.DOWN);
            if (!rest.isEmpty()) Block.popResource(level, machine.above(), rest);
        }
        level.destroyBlock(target, false);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("fuel", fuel);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        fuel = input.getIntOr("fuel", 0);
    }
}
