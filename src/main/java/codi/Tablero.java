package codi;

import codi.BoardSlot;

public class Tablero {
	private int balance;
	
	public static final int ROWS = 4;
    public static final int COLS = 4;
    private static final int JUGADOR_1 = 1;
	private static final int JUGADOR_2 = -1;
	
	public int getBalance() {return balance;}

    private final BoardSlot[][] slots = new BoardSlot[ROWS][COLS];
    
    private boolean invariante() {
        for (int r = 0; r < ROWS; r++)
            for (int c = 0; c < COLS; c++)
                if (slots[r][c] == null || slots[r][c].getRow() != r || slots[r][c].getCol() != c)
                    return false;
        return true;
    }

    public Tablero() {
    	balance = 0;
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                slots[r][c] = new BoardSlot(r, c);
            }
        }
        assert invariante();
    }
    
    public BoardSlot getSlot(int fila, int col) {return this.slots[fila][col];} 
    
    public void setSlot(int fila, int col, BoardSlot Slot) {this.slots[fila][col] = Slot;}
    
    private void calcularDaño() {
    	calcularDaño(0, ROWS, 1, COLS - 1);        // solo las columnas centrales
    }

    // Público solo para poder probar los bucles anidados con límites variables.
    public void calcularDaño(int filaDesde, int filaHasta, int colDesde, int colHasta) {
    	for (int i = filaDesde; i < filaHasta; i++)
    		for (int j = colDesde; j < colHasta; j++)
    		{
    			int player = (j%2==0) ? JUGADOR_2 : JUGADOR_1;
    			int dmgDealt = slots[i][j].doDamage(slots[i][j].getObjetivos(this, player));
    			balance += dmgDealt*player;
    		}
    }
    
    //a player can only place cards in column 0 if its p1 and 3 if its p2
    //This check will be dealt with in another class tho. 
    public void placeCard(int row, int col, Carta card)
    {
    	slots[row][col].placeCard(card);
    	if(card instanceof Thorns)
    		card.setTablero(this);
    }
    
    //This function executes whenever both players have played their turn
    //As players can only place cards from their side of the board [column 0 for p1, 3 for p2]
    //This makes all cards move forward to fight. 
    public int efectuarTurno()
    {
    	moverCartas();
    	calcularDaño();
    	retirarMuertas();
    	terminarTurno();
    	
    	//checks balance to see if game has to end. 
    	int ganador;
    	if (balance >= 6)
    	    ganador = JUGADOR_1;
    	else if (balance <= -6)
    	    ganador = JUGADOR_2;
    	else
    	    ganador = 0;

    	// POST: gana J1 si y solo si balance >= 6, J2 si y solo si balance <= -6
    	assert (ganador == JUGADOR_1) == (balance >= 6)
    	        && (ganador == JUGADOR_2) == (balance <= -6)
    	        && invariante();
    	return ganador;
    }
    
    private void moverCartas()
    {
    	for (int i = 0; i < ROWS; i++)
    	{
    		avanzarCarta(i, 0, 1);
    		avanzarCarta(i, 3, 2);
    	}
    }
    
    private void avanzarCarta(int fila, int colOrigen, int colDestino)
    {
    	if (!slots[fila][colOrigen].isEmpty() && slots[fila][colDestino].isEmpty())
    	{
    		slots[fila][colDestino].placeCard(slots[fila][colOrigen].getCard());
    		slots[fila][colOrigen].removeCard();
    	}
    }
    
    private void retirarMuertas()
    {
    	for(int i = 0; i < ROWS; i++)
    		for (int j = 0; j < COLS; j++)
    		{
    			if(slots[i][j].isDead())
    				slots[i][j].removeCard();
    		}
    }
    private void terminarTurno() {
        for (int i = 0; i < ROWS; i++)
            for (int j = 1; j < COLS - 1; j++)
                slots[i][j].endTurn();
    }
}