package com.example.venomspear;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class VenomSpearItem extends Item {
    private static final double DASH_POWER = 2.5;   // higher = longer dash
    private static final int COOLDOWN_TICKS = 100;  // 20 ticks = 1 second

    public VenomSpearItem(Settings settings) {
        super(settings);
    }

    @Override
    public ActionResult use(World world, PlayerEntity user, Hand hand) {
        // Not crouching: behave like a normal spear
        if (!user.isSneaking()) {
            return super.use(world, user, hand);
        }

        if (user instanceof ServerPlayerEntity player) {
            ItemStack stack = player.getStackInHand(hand);
            Vec3d look = player.getRotationVector();
            double lift = Math.max(-0.2, Math.min(0.6, look.y)) + 0.25;
            Vec3d flat = new Vec3d(look.x, 0, look.z).normalize().multiply(DASH_POWER);

            player.setVelocity(flat.x, lift, flat.z);
            player.networkHandler.sendPacket(new EntityVelocityUpdateS2CPacket(player));
            DashTracker.start(player);

            player.getItemCooldownManager().set(stack, COOLDOWN_TICKS);
            stack.damage(1, player, hand);
            world.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.ENTITY_ENDER_DRAGON_FLAP, SoundCategory.PLAYERS, 1.0F, 1.6F);
        }
        return ActionResult.SUCCESS;
    }
}
