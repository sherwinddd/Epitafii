package codi;

public class Partida {
	
	private final Jugador uno, dos;
    private final Tablero tablero;
    private Jugador actual;
    private boolean iniciada;
    private int ganador;
    
    public Partida(Jugador uno, Jugador dos, Tablero tablero) {return null;}
    
    public void iniciar() {}
    
    private void comprobarActiva() {}
    
    public Jugador getJugadorActual() {}
    
    public Tablero getTablero() {}
    
    public int getGanador() {}
    
    public Carta robarCarta() {}
    
    public Carta robarSacrificio() {}
    
    public void jugarCarta(Carta carta, int fila) {}
    
    public void sacrificar(int fila, int columna) {}
    
    public void terminarTurno() {}

}
