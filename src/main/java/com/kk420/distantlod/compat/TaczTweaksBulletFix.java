package com.kk420.distantlod.compat;

import com.bawnorton.mixinsquared.api.MixinCanceller;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Set;

/**
 * For the TaCZ Tweaks mod: turns off its replacement bullet hit detection ("raytracer") so bullets use TaCZ's own.
 * In TaCZ Tweaks 3.0.0-alpha.12 that raytracer made hits register on things the player wasn't aiming at, depending on
 * the distance. This cancels the raytracer's mixins and the few TaCZ Tweaks mixins that rely on it (bullet sounds
 * from data packs, and its Sable bullet compatibility, which TaCZ 1.2.0-hotfix already provides itself).
 * Everything else in TaCZ Tweaks keeps working. Registered through MixinSquared's service file, and controlled by
 * taczTweaksUseTaczHitDetection in config/narrowlod-common.toml (read here because this runs before configs load).
 */
public final class TaczTweaksBulletFix implements MixinCanceller {
    private static final Logger LOG = LoggerFactory.getLogger("NarrowLOD");
    private static final String PKG = "me.muksc.tacztweaks.mixin.";
    private static final Set<String> CANCEL = Set.of(
            PKG + "feature.raytracer.BlockRayTraceMixin",
            PKG + "feature.raytracer.ClipContextMixin",
            PKG + "feature.raytracer.EntityKineticBulletMixin",
            PKG + "feature.datapack.bullet_sounds.EntityKineticBulletMixin",
            PKG + "feature.datapack.bullet_sounds.ModernKineticGunScriptAPIMixin",
            PKG + "feature.general.compatibility.sable.BlockGetterMixinMixin",
            PKG + "feature.general.compatibility.sable.BulletHoleParticleMixin",
            PKG + "feature.general.compatibility.sable.EntityKineticBulletMixin",
            PKG + "feature.general.compatibility.sable.EntityUtilMixin");

    private final boolean enabled = readEnabled();
    private boolean announced;

    @Override
    public boolean shouldCancel(List<String> targetClassNames, String mixinClassName) {
        if (!enabled || !CANCEL.contains(mixinClassName)) return false;
        if (!announced) {
            announced = true;
            LOG.info("For the TaCZ Tweaks mod: turning off its replacement bullet hit detection so bullets use TaCZ's own "
                    + "(taczTweaksUseTaczHitDetection in narrowlod-common.toml)");
        }
        return true;
    }

    private static boolean readEnabled() {
        try {
            Path dir;
            try {
                dir = net.neoforged.fml.loading.FMLPaths.CONFIGDIR.get();
            } catch (Throwable t) {
                dir = Paths.get("config");
            }
            Path file = dir.resolve("narrowlod-common.toml");
            if (!Files.isRegularFile(file)) return true;
            for (String raw : Files.readAllLines(file, StandardCharsets.UTF_8)) {
                String line = raw.trim();
                if (line.startsWith("taczTweaksUseTaczHitDetection")) {
                    int eq = line.indexOf('=');
                    if (eq >= 0) return !line.substring(eq + 1).trim().startsWith("false");
                }
            }
        } catch (Throwable t) {
            LOG.warn("Couldn't read narrowlod-common.toml; keeping the TaCZ Tweaks bullet fix on", t);
        }
        return true;
    }
}
