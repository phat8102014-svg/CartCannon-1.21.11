package com.tphat.cartcannon;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.ActionResult;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;

public class CartCannonMod implements ModInitializer {
    public static final String MOD_ID = "cartcannon";

    public static final RegistryKey<EntityType<?>> CART_CANNON_ENTITY_KEY =
            RegistryKey.of(RegistryKeys.ENTITY_TYPE, Identifier.of(MOD_ID, "cart_cannon"));
    public static final RegistryKey<Item> CART_CANNON_ITEM_KEY =
            RegistryKey.of(RegistryKeys.ITEM, Identifier.of(MOD_ID, "cart_cannon"));

    public static final EntityType<CartCannonEntity> CART_CANNON_ENTITY = Registry.register(
            Registries.ENTITY_TYPE, CART_CANNON_ENTITY_KEY,
            EntityType.Builder.<CartCannonEntity>create(CartCannonEntity::new, SpawnGroup.MISC)
                    .dimensions(0.98f, 0.7f)
                    .maxTrackingRange(8)
                    .build(CART_CANNON_ENTITY_KEY));

    public static final Item CART_CANNON_ITEM = Registry.register(
            Registries.ITEM, CART_CANNON_ITEM_KEY,
            new CartCannonItem(new Item.Settings().registryKey(CART_CANNON_ITEM_KEY).maxCount(1)
                    .component(DataComponentTypes.ITEM_NAME,
                            Text.literal("Cart Cannon").formatted(Formatting.RED))));

    @Override
    public void onInitialize() {
        CannonShots.init();
        // Ngoi tren cart cannon + chuot phai bang can cau ca rot = ban
        UseItemCallback.EVENT.register((player, world, hand) -> {
            ItemStack stack = player.getStackInHand(hand);
            if (stack.isOf(Items.CARROT_ON_A_STICK)
                    && player.getVehicle() instanceof CartCannonEntity cart) {
                if (!world.isClient()) {
                    cart.tryFire(player);
                }
                return ActionResult.SUCCESS;
            }
            return ActionResult.PASS;
        });
    }
}
