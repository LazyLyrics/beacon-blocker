package com.lazylyrics.beaconblocker.mixin;

import com.lazylyrics.beaconblocker.BeaconBlockerConfig;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BeaconBeamBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.List;

@Mixin(BeaconBlockEntity.class)
public class BeaconBlockEntityMixin {

    // Vanilla applyEffects() runs every 4 seconds server-side. Searches an AABB
    // stretching to the top of the world, so all players above the beacon get effects.
    // Intercept getEntitiesOfClass() and filter out players above tinted glass.
    // Filtering the player list is cleaner than trying to reshape the AABB.

    @Redirect(
        method = "applyEffects",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/level/Level;getEntitiesOfClass(Ljava/lang/Class;Lnet/minecraft/world/phys/AABB;)Ljava/util/List;"
        )
    )
    // applyEffects is private static so this must also be static.
    // @Local captures worldPosition from applyEffects()'s own args — needed to scan upward from the beacon.
    private static <T extends Player> List<T> filterPlayersBelowGlass(
            Level level,
            Class<T> cls,
            AABB bb,
            @Local(argsOnly = true) BlockPos worldPosition) {

        List<T> players = level.getEntitiesOfClass(cls, bb);

        if (!BeaconBlockerConfig.capEffectHeight) return players;

        // Scan upward for tinted glass.
        int glassY = Integer.MAX_VALUE;
        for (int y = worldPosition.getY() + 1; y <= level.getMaxY(); y++) {
            BlockState block = level.getBlockState(worldPosition.atY(y));

            if (block.isAir()) continue;

            if (block.is(Blocks.TINTED_GLASS)) {
                glassY = y;
                break;
            }

            // Solid non-glass block — beam was already stopped before tinted glass.
            if (!(block.getBlock() instanceof BeaconBeamBlock)) break;
        }

        if (glassY == Integer.MAX_VALUE) return players;

        // getBlockY() = feet position rounded to block Y.
        final int cap = glassY;
        return players.stream()
                .filter(p -> p.getBlockY() < cap)
                .toList();
    }
}