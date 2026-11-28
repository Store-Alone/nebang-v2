package com.example.autochop.util;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

public final class BlockBreaker {
    private BlockBreaker() {}

    /**
     * Arahkan kamera (halus) ke block lalu hancurkan dengan kecepatan vanilla (normal, bukan fast).
     * Mengembalikan true kalau tick ini benar-benar memberi progres menghancurkan.
     */
    public static boolean work(MinecraftClient mc, ClientPlayerEntity p, BlockPos pos, float tolerance) {
        Vec3d c = pos.toCenterPos();
        SmoothCamera.aimAt(p, c);
        if (!SmoothCamera.aligned(p, tolerance)) return false;
        Vec3d eye = p.getEyePos();
        Direction side = Direction.getFacing(eye.x - c.x, eye.y - c.y, eye.z - c.z);
        mc.interactionManager.updateBlockBreakingProgress(pos, side);
        p.swingHand(Hand.MAIN_HAND);
        return true;
    }
}
