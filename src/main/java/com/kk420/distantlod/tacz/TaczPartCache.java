package com.kk420.distantlod.tacz;

import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.stream.Stream;

import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;

/**
 * TaCZ (Timeless and Classics Zero) compatibility.
 * TaCZ rebuilds the list of every player-model part (with nested streams) each frame when it draws your arms.
 * The part tree of a model doesn't change between frames, so the list is kept and refreshed every 100 uses
 * (so models changed by resource packs or EMF are picked up within a second or two).
 * Weak keys: a model that is replaced (resource reload) is forgotten automatically.
 */
public final class TaczPartCache {
    private static final int REFRESH_EVERY = 100;
    private static final Map<PlayerModel<?>, Entry> CACHE = new WeakHashMap<>();

    private record Entry(List<ModelPart> parts, int[] uses) {}

    private TaczPartCache() {}

    public static List<ModelPart> get(PlayerModel<?> model) {
        Entry e = CACHE.get(model);
        if (e == null || ++e.uses()[0] >= REFRESH_EVERY) {
            e = new Entry(build(model), new int[]{0});
            CACHE.put(model, e);
        }
        return e.parts();
    }

    private static List<ModelPart> build(PlayerModel<?> model) {
        return Stream.of(model.head, model.hat, model.body, model.leftArm, model.rightArm,
                        model.leftLeg, model.rightLeg, model.jacket, model.leftSleeve, model.rightSleeve,
                        model.leftPants, model.rightPants)
                .flatMap(ModelPart::getAllParts).distinct().toList();
    }
}
