package mono;
import java.util.List;
import java.util.ArrayList;

public class GameEngine {
    private List<Player> players;
    private Dice dice;
    private int currentPlayerIndex;
    private UserManager userManager;
    private int consecutiveDoubles; //ll jail
    private boolean hasRolled;
    private boolean gameOver;
    private boolean statsRecorded; //only updates users once even if ui checks game over multiple times
    private String lastMessage;
    private Board board;
    private int goPassCount;
    
//constructor
    public GameEngine(List<Player> players, UserManager userManager) {
        this.players = players;
        this.dice = new Dice();
        this.currentPlayerIndex = 0;
        this.userManager = userManager;
        this.consecutiveDoubles = 0;
        this.hasRolled = false;
        this.gameOver = false;
        this.statsRecorded = false;
        this.lastMessage = "Game Started! " + getCurrentPlayer().getName() + "'s turn.\n";
        this.board=new Board();
        this.goPassCount = 0;
     PropertyTile.setGlobalRentMultiplier(1);
    }

    public Player getCurrentPlayer() {
        return players.get(currentPlayerIndex);
    }
 
    public void sendToJail(Player player) {
        player.setPosition(10);
        player.setInJail(true);
        player.setJailTurns(0);
        this.consecutiveDoubles = 0;
        this.hasRolled = true;
        this.lastMessage = player.getName() + " was sent to Jail!\n";
    }
 
    public void rollAndMove() {
        if (gameOver) {
            return;
        } else if (hasRolled) {
            lastMessage = "You Already Rolled!!\n";
            return;
        }

        Player curr = getCurrentPlayer();
        int steps = dice.roll();
 
        //if player in jail
        if (curr.isInJail()) {
         if (dice.isDouble()) {
              curr.setInJail(false);
              curr.setJailTurns(0);
              int oldPos = curr.getPosition();
              curr.move(steps);
              lastMessage = curr.getName() + " rolled doubles (" + steps + ") to escape Jail and moved to position " + curr.getPosition() + "!\n";
              checkGoEscalation(oldPos, steps);
              landOnCurrentTile(curr);
          }
            else {
                curr.setJailTurns(curr.getJailTurns() + 1);
if (curr.getJailTurns() >= 3) {
                  curr.updateBalance(-50.0);
                  curr.setInJail(false);
                  curr.setJailTurns(0);
                  int oldPos = curr.getPosition();
                  curr.move(steps);
                  lastMessage = curr.getName() + " paid $50 bail on turn 3, rolled " + steps + ", and moved to position " + curr.getPosition() + ".\n";
                  checkGoEscalation(oldPos, steps);
                  landOnCurrentTile(curr);
              }
                else {
                    lastMessage = curr.getName() + "'s turns in jail: " + curr.getJailTurns() + "/3\n";
                }
            }
            hasRolled = true;
        }
        //NOT in jail
        else {
            if (dice.isDouble()) {
                consecutiveDoubles++;
            } else {
                consecutiveDoubles = 0;
            }
     
            if (consecutiveDoubles == 3) {
                sendToJail(curr);
                consecutiveDoubles = 0;
                return;
            }

int oldPos = curr.getPosition();
          curr.move(steps);
          lastMessage = curr.getName() + " has rolled: " + steps + " and is now at position: " + curr.getPosition()
                  + (dice.isDouble() ? " (Doubles! Roll again)" : "") + "\n";
          hasRolled = !dice.isDouble();
          checkGoEscalation(oldPos, steps);
          landOnCurrentTile(curr);
        }
 
        isGameOver();
    }

    //chk tile rule then print what happend
    private void landOnCurrentTile(Player curr) {
        
        Tile tile = board.getTile(curr.getPosition());
        double before = curr.getBalance();
        tile.onLanded(curr);
        double diff = curr.getBalance() - before;

        if (curr.isInJail()) {
            hasRolled = true; 
            consecutiveDoubles = 0;
            lastMessage = curr.getName() + " landed on " + tile.getName() + " and was sent to Jail!\n";
            return;
        }

        if (diff != 0) {
            appendMessage(curr.getName() + (diff > 0 ? " received $" : " paid $")
                    + (int) Math.abs(diff) + " at " + tile.getName() + "\n");
        }
        checkBankruptcy(curr);
    }

   
    private void checkBankruptcy(Player p) {
        if (!p.isBankrupt() && p.getBalance() < 0) {
            p.declareBankrupt();
            hasRolled = true; 
            appendMessage(p.getName() + " is BANKRUPT! Their properties are back on the market.\n");
        }
    }
 
