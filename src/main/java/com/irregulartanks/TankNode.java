package com.irregulartanks;

/**
 * Marker interface implemented (via mixin) by Create's
 * {@code FluidTankBlockEntity} so tanks can remember the
 * {@link TankNetwork} they belong to.
 */
public interface TankNode {

    /** The network this tank currently belongs to, or {@code null}. */
    TankNetwork irregularTanks$network();

    /** Attach this tank to the given network. */
    void irregularTanks$attach(TankNetwork network);
}