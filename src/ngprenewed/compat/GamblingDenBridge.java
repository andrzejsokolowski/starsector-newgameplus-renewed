package ngprenewed.compat;

import gamblingden.economy.TokenBank;

/**
 * Talks to Gambling Den (1.3.0). Only loaded when that mod is enabled, so the game never
 * looks for its classes otherwise.
 */
public final class GamblingDenBridge {

    private GamblingDenBridge() {
    }

    public static void addTokens(int amount) {
        TokenBank.addTokens(amount);
    }
}
