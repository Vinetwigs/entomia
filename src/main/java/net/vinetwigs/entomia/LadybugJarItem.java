package net.vinetwigs.entomia;

import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;

public class LadybugJarItem extends Item {
    public LadybugJarItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null) return InteractionResult.PASS;
        if (context.getLevel() instanceof ServerLevel level) {
            Ladybug ladybug = Entomia.LADYBUG.get().spawn(level, context.getItemInHand(), player,
                    context.getClickedPos().relative(context.getClickedFace()), MobSpawnType.BUCKET, true, false);
            if (ladybug == null) return InteractionResult.FAIL;
            ladybug.setPersistenceRequired();
            ladybug.setYellow(context.getItemInHand().has(DataComponents.CUSTOM_MODEL_DATA));
            player.setItemInHand(context.getHand(),
                    ItemUtils.createFilledResult(context.getItemInHand(), player, new ItemStack(Items.GLASS_BOTTLE)));
        }
        return InteractionResult.sidedSuccess(context.getLevel().isClientSide);
    }
}