    public void payJailBail() {
        if (getCurrentPlayer().isInJail() && !hasRolled && getCurrentPlayer().getBalance() >= 50.0) {
            getCurrentPlayer().updateBalance(-50.0);
            getCurrentPlayer().setInJail(false);
            getCurrentPlayer().setJailTurns(0);
            lastMessage = getCurrentPlayer().getName() + " bailed out of jail paying $50!\n";
        }
    }
 
    public void endTurn() {
        if (isGameOver()) {
            return;
        }

        if (!hasRolled) {
            lastMessage = "You must roll before ending your turn!\n";
            return;
        }
 
        consecutiveDoubles = 0;
        hasRolled = false;
        currentPlayerIndex = (currentPlayerIndex + 1) % players.size();

        while (players.get(currentPlayerIndex).isBankrupt()) {
            currentPlayerIndex = (currentPlayerIndex + 1) % players.size();
        }
 
        lastMessage = getCurrentPlayer().getName() + "'s Turn!\n";
    }
 
    public boolean isGameOver() {
        int active = 0;
        for (Player i : players) {
            if (!i.isBankrupt()) {
                active++;
            }
        }
        if (active <= 1) {
            this.gameOver = true;
            if (!statsRecorded && userManager != null) {
                statsRecorded = true;
                userManager.recordMatchResult(getWinner(), players);
            }
        }
        return this.gameOver;
    }
 
    public Player getWinner() {
        if (this.gameOver) {
            for (Player i : players) {
                if (!i.isBankrupt()) {
                    return i;
                }
            }
        }
        return null;
    }
    
    
 // Appends tile landing outcomes to latestmsg for ui (y3ne lw et3ml action b3d ma el player et7rk zy ano ynzl 3ala chance then add el latest msg)
    public void appendMessage(String extra) {
        this.lastMessage += extra;
    }
 
    public boolean canBuyCurrentProperty(){
        if(isGameOver()) return false;
 
        Player curr= getCurrentPlayer();
        Tile tile = board.getTile(curr.getPosition());
 
        if( !(tile instanceof PropertyTile) ) return false;
 
        PropertyTile prop = (PropertyTile) tile;
 
        return (!prop.isOwned() && curr.getBalance() >= prop.getPrice()); 
    }
 
    public void buyCurrentProperty(){
        if(!canBuyCurrentProperty() ) {
            lastMessage="Cannot buy this!\n";
            return;
        }
 
        Player curr = getCurrentPlayer();
        PropertyTile prop = (PropertyTile) board.getTile(curr.getPosition());
        if (prop.buy(curr)) {
            curr.addProperty(prop);
            lastMessage=curr.getName()+ " bought " + prop.getName()+ " for $" + prop.getPrice() + "\n";
        }
    }

    // Trade a property and keep both players' lists in sync
    public boolean tradeProperty(PropertyTile prop, Player sender, Player receiver) {
        if (!prop.trade(sender, receiver)) {
            lastMessage = "Trade failed!\n";
            return false;
        }
        sender.removeProperty(prop);
        receiver.addProperty(prop);
        lastMessage = sender.getName() + " traded " + prop.getName() + " to " + receiver.getName() + "\n";
        return true;
    }
 
    
    public boolean canTradeProperty(PropertyTile prop, Player expectedOwner) {
        if (prop == null || expectedOwner == null) return false;
        if (prop.getOwner() == null || !prop.getOwner().equals(expectedOwner)) return false;
        if (prop.hasBuildings() || board.colorGroupHasBuildings(prop.getColor())) {
            return false;
        }
        return true;
    }

    public List<PropertyTile> getTradeableProperties(Player player) {
        List<PropertyTile> list = new ArrayList<>();
        if (player == null) return list;
        for (PropertyTile prop : player.getOwnedProperties()) {
            if (canTradeProperty(prop, player)) {
                list.add(prop);
            }
        }
        return list;
    }

