package mono;
import java.util.List;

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
                curr.move(steps);
                lastMessage = curr.getName() + " rolled doubles (" + steps + ") to escape Jail and moved to position " + curr.getPosition() + "!\n";
                landOnCurrentTile(curr);
            } else {
                curr.setJailTurns(curr.getJailTurns() + 1);
                if (curr.getJailTurns() >= 3) {
                    curr.updateBalance(-50.0);
                    curr.setInJail(false);
                    curr.setJailTurns(0);
                    curr.move(steps);
                    lastMessage = curr.getName() + " paid $50 bail on turn 3, rolled " + steps + ", and moved to position " + curr.getPosition() + ".\n";
                    landOnCurrentTile(curr);
                } else {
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

            curr.move(steps);
            lastMessage = curr.getName() + " has rolled: " + steps + " and is now at position: " + curr.getPosition()
                    + (dice.isDouble() ? " (Doubles! Roll again)" : "") + "\n";
            hasRolled = !dice.isDouble();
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
}