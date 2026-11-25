package codi;

import java.util.List;

import java.util.ArrayList;

public class Sniper extends Carta
{
	@Override
	public List<BoardSlot> getObjetivos(int miFila, int miCol, Tablero tauler, int jugador){
		if(jugador!=1 && jugador!=-1) throw new IllegalArgumentException("jugador invalid");
		List<BoardSlot> slots = new ArrayList<>();
		int columnaAtac = jugador==1? 1 : 2;
		if(columnaAtac!=miCol) return slots;
		for(int fila=0;fila<4;fila++) {
			slots.add(tauler.getSlot(fila, miCol + jugador)); //si es j1, se suma 1, si es el 2 se escoge la columna anterior (direccion izq)			
		}
		return slots;
	}
	
	public Sniper(int vida, int daño, int coste, String nombre)
	{
		super(vida, daño, coste, nombre);
	}
}
