package ngprenewed.compat;

import kaysaar.uaf.keycardshop.scripts.KeycardManager;

/**
 * Talks to United Aurora Federation's Keycard Exchange (1.3.0). Only loaded when that mod is enabled, so the game never
 * looks for its classes otherwise.
 */
public final class UafBridge {

    private UafBridge() {
    }

    /** Confectionery Coins, the money of the Keycard Exchange. The save keeps them. */
    public static void addCoins(int amount) {
        KeycardManager.getInstance().addPoints(amount);
    }
}
