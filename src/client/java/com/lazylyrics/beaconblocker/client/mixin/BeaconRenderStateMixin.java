package com.lazylyrics.beaconblocker.client.mixin;

import com.lazylyrics.beaconblocker.client.BeaconRenderStateCap;
import net.minecraft.client.renderer.blockentity.state.BeaconRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

// Adds capHeight field to BeaconRenderState and implements BeaconRenderStateCap
// to expose it. Every BeaconRenderState instance carries this field after Mixin runs.
@Mixin(BeaconRenderState.class)
public abstract class BeaconRenderStateMixin implements BeaconRenderStateCap {

    // @Unique namespaces the field to avoid conflicts with other mods or future MC additions.
    // MAX_VALUE = sentinel for "no tinted glass found, don't cap".
    @Unique
    private int beaconBlocker$capHeight = Integer.MAX_VALUE;


    @Override
    public int beaconblocker_getCapHeight() {
        return this.beaconBlocker$capHeight;
    }

    @Override
    public void beaconblocker_setCapHeight(int height) {
        this.beaconBlocker$capHeight = height;
    }
}