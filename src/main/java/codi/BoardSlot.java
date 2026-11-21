package codi;

public class BoardSlot {
    private final int row;
    private final int col;
    private Carta card; //
    
    public void recieveDamage(int fila, int col, int damage) {
    	
    }
    
    public int doDamage(int fila, int col) {return 0;}

    public BoardSlot(int row, int col) {
        this.row = row;
        this.col = col;
        this.card = null;
    }


    public boolean isEmpty() {
        return this.card == null;
    }

    public void placeCard(Carta card) {
        this.card = card;
    }

    public Carta removeCard() {
        Carta removed = this.card;
        this.card = null;
        return removed;
    }

    public Carta getCard() {
        return card;
    }

    public int getRow() { return row; }
    public int getCol() { return col; }
}
