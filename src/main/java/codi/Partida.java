package codi;

public class Partida {
	
	private final Jugador uno, dos;
    private final Tablero tablero;
    private Jugador actual;
    private boolean iniciada;
    private int ganador;
    
    public Partida(Jugador uno, Jugador dos, Tablero tablero) {
        if (uno == null || dos == null || tablero == null || uno.getId() != 1 || dos.getId() != -1)
            throw new IllegalArgumentException("Es necessiten els jugadors 1, 2 i el tauler");
        this.uno = uno; this.dos = dos; this.tablero = tablero;
    }
    
    public void iniciar() {
        if (iniciada) throw new IllegalStateException("La partida ya esta iniciada");
        uno.repartirManoInicial(); dos.repartirManoInicial();
        actual = uno; iniciada = true;
    }
    
    private void comprobarActiva() {
        if (!iniciada || ganador != 0 || tablero.hayMasPasos()) throw new IllegalStateException("La partida no esta activa");
    }
    
    public Jugador getJugadorActual() { return actual; }
    
    public Jugador getJugador(int id) { return id == 1 ? uno : dos; }
    
    public Tablero getTablero() { return tablero; }
    
    public int getGanador() { return ganador; }
    
    public Carta robarCarta() { comprobarActiva(); return actual.robarCarta(); }
    
    public Carta robarSacrificio() { comprobarActiva(); return actual.robarSacrificio(); }
    
    public void jugarCarta(Carta carta, int fila) { comprobarActiva(); actual.jugarCarta(carta, fila, tablero); }
    
    public void sacrificar(int fila, int columna) { comprobarActiva(); actual.sacrificarDelTablero(fila, columna, tablero); }
    
    /** Termina el turno y, si ha acabado la ronda, el tablero se resuelve de golpe. */
    public void terminarTurno() {
        if (pasarTurno()) {
            ganador = tablero.efectuarTurno();
            if (ganador == 0) actual = uno;
        }
    }
    
    /** Igual que terminarTurno, pero al acabar la ronda deja la resolución del tablero en marcha para avanzarla con siguientePaso(). */
    public void terminarTurnoPorPasos() {
        if (pasarTurno()) tablero.iniciarResolucion();
    }
    
    public boolean estaResolviendo() { return tablero.hayMasPasos(); }
    
    /** Avanza un paso de la resolución del tablero (devuelve su tipo, Tablero.PASO_*); tras el último se sabe si hay ganador. */
    public int siguientePaso() {
        if (!estaResolviendo()) throw new IllegalStateException("No hay ninguna resolucion en curso");
        int tipo = tablero.siguientePaso();
        if (!tablero.hayMasPasos()) {
            ganador = tablero.getGanador();
            if (ganador == 0) actual = uno;
        }
        return tipo;
    }
    
    /** Comprobaciones y cambio de jugador. Devuelve true si con este turno acaba la ronda (le toca al tablero). */
    private boolean pasarTurno() {
        comprobarActiva();
        if (!actual.haRobadoEsteTurno() && !actual.sinCartasQueRobar())
            throw new IllegalStateException("Has de robar antes de pasar el turno");
        actual.terminarTurno();
        if (actual == uno) {
            actual = dos;
            return false;
        }
        return true;
    }

}