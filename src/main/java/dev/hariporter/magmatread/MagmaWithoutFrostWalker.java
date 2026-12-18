package dev.hariporter.magmatread;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;

/** A vanilla hot-floor source with intact type and tags, used only for the marked magma step. */
public final class MagmaWithoutFrostWalker extends DamageSource {
    public MagmaWithoutFrostWalker(DamageSource hotFloor) {
        super(hotFloor.typeHolder(), hotFloor.getDirectEntity(), hotFloor.getEntity(), hotFloor.sourcePositionRaw());
        if (!hotFloor.is(DamageTypes.HOT_FLOOR)) {
            throw new IllegalArgumentException("Scoped replacement requires ordinary hot-floor damage");
        }
    }
}
