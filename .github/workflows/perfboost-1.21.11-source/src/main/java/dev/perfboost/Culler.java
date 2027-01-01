package dev.perfboost;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.Map;
import java.util.WeakHashMap;

public final class Culler {
    private record Result(boolean hidden, long nextCheck) {}

    private static final Map<Entity, Result> CACHE = new WeakHashMap<>();

    public static boolean shouldHide(Entity e, double x, double y, double z) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || e == mc.getCameraEntity() || e == mc.player || e.isCurrentlyGlowing()) {
            return false;
        }

        int max = e instanceof Player ? Config.PLAYER_DIST
                : e instanceof ItemEntity ? Config.ITEM_DIST
                : Config.ENTITY_DIST;
        AABB box = e.getBoundingBox();
        // Large entities (dragon, ghast) are never culled
        if (box.getSize() > 3.5) return false;

        double distSq = e.distanceToSqr(x, y, z);
        if (distSq > (double) max * max) return true;
        if (!Config.OCCLUSION || distSq < 64) return false;

        long now = mc.level.getGameTime();
        Result r = CACHE.get(e);
        // The second test handles time moving backwards, e.g. after changing worlds
        if (r == null || now >= r.nextCheck() || r.nextCheck() - now > 10) {
            boolean hidden = !visible(mc.level, new Vec3(x, y, z), box.inflate(0.5));
            r = new Result(hidden, now + (hidden ? 2 : 6));
            CACHE.put(e, r);
        }
        return r.hidden();
    }

    /** Visible if the camera can reach the center or any corner of the box. */
    private static boolean visible(Level level, Vec3 eye, AABB b) {
        if (clear(level, eye, b.getCenter())) return true;
        for (int i = 0; i < 8; i++) {
            Vec3 corner = new Vec3(
                    (i & 1) == 0 ? b.minX : b.maxX,
                    (i & 2) == 0 ? b.minY : b.maxY,
                    (i & 4) == 0 ? b.minZ : b.maxZ);
            if (clear(level, eye, corner)) return true;
        }
        return false;
    }

    /** Only fully opaque blocks block the view, so glass and leaves do not. */
    private static boolean clear(Level level, Vec3 from, Vec3 to) {
        return BlockGetter.<Boolean, Level>traverseBlocks(from, to, level,
                (l, pos) -> l.getBlockState(pos).isSolidRender() ? Boolean.FALSE : null,
                l -> Boolean.TRUE);
    }
}
