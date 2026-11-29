package codi;

import java.util.List;
import java.util.ArrayList;

public class BoardSlot {
    private final int row;
    private final int col;
    private Carta card; //
    
    private boolean invariante() {
        return row >= 0 && row < Tablero.ROWS && col >= 0 && col < Tablero.COLS;
    }
    
    // from who, useful for thorn cards
    public void recieveDamage(int fila, int colu, int damage) {
    	card.receiveDamage(fila, colu, damage);
    }
    
    public int doDamage(List<BoardSlot> objetivos) 
    {
    	int pure_dmg = 0;
    	for(BoardSlot objetivo : objetivos)
    	{
    		if (objetivo.getCard() == null)
    			pure_dmg+=card.getDamage();
    		else
    			objetivo.recieveDamage(row, col, card.getDamage());
    	}
    	return pure_dmg;
    }
    
    public List<BoardSlot> getObjetivos(Tablero tablero, int jugador)
    {
    	if(card != null)
    	{
    		return card.getObjetivos(row, col, tablero, jugador);
    	}
    	else return new ArrayList<>();
    }

    public BoardSlot(int row, int col) {
        this.row = row;
        this.col = col;
        this.card = null;
        assert invariante();
    }


    public boolean isEmpty() {
        return this.card == null;
    }

    public void placeCard(Carta card) {
        this.card = card;
        assert this.card == card && invariante();
    }

    public Carta removeCard() {
        Carta removed = this.card;
        this.card = null;
        assert isEmpty();
        return removed;
    }

    public Carta getCard() {
        return card;
    }
    
    public boolean isDead() {
    	if (this.isEmpty() || card.getHealth() <= 0)
    		return true;
    	else
    		return false;
    }
    
    public void endTurn(){if (!this.isEmpty()) card.endTurn();}

    public int getRow() { return row; }
    public int getCol() { return col; }
}