    public boolean executeTrade(Player p1, PropertyTile p1Prop, double p1Cash,
                                Player p2, PropertyTile p2Prop, double p2Cash) {
        if (isGameOver() || p1 == null || p2 == null || p1.equals(p2)) {
            lastMessage = "Invalid trade participants!\n";
            return false;
        }
        if (p1Prop == null && p2Prop == null) {
            lastMessage = "Trade must include at least one property!\n";
            return false;
        }
        if (p1Cash < 0 || p2Cash < 0 || p1.getBalance() < p1Cash || p2.getBalance() < p2Cash) {
            lastMessage = "Trade failed: insufficient cash for offer!\n";
            return false;
        }
        if (p1Prop != null && !canTradeProperty(p1Prop, p1)) {
            lastMessage = "Cannot trade " + p1Prop.getName() + " while buildings exist on its color set!\n";
            return false;
        }
        if (p2Prop != null && !canTradeProperty(p2Prop, p2)) {
            lastMessage = "Cannot trade " + p2Prop.getName() + " while buildings exist on its color set!\n";
            return false;
        }

        // Transfer properties
        if (p1Prop != null) {
            if (!p1Prop.trade(p1, p2)) {
                lastMessage = "Trade failed on " + p1Prop.getName() + "!\n";
                return false;
            }
            p1.removeProperty(p1Prop);
            p2.addProperty(p1Prop);
        }
        if (p2Prop != null) {
            if (!p2Prop.trade(p2, p1)) {
                lastMessage = "Trade failed on " + p2Prop.getName() + "!\n";
                return false;
            }
            p2.removeProperty(p2Prop);
            p1.addProperty(p2Prop);
        }

        // Transfer cash
        if (p1Cash > 0) {
            p1.updateBalance(-p1Cash);
            p2.updateBalance(p1Cash);
        }
        if (p2Cash > 0) {
            p2.updateBalance(-p2Cash);
            p1.updateBalance(p2Cash);
        }

        String offer1 = formatTradeSide(p1Prop, p1Cash);
        String offer2 = formatTradeSide(p2Prop, p2Cash);
        lastMessage = "DEAL! " + p1.getName() + " gave [" + offer1 + "] to "
                + p2.getName() + " for [" + offer2 + "]\n";
        return true;
    }

    private String formatTradeSide(PropertyTile prop, double cash) {
        if (prop != null && cash > 0) return prop.getName() + " + $" + (int) cash;
        if (prop != null) return prop.getName();
        if (cash > 0) return "$" + (int) cash;
        return "Nothing";
    }
    
    
    //getters w setters dol mostly 34an nour
 
    public List<Player> getPlayers() {
        return players;
    }
 
    public Dice getDice() {
        return dice;
    }
 
    public String getLastMessage() {
        return lastMessage;
    }
 
    public boolean hasRolled() {
        return hasRolled;
    }

    public Board getBoard(){
        return board;
    }
    
    public boolean canBuildOn(Player player, PropertyTile prop) {
        if (isGameOver() || player == null || prop == null) {
            return false;
        }
        if (prop.getOwner() == null || !prop.getOwner().equals(player)) {
            return false;
        }
        if (!board.ownsFullColorSet(player, prop.getColor())) {
            return false;
        }
        if (prop.hasHotel()) {
            return false;
        }
        return player.getBalance() >= prop.getHouseCost();
    }

    public List<PropertyTile> getBuildableProperties(Player player) {
        List<PropertyTile> buildable = new ArrayList<>();
        if (player == null) return buildable;

        for (PropertyTile prop : player.getOwnedProperties()) {
            if (canBuildOn(player, prop)) {
                buildable.add(prop);
            }
        }
        return buildable;
    }

    public boolean buildOnProperty(PropertyTile prop) {
        Player curr = getCurrentPlayer();
        if (!canBuildOn(curr, prop)) {
            lastMessage = "Cannot build on " + (prop != null ? prop.getName() : "property") + "!\n";
            return false;
        }

        if (prop.getHouses() < 4) {
            if (prop.buildHouse(curr)) {
                lastMessage = curr.getName() + " built House #" + prop.getHouses()
                        + " on " + prop.getName() + " (-$" + prop.getHouseCost() + ")\n";
                return true;
            }
        } else {
            if (prop.buildHotel(curr)) {
                lastMessage = curr.getName() + " upgraded " + prop.getName()
                        + " to a HOTEL (-$" + prop.getHouseCost() + ")\n";
                return true;
            }
        }
        return false;
    }
    
    
    private void checkGoEscalation(int oldPos, int steps) {
        if (oldPos + steps >= 40) {
            goPassCount++;
            if (goPassCount % 2 == 0) {
                int currentMult = PropertyTile.getGlobalRentMultiplier();
                if (currentMult < 32) {
                    PropertyTile.setGlobalRentMultiplier(currentMult * 2);
                    appendMessage("INFLATION! " + goPassCount + " GO passes reached — ALL RENTS DOUBLED TO "
                            + PropertyTile.getGlobalRentMultiplier() + "x!\n");
                }
            }
        }
    }

    public int getRentMultiplier() {
        return PropertyTile.getGlobalRentMultiplier();
    }

    public int getGoPassCount() {
        return goPassCount;
    }
    
}