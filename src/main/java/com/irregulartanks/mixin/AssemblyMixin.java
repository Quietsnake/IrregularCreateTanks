package com.irregulartanks.mixin;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.api.connectivity.ConnectivityHandler;
import com.simibubi.create.content.fluids.tank.FluidTankBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Optional integration with Sable (assembly movement). Before a structure
 * is moved, every fluid tank in the moved region is split off from its
 * network so the network is rebuilt correctly at the new location.
 *
 * <p>Marked {@code @Pseudo} because Sable is an optional dependency; the
 * mixin is simply skipped when it is not installed.</p>
 */
@Pseudo
@Mixin(targets = "dev.ryanhcode.sable.api.SubLevelAssemblyHelper", remap = false)
class AssemblyMixin {

    @Inject(method = "moveBlocks", at = @At("HEAD"))
    private static void irregularTanks$splitBeforeMove(ServerLevel level, @Coerce Object transform,
                                                       Iterable<BlockPos> positions, CallbackInfo ci) {
        for (BlockPos pos : positions) {
            if (!AllBlocks.FLUID_TANK.has(level.getBlockState(pos))) {
                continue;
            }
            BlockEntity blockEntity = level.getBlockEntity(pos);
            if (blockEntity instanceof FluidTankBlockEntity tank) {
                // FluidTankBlockEntity implements IMultiBlockEntityContainer$Fluid, which
                // extends IMultiBlockEntityContainer, so it satisfies splitMulti's bounds.
                ConnectivityHandler.splitMulti(tank);
            }
        }
    }
}