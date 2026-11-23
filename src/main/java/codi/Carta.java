package codi;
import java.util.List;
import java.util.ArrayList;

public class Carta {
	
	public List<BoardSlot> getObjetivos(int miFila, int miCol, Tablero tablero, int jugador){
		List<BoardSlot> Slot = new ArrayList<>();
		
		Slot.add(tablero.getSlot(miFila,  miCol+jugador));
			
		return Slot;
	}

	public void receiveDamage(int fil, int col, int damageTaken) {
		if (fil > 3 || fil < 0 || col > 3 || col < 0)
		{
			throw new IllegalArgumentException("Coordinates out of Board");
		}
		if (damageTaken < 0)
		{
			 throw new IllegalArgumentException("Damage Cannot be negative");
		}
		int oldVida = vida;
		
		
		vida-=damageTaken;
		if (vida < 0)
			vida = 0;
		
		if (damageTaken > 0)
			assert(vida != oldVida);
	
	}
	
	public Carta(int vida, int daño, int coste, String nombre) {
		this.vida = vida;
		this.daño = daño;
		this.coste = coste;
		this.nombre = nombre;
	}
	
	public void endTurn() {
		//function that pretty much only does anything in the evolving class.
	}
	
	public int getDamage() { return this.daño;}
	public int getHealth() {return this.vida;}
	public int getCost() {return this.coste;}
	
	public String getName() { return this.nombre;}
	
	protected int vida;
	protected int daño;
	protected int coste;
	protected String nombre;
}
