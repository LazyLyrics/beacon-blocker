package com.lazylyrics.beaconblocker.client.mixin;

import com.lazylyrics.beaconblocker.BeaconBlockerConfig;
import com.lazylyrics.beaconblocker.client.BeaconRenderStateCap;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BeaconRenderer;
import net.minecraft.client.renderer.blockentity.state.BeaconRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BeaconBeamBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BeaconRenderer.class)
public class BeaconRendererMixin {

    // -------------------------------------------------------------------------
    // INJECTION 1 — scan for tinted glass, store the cap height on the render state
    // -------------------------------------------------------------------------
    // Injected at RETURN of extract() — vanilla has already populated state.sections by then.
    // Only point in the pipeline where both the world and BeaconRenderState are accessible.
    // Full descriptor needed: extract() is generic, Mixin needs the erased form (T → BlockEntity).
    @Inject(
        method = "extract(Lnet/minecraft/world/level/block/entity/BlockEntity;Lnet/minecraft/client/renderer/blockentity/state/BeaconRenderState;FLnet/minecraft/world/phys/Vec3;)V",
        at = @At("RETURN")
    )
    private static void afterExtract(
            BlockEntity blockEntity,
            BeaconRenderState state,
            float partialTicks,
            Vec3 cameraPosition,
            CallbackInfo ci) {

        if (!BeaconBlockerConfig.capBeamHeight) {
            ((BeaconRenderStateCap) state).beaconblocker_setCapHeight(Integer.MAX_VALUE);
            return;
        }

        Level level = blockEntity.getLevel();
        if (level == null) return;

        BlockPos pos = blockEntity.getBlockPos();
        int capHeight = Integer.MAX_VALUE;

        // Walk upward from the block directly above the beacon.
        // getMaxY() returns the highest valid Y in this world (inclusive).
        for (int y = pos.getY() + 1; y <= level.getMaxY(); y++) {
            BlockState block = level.getBlockState(pos.atY(y));

            if (block.isAir()) continue;

            if (block.is(Blocks.TINTED_GLASS)) {
                // Store as offset from beacon — submit() works in relative coords, not world Y.
                capHeight = y - pos.getY();
                break;
            }

            // Solid block before tinted glass — beam was already stopped, no cap needed.
            if (!(block.getBlock() instanceof BeaconBeamBlock)) {
                break;
            }
        }

        ((BeaconRenderStateCap) state).beaconblocker_setCapHeight(capHeight);
    }

    // -------------------------------------------------------------------------
    // INJECTION 2 — cap the beam height when drawing
    // -------------------------------------------------------------------------
    // Redirects the private submitBeaconBeam(7 args) call inside submit().
    // Can't call the private overload from a redirect, so forward to the public one (10 args)
    // with the same texture and radius values the private version hardcodes.
    // @Local pulls 'state' from submit()'s params to read the cap set in afterExtract().
    @Redirect(
        method = "submit(Lnet/minecraft/client/renderer/blockentity/state/BeaconRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/blockentity/BeaconRenderer;submitBeaconBeam(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;FFIII)V"
        )
    )
    private void capBeamSegment(
            PoseStack poseStack,
            SubmitNodeCollector submitNodeCollector,
            float beamRadiusScale,
            float animationTime,
            int beamStart,
            int height,
            int color,
            @Local(argsOnly = true) BeaconRenderState state) {

        int cap = ((BeaconRenderStateCap) state).beaconblocker_getCapHeight();

        // beamStart = blocks above beacon where this segment starts
        // cap - beamStart = how many blocks of this segment are below the glass
        // clamp [0, height]: 0 if segment fully above glass, original height if no glass
        int cappedHeight = Math.clamp(cap - beamStart, 0, height);

        BeaconRenderer.submitBeaconBeam(
            poseStack,
            submitNodeCollector,
            BeaconRenderer.BEAM_LOCATION, // the beam texture path
            1.0F,                         // scale
            animationTime,
            beamStart,
            cappedHeight,
            color,
            0.2F * beamRadiusScale,       // solid inner beam radius
            0.25F * beamRadiusScale        // outer glow radius
        );
    }
}