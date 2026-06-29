package com.lazylyrics.beaconblocker.client;

// Need to store capHeight on BeaconRenderState without editing it directly.
// BeaconRenderStateMixin adds the field at runtime; this interface exposes it so
// other classes can access it without compiler errors.
// Cast any BeaconRenderState to BeaconRenderStateCap and the methods will be there.
public interface BeaconRenderStateCap {
    int beaconblocker_getCapHeight();
    void beaconblocker_setCapHeight(int height);
}
