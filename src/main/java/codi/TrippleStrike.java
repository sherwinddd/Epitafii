package codi;

import java.util.List;
import java.util.ArrayList;

public class TrippleStrike extends Carta
{
	@Override
	public List<BoardSlot> getObjetivos(int miFila, int miCol, Tablero tablero, int jugador) {
		if (jugador != 1 && jugador != -1) throw new IllegalArgumentException("Jugador invalid");
		List<BoardSlot> slots = new ArrayList<>();
		for (int fila = miFila - 1; fila <= miFila + 1; fila++) {
			if (fila >= 0 && fila < 4 && miCol + jugador >= 0 && miCol + jugador < 4) {
				slots.add(tablero.getSlot(fila, miCol + jugador));
			}
		}
		return slots;
	}
	public TrippleStrike(int vida, int daño, int coste, String nombre)
	{
		super(vida, daño, coste, nombre);
	}
}