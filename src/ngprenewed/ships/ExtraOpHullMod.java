package ngprenewed.ships;

import com.fs.starfarer.api.campaign.CampaignUIAPI.CoreUITradeMode;
import com.fs.starfarer.api.campaign.econ.MarketAPI;
import com.fs.starfarer.api.combat.BaseHullMod;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.ShipAPI.HullSize;

/**
 * Extra Ordnance Points ({@link ShipItems#OP_MOD}): a hull mod with a negative OP cost, so the ship has that
 * many more points to spend.
 *
 * <p>It is a normal hull mod, not a permanent one: the game never counts the OP cost of a permanent hull
 * mod. The refit screen, Strip and autofit cannot take it off, because {@link #canBeAddedOrRemovedNow}
 * is false.</p>
 */
public class ExtraOpHullMod extends BaseHullMod {

    @Override
    public boolean isApplicableToShip(ShipAPI ship) {
        return true;
    }

    @Override
    public boolean canBeAddedOrRemovedNow(ShipAPI ship, MarketAPI marketOrNull, CoreUITradeMode mode) {
        return false;
    }

    @Override
    public String getCanNotBeInstalledNowReason(ShipAPI ship, MarketAPI marketOrNull, CoreUITradeMode mode) {
        return "Added by Legacy Station. Cannot be removed.";
    }

    @Override
    public String getDescriptionParam(int index, HullSize hullSize) {
        return index == 0 ? String.valueOf(ShipItems.extraOp(hullSize)) : null;
    }
}
