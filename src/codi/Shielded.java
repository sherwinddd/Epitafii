package codi;

public class Shielded extends Carta
{
	public void receiveDamage(int damageTaken) {vida-=damageTaken;} //to be changed
	public Shielded(int vida, int daño, int coste, String nombre)
	{
		super(vida, daño, coste, nombre);
	}
}