package codi;
import java.util.List;
import java.util.ArrayList;

public class Carta {
	
	public List<BoardSlot> getObjetivos(int miFila, int miCol, Tablero tablero, int jugador){
		List<BoardSlot> Slot = new ArrayList<>();
		if(tablero.getSlot(miFila, miCol+1).getCard() != null) {
			Slot.add(tablero.getSlot(miFila,  miCol+jugador));
		}
			
		return Slot;
	}

	public void receiveDamage(int fil, int col, int damageTaken) {
		vida-=damageTaken;
		
	
	}
	
	public Carta(int vida, int daño, int coste, String nombre) {
		this.vida = vida;
		this.daño = daño;
		this.coste = coste;
		this.nombre = nombre;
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
