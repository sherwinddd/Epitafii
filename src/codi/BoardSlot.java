package codi;

public class BoardSlot {
    private final int row;
    private final int col;
    private Carta card; //
    
    public void recieveDamage(int fila, int col, int damage) {

    }
    
    public int doDamage(int fila, int col) {return 0;}

    public BoardSlot(int row, int col) {
    }


    public boolean isEmpty() {
    }

    public void placeCard(Carta card) {
    }

    public Carta removeCard() {
    }

    public Carta getCard() {
    }

    public int getRow() { return row; }
    public int getCol() { return col; }
}
