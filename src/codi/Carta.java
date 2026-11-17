package codi;
import java.util.List;
import java.util.ArrayList;

public class Carta {

	public List<BoardSlot> getObjetivos(int miFila, int miCol, Tablero tablero){}

	public void receiveDamage(int fil, int col, int damageTaken) {}
	
	public Carta(int vida, int daño, int coste, String nombre) {}
	
	public int getDamage() { return this.daño;}
	public int getHealth() {return this.vida;}
	public int getCost() {return this.coste;}
	public String getName() { return this.nombre;}
	
	protected int vida;
	protected int daño;
	protected int coste;
	protected String nombre;
}