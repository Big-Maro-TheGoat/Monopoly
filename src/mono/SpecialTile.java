package mono;
import java.util.Random;


// special Tiles: GO, Jail, Free Parking, Go To Jail, Tax, Chance, Community Chest.
public class SpecialTile extends Tile {
    private int taxAmount;
    private static final Random random = new Random();
    private static final int[] CARD_AMOUNT = {-100,-50,50,100};
    

    public SpecialTile(int position, String name, TileType type, int taxAmount) {
        super(position, name, type);
        this.taxAmount = taxAmount;
    }

    @Override
    public void onLanded(Player player) {
      switch(getTileType()) {
          case TAX:
              player.updateBalance(-taxAmount); 
              break;
          case CORNER:
              if(getPosition() == 30) {
                  goToJail(player); 
              }
              break;
          case CHANCE:  //same logic for both 
          case COMMUNITY_CHEST:
           drawCard(player); 
           break;
          
          default:  
              break;
      }
    }

    public int getTaxAmount() {
        return taxAmount;
    }
    
    
   //random card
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
