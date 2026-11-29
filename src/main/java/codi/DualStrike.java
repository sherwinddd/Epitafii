package codi;
import java.util.List;
import java.util.ArrayList;



public class DualStrike extends Carta
{	
	
	@Override
	public List<BoardSlot> getObjetivos(int miFila, int miCol, Tablero tauler, int jugador){
		if (jugador != 1 && jugador != -1) throw new IllegalArgumentException("Jugador invalid");
		List<BoardSlot> slots = new ArrayList<>();
		for (int fila = miFila - 1; fila <= miFila + 1; fila += 2) {
			if (fila >= 0 && fila < 4 && miCol + jugador >= 0 && miCol + jugador < 4) {
				slots.add(tauler.getSlot(fila, miCol + jugador));
			}
		}
		return slots;
	}
	
	
	public DualStrike(int vida, int daño, int coste, String nombre)
	{
		super(vida, daño, coste, nombre);
	}
}