package com.irregulartanks;

import net.minecraft.world.item.Item;

/**
 * The tank wrench. Right-clicking a tank with this item flips the tank's face
 * plates between connection-overlay mode and fill-gauge mode. The interaction
 * itself is handled by {@link TankBlock#useItemOn}; this class only exists so the
 * item can be recognised, textured and crafted.
 */
public class TankWrenchItem extends Item {
    public TankWrenchItem(Properties properties) {
        super(properties);
    }
}