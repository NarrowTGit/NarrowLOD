package com.kk420.distantlod;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/**
 * Once per client tick, picks which mobs fall outside the draw budget (the farthest ones).
 * The render check then just looks the mob up in that set, so the per-frame cost stays tiny.
 */
public final class MobBudget {
    private static volatile Set<Entity> hidden = Collections.emptySet();

    // Reused between ticks so the budget itself doesn't create garbage.
    private static final ArrayList<Mob> candidates = new ArrayList<>(512);
    private static double[] distances = new double[512];
    private static Integer[] order = new Integer[512];

    private MobBudget() {}

    public static boolean isHidden(Entity entity) {
        Set<Entity> h = hidden;
        return !h.isEmpty() && h.contains(entity);
    }

    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (!LodConfig.mobBudget || level == null) {
            hidden = Collections.emptySet();
            return;
        }

        Vec3 cam = mc.gameRenderer.getMainCamera().getPosition();
        Entity looking = mc.crosshairPickEntity;
        Entity viewer = mc.getCameraEntity();
        double safe = LodConfig.mobBudgetSafeDistSq;

        candidates.clear();
        for (Entity e : level.entitiesForRendering()) {
            if (!(e instanceof Mob mob)) continue;           // players are never Mobs
            if (mob == looking || mob == viewer) continue;
            if (mob.hasCustomName() || mob.isVehicle() || mob.isPassenger()
                    || mob.isCurrentlyGlowing() || mob.hurtTime > 0) continue;
            if (mob.distanceToSqr(cam) <= safe) continue;
            candidates.add(mob);
        }

        int n = candidates.size();
        int budget = LodConfig.mobBudgetCount;
        if (n <= budget) {
            hidden = Collections.emptySet();
            return;
        }

        if (distances.length < n) {
            distances = new double[n * 2];
            order = new Integer[n * 2];
        }
        for (int i = 0; i < n; i++) {
            distances[i] = candidates.get(i).distanceToSqr(cam);
            order[i] = i;
        }
        final double[] d = distances;
        java.util.Arrays.sort(order, 0, n, (a, b) -> Double.compare(d[a], d[b]));

        Set<Entity> next = Collections.newSetFromMap(new IdentityHashMap<>(n - budget));
        for (int i = budget; i < n; i++) next.add(candidates.get(order[i]));
        hidden = next;
        candidates.clear();
    }
}
