package mymod;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;

public class DrillMod implements ModInitializer {
    public static Block DRILL, SAWMILL;
    public static BlockEntityType<MachineEntity> MACHINE;

    @Override
    public void onInitialize() {
        DRILL = register("drill", true);
        SAWMILL = register("sawmill", false);
        MACHINE = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id("machine"),
                FabricBlockEntityTypeBuilder.create(MachineEntity::new, DRILL, SAWMILL).build());
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS).register(e -> {
            e.accept(DRILL);
            e.accept(SAWMILL);
        });
    }

    static Identifier id(String name) {
        return Identifier.fromNamespaceAndPath("drillmod", name);
    }

    private static Block register(String name, boolean drill) {
        Block block = Registry.register(BuiltInRegistries.BLOCK, id(name), new MachineBlock(
                BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK)
                        .setId(ResourceKey.create(Registries.BLOCK, id(name))), drill));
        Registry.register(BuiltInRegistries.ITEM, id(name), new BlockItem(block, new Item.Properties()
                .setId(ResourceKey.create(Registries.ITEM, id(name))).useBlockDescriptionPrefix()));
        return block;
    }
}
