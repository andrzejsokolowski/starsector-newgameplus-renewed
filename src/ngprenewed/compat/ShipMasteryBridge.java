package ngprenewed.compat;

import com.fs.starfarer.api.combat.ShipHullSpecAPI;
import shipmastery.ShipMastery;

/**
 * Talks to Ship Mastery System (1.3.0). Only loaded when that mod is enabled, so the game never
 * looks for its classes otherwise.
 */
public final class ShipMasteryBridge {

    private ShipMasteryBridge() {
    }

    /** Mastery XP for one hull type, given the way that mod's own Knowledge Construct gives it. */
    public static void addXp(ShipHullSpecAPI hull, int amount) {
        ShipMastery.addPlayerMasteryPoints(hull, amount, false, false, ShipMastery.MasteryGainSource.ITEM);
    }
}
