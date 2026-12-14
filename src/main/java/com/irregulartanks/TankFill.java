package com.irregulartanks;

/**
 * The 17 fill stages shown by a tank's gauge window.
 * <p>
 * EMPTY is stage 0; ONE..SIXTEEN are stages 1..16. The blockstate JSON refers to
 * these by their lowercased name ("empty", "one", ... "sixteen"), and the ordinal
 * is used directly as the gauge texture index.
 */
public enum TankFill {
    EMPTY,
    ONE, TWO, THREE, FOUR, FIVE, SIX, SEVEN, EIGHT,
    NINE, TEN, ELEVEN, TWELVE, THIRTEEN, FOURTEEN, FIFTEEN, SIXTEEN;

    /** Gauge level 0..16 for this stage (same as the ordinal). */
    public int level() {
        return ordinal();
    }
}