package codi;

public class Evolving extends Carta
{
	public void Evolve() {
		if (!hasEvolved) {
				this.daño++;
				this.vida++;
				this.hasEvolved=true;
			} 
	}
	public boolean hasEvolved() {return hasEvolved;}
	public Evolving(int vida, int daño, int coste, String nombre)
	{
		super(vida, daño, coste, nombre);
		this.hasEvolved = false;
	}
	
	@Override
	public void endTurn() {
		Evolve();
	}
	
	private boolean hasEvolved;
}