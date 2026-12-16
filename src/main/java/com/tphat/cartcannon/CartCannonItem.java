package com.tphat.cartcannon;

import net.minecraft.block.BlockState;
import net.minecraft.item.Item;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class CartCannonItem extends Item {
    public CartCannonItem(Settings settings) {
        super(settings);
    }

    @Override
    public ActionResult useOnBlock(ItemUsageContext context) {
        World world = context.getWorld();
        BlockPos pos = context.getBlockPos();
        BlockState state = world.getBlockState(pos);
        if (!state.isIn(BlockTags.RAILS)) {
            return ActionResult.FAIL;
        }
        if (world instanceof ServerWorld) {
            CartCannonEntity cart = new CartCannonEntity(CartCannonMod.CART_CANNON_ENTITY, world);
            cart.setPosition(pos.getX() + 0.5, pos.getY() + 0.0625, pos.getZ() + 0.5);
            world.spawnEntity(cart);
            context.getStack().decrementUnlessCreative(1, context.getPlayer());
        }
        return ActionResult.SUCCESS;
    }
}
