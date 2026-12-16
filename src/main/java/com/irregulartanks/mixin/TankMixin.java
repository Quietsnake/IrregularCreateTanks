package com.irregulartanks.mixin;

import com.irregulartanks.TankNetwork;
import com.irregulartanks.TankNode;
import com.simibubi.create.content.fluids.tank.FluidTankBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Hooks Create's {@link FluidTankBlockEntity} so tanks can participate in
 * {@link TankNetwork}s:
 *
 * <ul>
 *   <li>stores the network the tank belongs to ({@link TankNode}),</li>
 *   <li>settles (rebalances) the network on every server-side controller
 *       tick,</li>
 *   <li>raises the per-block capacity to {@link TankNetwork#BLOCK_CAPACITY},</li>
 *   <li>rebuilds connectivity whenever the tank is initialized, its
 *       connectivity is updated, or its capability is refreshed.</li>
 * </ul>
 */
@Mixin(value = FluidTankBlockEntity.class, remap = false)
class TankMixin implements TankNode {

    @Unique
    private TankNetwork irregularTanks$network;

    @Override
    public TankNetwork irregularTanks$network() {
        return this.irregularTanks$network;
    }

    @Override
    public void irregularTanks$attach(TankNetwork network) {
        this.irregularTanks$network = network;
    }

    @Inject(method = "tick", at = @At("RETURN"))
    private void irregularTanks$settle(CallbackInfo ci) {
        FluidTankBlockEntity tank = (FluidTankBlockEntity) (Object) this;
        if (tank.getLevel().isClientSide || !tank.isController() || tank.boiler.isActive()) {
            return;
        }
        if (this.irregularTanks$network == null && tank.getClass() == FluidTankBlockEntity.class) {
            TankNetwork.connect(tank);
        }
        if (this.irregularTanks$network != null) {
            this.irregularTanks$network.settle();
        }
    }

    @Inject(method = "getCapacityMultiplier", at = @At("HEAD"), cancellable = true)
    private static void irregularTanks$capacity(CallbackInfoReturnable<Integer> cir) {
        cir.setReturnValue(TankNetwork.BLOCK_CAPACITY);
    }

    @Inject(method = {"initialize", "updateConnectivity", "refreshCapability"}, at = @At("HEAD"))
    private void irregularTanks$reconnect(CallbackInfo ci) {
        TankNetwork.changed((FluidTankBlockEntity) (Object) this);
    }
}