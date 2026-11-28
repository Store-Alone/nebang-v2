package com.example.autochop;

import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

/**
 * Area kotak yang dibentuk dari radius depan/belakang/kiri/kanan relatif terhadap pemain
 * (posisi dan arah hadap saat START). Tinggi: semua ketinggian di sekitar pemain.
 */
public final class AreaSelection {
    public static final int BELOW = 32;
    public static final int ABOVE = 64;

    private final int minX, maxX, minY, maxY, minZ, maxZ;
    private final BlockPos center;

    private AreaSelection(BlockPos center, int minX, int maxX, int minY, int maxY, int minZ, int maxZ) {
        this.center = center;
        this.minX = minX;
        this.maxX = maxX;
        this.minY = minY;
        this.maxY = maxY;
        this.minZ = minZ;
        this.maxZ = maxZ;
    }

    public static AreaSelection around(ClientPlayerEntity p, ClientWorld w,
                                       int left, int right, int front, int back) {
        BlockPos c = p.getBlockPos();
        Direction f = p.getHorizontalFacing();
        Direction r = f.rotateYClockwise();

        int[] fs = {front, -back};
        int[] rs = {right, -left};
        int mnX = Integer.MAX_VALUE, mxX = Integer.MIN_VALUE;
        int mnZ = Integer.MAX_VALUE, mxZ = Integer.MIN_VALUE;
        for (int a : fs) {
            for (int b : rs) {
                int x = c.getX() + f.getOffsetX() * a + r.getOffsetX() * b;
                int z = c.getZ() + f.getOffsetZ() * a + r.getOffsetZ() * b;
                mnX = Math.min(mnX, x);
                mxX = Math.max(mxX, x);
                mnZ = Math.min(mnZ, z);
                mxZ = Math.max(mxZ, z);
            }
        }

        int bottom = w.getBottomY();
        int top = bottom + w.getHeight() - 1;
        int mnY = Math.max(bottom, c.getY() - BELOW);
        int mxY = Math.min(top, c.getY() + ABOVE);
        return new AreaSelection(c, mnX, mxX, mnY, mxY, mnZ, mxZ);
    }

    public BlockPos center() { return center; }

    public int minX() { return minX; }
    public int maxX() { return maxX; }
    public int minY() { return minY; }
    public int maxY() { return maxY; }
    public int minZ() { return minZ; }
    public int maxZ() { return maxZ; }

    public String describe() {
        return "X " + minX + ".." + maxX + ", Z " + minZ + ".." + maxZ
                + ", Y " + minY + ".." + maxY;
    }
}
