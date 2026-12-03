package mono;

/**
 * Interface for board items or properties that can be purchased and charge rent.
 */
public interface Purchasable {

    /**
     * Attempts to sell this asset to the given player.
     * - Must check that getOwner() == null and player.getBalance() >= getPrice().
     * - Deducts price from player and assigns player as the new owner.
     * @return true if purchase succeeded, false otherwise.
     */
    boolean buy(Player player);

    /**
     * @return The purchase cost of this asset.
     */
    int getPrice();

    /**
     * @return The rent amount owed when an opponent lands on this asset.
     */
    int getRent();

    /**
     * @return The Player who currently owns this asset, or null if unowned.
     */
    Player getOwner();
}