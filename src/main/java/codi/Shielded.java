package codi;

public class Shielded extends Carta
{
	@Override
	public void receiveDamage(int fil, int col, int damageTaken) {
		if(damageTaken < 0) throw new IllegalArgumentException("no es pot fer dany negatiu");
		if(!this.hasBeenDamaged) {
			this.hasBeenDamaged=true;
		}
		else
			this.vida -= damageTaken;
	}
	public boolean getHasBeenDamaged() {return this.hasBeenDamaged;}
	public Shielded(int vida, int daño, int coste, String nombre)
	{
		super(vida, daño, coste, nombre);
		this.hasBeenDamaged = false;
	}
	private boolean hasBeenDamaged;
}