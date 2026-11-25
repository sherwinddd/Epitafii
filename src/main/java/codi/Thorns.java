package codi;

public class Thorns extends Carta
{
	public void receiveDamage(int fila, int col, int damageTaken, Tablero tablero) {
		tablero.getSlot(fila, col).recieveDamage(fila, col, 1);
		this.vida-=damageTaken;
	}
	public Thorns(int vida, int daño, int coste, String nombre)
	{
		super(vida, daño, coste, nombre);
	}
}
