package codi;

public class Thorns extends Carta
{
	public void receiveDamage(int damageTaken) {vida-=damageTaken;} //to be changed
	public Thorns(int vida, int daño, int coste, String nombre)
	{
		super(vida, daño, coste, nombre);
	}
}
