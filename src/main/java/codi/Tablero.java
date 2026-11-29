package codi;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import codi.BoardSlot;

public class Tablero {
	private int balance;
	
	public static final int ROWS = 4;
    public static final int COLS = 4;
    private static final int JUGADOR_1 = 1;
	private static final int JUGADOR_2 = -1;

	// Tipos de paso en los que se divide el turno del tablero
	public static final int PASO_MOVER = 0;
	public static final int PASO_ATAQUE = 1;
	public static final int PASO_LIMPIEZA = 2;
	public static final int PASO_NINGUNO = -1;   // todavía no se ha ejecutado ningún paso

	private static final int PRIMERA_COL_CENTRAL = 1;
	private static final int COLS_CENTRALES = COLS - 2;
	
	public int getBalance() {return balance;}

    private final BoardSlot[][] slots = new BoardSlot[ROWS][COLS];

    // Estado de la resolución del turno paso a paso
    private boolean resolviendo;
    private int fase;      // tipo del SIGUIENTE paso: PASO_MOVER, PASO_ATAQUE o PASO_LIMPIEZA
    private int ganador;
    private int cursor;                 // siguiente casilla central por revisar, contando fila a fila
    private int ultimoPaso = PASO_NINGUNO;
    private BoardSlot ultimoAtacante;   // null si el último paso no fue un ataque
    private List<BoardSlot> ultimosObjetivos = new ArrayList<>();
    private int ultimaVariacion;
    
    private boolean invariante() {
        for (int r = 0; r < ROWS; r++)
            for (int c = 0; c < COLS; c++)
                if (slots[r][c] == null || slots[r][c].getRow() != r || slots[r][c].getCol() != c)
                    return false;
        return fase >= PASO_MOVER && fase <= PASO_LIMPIEZA
                && cursor >= 0 && cursor <= ROWS * COLS_CENTRALES;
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
    public void calcularDaño(int filaDesde, int filaHasta, int colDesde, int colHasta)
    {
    	for (int i = filaDesde; i < filaHasta; i++)
    		for (int j = colDesde; j < colHasta; j++)
    			atacarCasilla(i, j);
    }
    
    // Ataca UNA casilla: es lo que se enseña paso a paso. Aplica el daño, mueve el balance y recuerda qué ha pasado.
    private void atacarCasilla(int fila, int col)
    {
    	BoardSlot slot = slots[fila][col];
    	//Determines player by col
    	int player = (col%2==0) ? JUGADOR_2 : JUGADOR_1;
    	List<BoardSlot> objetivos = slot.getObjetivos(this, player);
    	int dmgDealt = slot.doDamage(objetivos);
    	balance += dmgDealt*player;
    	ultimoAtacante = slot;
    	ultimosObjetivos = objetivos;
    	ultimaVariacion = dmgDealt*player;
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
    	iniciarResolucion();
    	while (hayMasPasos())
    		siguientePaso();
    	int resultado = getGanador();

    	// POST: gana J1 si y solo si balance >= 6, J2 si y solo si balance <= -6
    	assert (resultado == JUGADOR_1) == (balance >= 6)
    	        && (resultado == JUGADOR_2) == (balance <= -6)
    	        && invariante();
    	return resultado;
    }
    
    // Empieza la resolución del turno para avanzarla con siguientePaso(). efectuarTurno() hace lo mismo de golpe.
    public void iniciarResolucion()
    {
    	if (resolviendo)
    		throw new IllegalStateException("Ya hay una resolucion en curso");
    	resolviendo = true;
    	fase = PASO_MOVER;
    	ganador = 0;
    	cursor = 0;
    	ultimoPaso = PASO_NINGUNO;
    	olvidarUltimoAtaque();
    }
    
    public boolean hayMasPasos() { return resolviendo; }
    
    // Ejecuta el siguiente paso y devuelve su tipo (PASO_MOVER, PASO_ATAQUE o PASO_LIMPIEZA).
    // Hay un paso de ataque por cada carta de las columnas centrales, fila a fila y de izquierda a derecha.
    public int siguientePaso()
    {
    	if (!resolviendo)
    		throw new IllegalStateException("No hay ninguna resolucion en curso");
    	olvidarUltimoAtaque();
    	int tipo = fase;
    	if (fase == PASO_MOVER)
    	{
    		moverCartas();
    		fase = PASO_ATAQUE;
    		saltarCasillasVacias();
    	}
    	else if (fase == PASO_ATAQUE)
    	{
    		atacarCasilla(cursor / COLS_CENTRALES, PRIMERA_COL_CENTRAL + cursor % COLS_CENTRALES);
    		cursor++;
    		saltarCasillasVacias();
    	}
    	else
    	{
    		retirarMuertas();
    		terminarTurno();
    		ganador = calcularGanador();
    		resolviendo = false;
    	}
    	ultimoPaso = tipo;
    	assert ultimoPaso == tipo && invariante();
    	return tipo;
    }
    
    // Coloca el cursor en la siguiente carta que ataca; si no quedan, pasa a la limpieza.
    private void saltarCasillasVacias()
    {
    	int total = ROWS * COLS_CENTRALES;
    	while (cursor < total
    			&& slots[cursor / COLS_CENTRALES][PRIMERA_COL_CENTRAL + cursor % COLS_CENTRALES].isEmpty())
    		cursor++;
    	if (cursor >= total)
    		fase = PASO_LIMPIEZA;
    }
    
    private void olvidarUltimoAtaque()
    {
    	ultimoAtacante = null;
    	ultimosObjetivos = new ArrayList<>();
    	ultimaVariacion = 0;
    }
    
    // Qué ha pasado en el último paso (para poder enseñarlo)
    public int getUltimoPaso() { return ultimoPaso; }
    public BoardSlot getUltimoAtacante() { return ultimoAtacante; }
    public List<BoardSlot> getUltimosObjetivos() { return Collections.unmodifiableList(ultimosObjetivos); }
    public int getUltimaVariacionBalance() { return ultimaVariacion; }
    
    // Solo se sabe quién gana cuando la resolución ha terminado (0 si nadie)
    public int getGanador()
    {
    	if (resolviendo)
    		throw new IllegalStateException("La resolucion aun no ha terminado");
    	return ganador;
    }
    
    //checks balance to see if game has to end. 
    private int calcularGanador()
    {
    	if (balance >= 6)
    	    return JUGADOR_1;
    	else if (balance <= -6)
    	    return JUGADOR_2;
    	else
    	    return 0;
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