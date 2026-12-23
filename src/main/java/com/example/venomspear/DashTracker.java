package com.example.venomspear;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

/** Follows dashing players and poisons whatever they pass through. */
public final class DashTracker {
    private static final int DASH_TICKS = 12;
    private static final int POISON_TICKS = 100; // 5 seconds
    private static final int POISON_LEVEL = 1;   // 0 = Poison I, 1 = Poison II

    private static final Map<UUID, Dash> DASHES = new HashMap<>();

    private static final class Dash {
        Vec3d last;
        int ticksLeft = DASH_TICKS;

        Dash(Vec3d start) {
            last = start;
        }
    }

    public static void start(ServerPlayerEntity player) {
        DASHES.put(player.getUuid(), new Dash(player.getBoundingBox().getCenter()));
    }

    public static void tick(MinecraftServer server) {
        Iterator<Map.Entry<UUID, Dash>> it = DASHES.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<UUID, Dash> entry = it.next();
            Dash dash = entry.getValue();
            ServerPlayerEntity player = server.getPlayerManager().getPlayer(entry.getKey());
            if (player == null || !player.isAlive()) {
                it.remove();
                continue;
            }

            Vec3d now = player.getBoundingBox().getCenter();
            // Skip huge jumps (teleports, portals)
            if (now.squaredDistanceTo(dash.last) < 100) {
                Box path = player.getBoundingBox().stretch(dash.last.subtract(now)).expand(0.5);
                for (LivingEntity target : player.getEntityWorld().getEntitiesByClass(
                        LivingEntity.class, path, e -> e != player && e.isAlive() && !e.isSpectator())) {
                    Box hitbox = target.getBoundingBox().expand(0.6);
                    boolean passed = hitbox.contains(now) || hitbox.raycast(dash.last, now).isPresent();
                    boolean allowed = !(target instanceof PlayerEntity other) || player.shouldDamagePlayer(other);
                    if (passed && allowed) {
                        target.addStatusEffect(
                                new StatusEffectInstance(StatusEffects.POISON, POISON_TICKS, POISON_LEVEL), player);
                    }
                }
            }

            dash.last = now;
            if (--dash.ticksLeft <= 0) {
                it.remove();
            }
        }
    }
}
