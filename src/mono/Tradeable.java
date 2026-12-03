package mono;

/**
 * Interface for assets that can be transferred between players during a trade.
 */
public interface Tradeable {

    /**
     * Transfers ownership of this asset from sender to receiver.
     * - Verify sender is the current owner and receiver is not null.
     * - Update owner to receiver (and handle any agreed trade value if applicable).
     * @return true if the trade succeeded, false otherwise.
     */
    boolean trade(Player sender, Player receiver);

    /**
     * @return The base valuation of this asset used during trades.
     */
    double getTradeValue();
}