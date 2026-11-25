package codi;

public class Evolving extends Carta
{
	public void Evolve() {
		if (!hasEvolved) {
				this.daño++;
				this.hasEvolved=true;
			} 
	}
	public Evolving(int vida, int daño, int coste, String nombre)
	{
		super(vida, daño, coste, nombre);
		this.hasEvolved = false;
	}
	private boolean hasEvolved;
}