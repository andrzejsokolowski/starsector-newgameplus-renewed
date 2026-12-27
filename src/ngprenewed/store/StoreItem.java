package ngprenewed.store;

/** One line of data/campaign/ngp_store_items.csv. */
public final class StoreItem {

    public final String id;
    public final String tab;
    public final String name;
    public final String description;
    /** Price before the LunaLib multiplier. */
    public final int baseCost;
    /** How many one game can buy; -1 means no limit. */
    public final int stock;
    public final String kind;
    public final String target;
    public final int amount;
    public final String icon;
    /**
     * Achievements - Renewed achievement that must be done in the profile before the item shows (1.2.0);
     * "a|b" means either. Empty: always shown.
     */
    public final String requiresAchievement;

    public StoreItem(String id, String tab, String name, String description, int baseCost, int stock,
                     String kind, String target, int amount, String icon) {
        this(id, tab, name, description, baseCost, stock, kind, target, amount, icon, "");
    }

    public StoreItem(String id, String tab, String name, String description, int baseCost, int stock,
                     String kind, String target, int amount, String icon, String requiresAchievement) {
        this.id = id;
        this.tab = tab;
        this.name = name;
        this.description = description;
        this.baseCost = baseCost;
        this.stock = stock;
        this.kind = kind;
        this.target = target;
        this.amount = amount;
        this.icon = icon;
        this.requiresAchievement = requiresAchievement == null ? "" : requiresAchievement;
    }

    public boolean limited() {
        return stock >= 0;
    }

    /** A special item's target is its id, or "id:data" for an item that needs data to work (1.4.0). */
    static String specialId(String target) {
        int colon = target.indexOf(':');
        return colon < 0 ? target : target.substring(0, colon);
    }

    public String specialId() {
        return specialId(target);
    }

    /** The data after the colon, or null when the target is only an id. */
    public String specialData() {
        int colon = target.indexOf(':');
        return colon < 0 ? null : target.substring(colon + 1);
    }
}
