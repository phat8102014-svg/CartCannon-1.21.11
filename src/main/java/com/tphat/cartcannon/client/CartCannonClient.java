package com.tphat.cartcannon.client;

import com.tphat.cartcannon.CartCannonMod;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.render.entity.MinecartEntityRenderer;
import net.minecraft.client.render.entity.model.EntityModelLayers;

public class CartCannonClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(CartCannonMod.CART_CANNON_ENTITY,
                ctx -> new MinecartEntityRenderer(ctx, EntityModelLayers.MINECART));
    }
}
