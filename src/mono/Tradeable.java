    package mono;

    // Interface for tiles / assets that CAN be traded between players
    public interface Tradeable {


    // Transfers Ownership of the property from the Sender to Receiver
        boolean trade(Player sender, Player receiver);

        double getTradeValue();
    }
