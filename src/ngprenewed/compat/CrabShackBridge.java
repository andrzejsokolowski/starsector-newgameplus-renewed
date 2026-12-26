package ngprenewed.compat;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.rules.MemoryAPI;

/**
 * Crab Shack's fishing level (1.3.0). That mod keeps it as a plain number in the player's memory
 * (cs_fishingStuff.playerFishingLevelKey, highest level 10), so none of its classes are needed.
 */
public final class CrabShackBridge {

    private static final String LEVEL_KEY = "$cs_playerFishingLevel";
    private static final int MAX_LEVEL = 10;

    private CrabShackBridge() {
    }

    private static int level(MemoryAPI memory) {
        return memory.contains(LEVEL_KEY) ? memory.getInt(LEVEL_KEY) : 0;
    }

    public static boolean atMaxLevel() {
        return level(Global.getSector().getPlayerMemoryWithoutUpdate()) >= MAX_LEVEL;
    }

    public static void addLevels(int levels) {
        MemoryAPI memory = Global.getSector().getPlayerMemoryWithoutUpdate();
        memory.set(LEVEL_KEY, Math.min(MAX_LEVEL, level(memory) + levels));
    }
}
