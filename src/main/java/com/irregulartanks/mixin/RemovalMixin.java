package com.irregulartanks.mixin;

import com.irregulartanks.TankNetwork;
import com.simibubi.create.content.fluids.tank.FluidTankBlockEntity;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Detaches a tank from its {@link TankNetwork} as soon as the block entity
 * is marked removed, so networks never keep references to dead tanks.
 */
@Mixin(value = SmartBlockEntity.class, remap = false)
class RemovalMixin {

    @Inject(method = "setRemoved", at = @At("HEAD"))
    private void irregularTanks$disconnect(CallbackInfo ci) {
        // 'this' is the target class at runtime; the compiler needs an unrelated-type cast.
        if (((Object) this) instanceof FluidTankBlockEntity tank) {
            TankNetwork.detach(tank);
        }
    }
}