package com.tphat.cartcannon;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.vehicle.TntMinecartEntity;
import net.minecraft.entity.vehicle.MinecartEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class CartCannonEntity extends MinecartEntity {
    private static final int COOLDOWN_TICKS = 30;
    private static final double SPEED = 1.3;

    public CartCannonEntity(EntityType<? extends MinecartEntity> type, World world) {
        super(type, world);
    }

    @Override
    protected Item getDropItem() {
        return CartCannonMod.CART_CANNON_ITEM;
    }

    @Override
    public ItemStack getPickBlockStack() {
        return new ItemStack(CartCannonMod.CART_CANNON_ITEM);
    }

    /** Goi tren server khi nguoi choi bam chuot phai bang can cau ca rot. */
    public void tryFire(PlayerEntity player) {
        if (!(this.getEntityWorld() instanceof ServerWorld world)) return;
        if (player.getItemCooldownManager().isCoolingDown(player.getMainHandStack())) return;

        boolean creative = player.isCreative();
        if (!creative && !consumeGunpowder(player)) {
            player.sendMessage(Text.literal("Hết thuốc súng!").formatted(Formatting.RED), true);
            return;
        }

        Vec3d look = player.getRotationVec(1.0f);
        Vec3d muzzle = this.getEntityPos().add(0, 1.2, 0).add(look.multiply(1.5));

        // Ban ra mot minecart TNT, no khi cham dat/tuong
        TntMinecartEntity shell = new TntMinecartEntity(EntityType.TNT_MINECART, world);
        shell.setPosition(muzzle.x, muzzle.y, muzzle.z);
        shell.setVelocity(look.multiply(SPEED));
        world.spawnEntity(shell);
        CannonShots.track(shell, player, world);

        world.playSound(null, getBlockPos(), SoundEvents.ENTITY_FIREWORK_ROCKET_BLAST,
                SoundCategory.BLOCKS, 2.0f, 0.6f);
        world.spawnParticles(ParticleTypes.LARGE_SMOKE, muzzle.x, muzzle.y, muzzle.z,
                12, 0.15, 0.15, 0.15, 0.03);

        // Giat lui
        this.setVelocity(this.getVelocity().add(look.multiply(-0.15)));
        player.getItemCooldownManager().set(player.getMainHandStack(), COOLDOWN_TICKS);
    }

    private static boolean consumeGunpowder(PlayerEntity player) {
        var inv = player.getInventory();
        for (int i = 0; i < inv.size(); i++) {
            ItemStack s = inv.getStack(i);
            if (s.isOf(Items.GUNPOWDER)) {
                s.decrement(1);
                return true;
            }
        }
        return false;
    }
}
