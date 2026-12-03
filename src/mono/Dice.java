package mono;

import java.util.Random; //for rand func

public class Dice {
    private int die1;
    private int die2;
    private Random random;


     //Constructor: Initilize Random and dies
    public Dice() {
        this.die1=1;
        this.die2 = 1;
        this.random=new Random();
    }

//random int for die1&2 and return their sum.
    public int roll() {
       die1=random.nextInt(1,7);die2=random.nextInt(1,7);
        return (die1+die2);
    }

//checks if double to grant extra turn
    public boolean isDouble() {return (die1==die2);}

//getter for ui to show die face
    public int getDie1() {return die1;}

    public int getDie2() {return die2;}
    
}