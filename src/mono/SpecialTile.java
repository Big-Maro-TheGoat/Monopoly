package mono;
import java.util.Random;


// special Tiles: GO, Jail, Free Parking, Go To Jail, Tax, Chance, Community Chest.
public class SpecialTile extends Tile {
    private int taxAmount;
    private static final Random random = new Random(); // creates a "Random Object
    private static final int[] CARD_AMOUNT = {-100,-50,50,100};
    

    public SpecialTile(int position, String name, TileType type, int taxAmount) {
        super(position, name, type);
        this.taxAmount = taxAmount;
    }

    @Override
    public void onLanded(Player player) {
      switch(getTileType()) {
          case TAX:
              player.updateBalance(-taxAmount); // Taxes the player and removes specific amount of money from their account balance
              break;
          case CORNER:
              if(getPosition() == 30) {
                  goToJail(player); // Sends the player to jail 100%
              }
              break;
          case CHANCE:  // both chance - community chest share a single case since they are the same logic.
          case COMMUNITY_CHEST:
           drawCard(player); // Draws a random card - Either money increase/decrease or go to jail card
           break;
          
          default:   // Property Tile case which we are not dealing with in SpecialTile class.
              break;
      }
    }

    public int getTaxAmount() {
        return taxAmount;
    }
    
    
    // The Function below is used to generate a random card for Chance/Community chest (Go to Jail / Gain (OR) Lose money and handle each case.
    private void drawCard(Player player) {
        int card = random.nextInt(CARD_AMOUNT.length + 1); // Generates a random card. (Specifically 0 to 4)
    if (card == CARD_AMOUNT.length) { // assuming that the random number is 4, it'll send the player to jail.
        goToJail(player);
    } 
    else {
        player.updateBalance(CARD_AMOUNT[card]);
    }
    }
    
    private void goToJail(Player player) {
        player.setPosition(10);
        player.setInJail(true);
        player.setJailTurns(0);
    }
    
}
