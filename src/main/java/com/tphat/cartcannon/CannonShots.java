package com.tphat.cartcannon;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.vehicle.TntMinecartEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/** Theo doi cac minecart TNT duoc ban ra va gay no khi cham dat/tuong. */
public final class CannonShots {
    public static final float EXPLOSION_POWER = 4.0f; // bang TNT thuong
    private static final int MAX_FLIGHT_TICKS = 100;
    private static final int MIN_FLIGHT_TICKS = 3;

    private record Shot(TntMinecartEntity cart, PlayerEntity owner, ServerWorld world, int[] age) {}

    private static final List<Shot> SHOTS = new ArrayList<>();

    private CannonShots() {}

    public static void track(TntMinecartEntity cart, PlayerEntity owner, ServerWorld world) {
        SHOTS.add(new Shot(cart, owner, world, new int[]{0}));
    }

    public static void init() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            Iterator<Shot> it = SHOTS.iterator();
            while (it.hasNext()) {
                Shot s = it.next();
                TntMinecartEntity c = s.cart();
                if (c.isRemoved()) {
                    it.remove();
                    continue;
                }
                s.age()[0]++;
                int age = s.age()[0];
                s.world().spawnParticles(ParticleTypes.SMOKE, c.getX(), c.getY() + 0.5, c.getZ(),
                        2, 0.1, 0.1, 0.1, 0.01);
                boolean hit = age >= MIN_FLIGHT_TICKS
                        && (c.isOnGround() || c.horizontalCollision || c.verticalCollision);
                if (hit || age >= MAX_FLIGHT_TICKS) {
                    double x = c.getX(), y = c.getY() + 0.5, z = c.getZ();
                    c.discard();
                    s.world().createExplosion(s.owner(), x, y, z, EXPLOSION_POWER,
                            World.ExplosionSourceType.TNT);
                    it.remove();
                }
            }
        });
    }
}
