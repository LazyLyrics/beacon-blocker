package com.lazylyrics.beaconblocker.mixin;

import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.BeaconBeamBlock;
import net.minecraft.world.level.block.TintedGlassBlock;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;

// TintedGlassBlock doesn't implement BeaconBeamBlock in vanilla, so the beacon scan
// treats it as opaque — stops beam and effects below it.
// Adding the interface here makes the scan treat it like stained glass: passes through,
// beam and effects continue above.

@Mixin(TintedGlassBlock.class)
public abstract class TintedGlassBlockMixin implements BeaconBeamBlock {

    // Required by BeaconBeamBlock. WHITE = no colour tint added to the beam.
    // Never actually renders — BeaconRendererMixin stops the beam below tinted glass —
    // but WHITE is semantically correct if it ever did.
    @Override
    @NotNull
    public DyeColor getColor() {
        return DyeColor.WHITE;
    }
}