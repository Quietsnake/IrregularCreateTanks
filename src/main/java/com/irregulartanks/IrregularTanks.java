package com.irregulartanks;

import com.simibubi.create.AllBlockEntityTypes;
import com.simibubi.create.content.fluids.tank.FluidTankBlockEntity;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/**
 * Entry point for Irregular Tanks.
 *
 * <p>Registers a fluid-handler capability for Create's fluid tanks that
 * resolves the tank's connected {@link TankNetwork} (or builds one on
 * demand), so all tanks in a connected structure share a single fluid
 * inventory.</p>
 */
@Mod(IrregularTanks.MOD_ID)
public final class IrregularTanks {

    public static final String MOD_ID = "irregulartanks";

    public IrregularTanks(IEventBus bus) {
        bus.addListener(EventPriority.HIGHEST, IrregularTanks::register);
    }

    private static void register(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(
                Capabilities.FluidHandler.BLOCK,
                (BlockEntityType) AllBlockEntityTypes.FLUID_TANK.get(),
                IrregularTanks::handler);
    }

    private static IFluidHandler handler(FluidTankBlockEntity tank, Direction side) {
        if (tank.isRemoved() || !tank.hasLevel()) {
            return null;
        }
        TankNetwork network = ((TankNode) tank).irregularTanks$network();
        return network == null ? TankNetwork.connect(tank) : network;
    }
}