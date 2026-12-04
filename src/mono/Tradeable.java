package mono;

// Interface for tiles / assets that CAN be traded between players
public interface Tradeable {


// Transfers Ownership of the property from the Sender to Receiver: Returns true if the trade is successful, and returns false otherwise.
    boolean trade(Player sender, Player receiver);

// Returns the base valuation of the tile/property.
    double getTradeValue();
}
