package codi;

public class Thorns extends Carta
{
	private Tablero tablero;
	
	@Override
	public void receiveDamage(int fila, int col, int damageTaken) {
		if(fila < 0 || fila > 3 || col < 0 || col>3) throw new IllegalArgumentException("Carta fora del tauler");
		if(damageTaken<0) throw new IllegalArgumentException("Carta amb dany negatiu");
		if(damageTaken>0) {
			tablero.getSlot(fila, col).recieveDamage(fila, col, 1);
			this.vida-=damageTaken;
		}
		
	}
	public Thorns(int vida, int daño, int coste, String nombre)
	{
		super(vida, daño, coste, nombre);
	}
	
	@Override
	public void setTablero(Tablero fromTablero) {tablero = fromTablero;}
}
