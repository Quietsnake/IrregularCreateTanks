package com.irregulartanks.mixin;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.api.connectivity.ConnectivityHandler;
import com.simibubi.create.content.fluids.tank.FluidTankCTBehaviour;
import com.simibubi.create.content.fluids.tank.FluidTankModel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Makes fluid tanks render connection overlays only against directly
 * adjacent fluid tanks, instead of following Create's general connectivity
 * rules. Affects both the block model data and the connected-texture
 * behaviour.
 */
@Mixin(value = { FluidTankCTBehaviour.class, FluidTankModel.class }, remap = false)
class TankTextureMixin {

    @Redirect(
            method = {"connectsTo", "gatherModelData"},
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/simibubi/create/api/connectivity/ConnectivityHandler;"
                            + "isConnected(Lnet/minecraft/world/level/BlockGetter;"
                            + "Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/BlockPos;)Z"))
    private boolean irregularTanks$connectFaces(BlockGetter world, BlockPos pos, BlockPos other) {
        if (!AllBlocks.FLUID_TANK.has(world.getBlockState(pos))) {
            return ConnectivityHandler.isConnected(world, pos, other);
        }
        return pos.distManhattan(other) == 1 && AllBlocks.FLUID_TANK.has(world.getBlockState(other));
    }
}