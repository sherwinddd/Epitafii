package Test;

import codi.*;
import java.util.List;

public class MockJugador extends Jugador {
    public int repartos, finales, robos, sacrificios;
    public boolean haRobado, agotado;
    public Carta jugada;
    public int fila, columna;
    public Tablero tableroRecibido;
    public MockJugador(int id) { super(id, new Mazo(1, "Prueba", List.of(), 0)); }
    
    @Override public Carta robarCarta() { robos++; haRobado = true; return null; }
    @Override public Carta robarSacrificio() { sacrificios++; haRobado = true; return null; }
    @Override public void terminarTurno() { finales++; haRobado = false; }
    @Override public void repartirManoInicial() { repartos++; }
    @Override public boolean haRobadoEsteTurno() { return haRobado; }
    @Override public boolean sinCartasQueRobar() { return agotado; }
    @Override public void jugarCarta(Carta carta, int fila, Tablero tablero) {
        this.jugada = carta; this.fila = fila; tableroRecibido = tablero;
    }
    @Override public void sacrificarDelTablero(int fila, int col, Tablero tablero) {
        this.fila = fila; columna = col; tableroRecibido = tablero;
    }
    
}
