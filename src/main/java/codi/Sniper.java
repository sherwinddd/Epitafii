package codi;

import java.util.ArrayList;
import java.util.List;

public class Sniper extends Carta {

	private int filaObjetivo = -1;
	private int colObjetivo = -1;

	public Sniper(int vida, int daño, int coste, String nombre) {
		super(vida, daño, coste, nombre);
	}

	public static int getColumnaObjetivo(int jugador) {
	    if (jugador != 1 && jugador != -1) {
	        throw new IllegalArgumentException("jugador invalid");
	    }
	    // Si J1 (1) ataca desde col 1 hacia col 2; si J2 (-1) ataca desde col 2 hacia col 1
	    return (jugador == 1) ? 2 : 1;
	}

	public boolean esObjetivoValido(int fila, int col, int jugador) {
	    return fila >= 0 && fila < Tablero.ROWS
	            && col == getColumnaObjetivo(jugador);
	}

	public void setObjetivo(int fila, int col, int jugador) {
	    if (!esObjetivoValido(fila, col, jugador)) {
	        throw new IllegalArgumentException("El objetivo debe estar en la línea de ataque");
	    }
	    this.filaObjetivo = fila;
	    this.colObjetivo = col;
	}
	public int getFilaObjetivo() { return filaObjetivo; }
	public int getColObjetivo() { return colObjetivo; }
	public boolean tieneObjetivo() { return filaObjetivo >= 0 && colObjetivo >= 0; }

	@Override
	public List<BoardSlot> getObjetivos(int miFila, int miCol, Tablero tauler, int jugador) {
		if (jugador != 1 && jugador != -1) {
			throw new IllegalArgumentException("jugador invalid");
		}
		List<BoardSlot> slots = new ArrayList<>();
		int columnaAtac = (jugador == 1) ? 1 : 2;
		if (columnaAtac != miCol || !tieneObjetivo()) {
			return slots;
		}
		slots.add(tauler.getSlot(filaObjetivo, colObjetivo));
		return slots;
	}
}