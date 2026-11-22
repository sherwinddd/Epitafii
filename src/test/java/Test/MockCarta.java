package Test;
import codi.Carta;
import codi.Tablero;
import codi.BoardSlot;
import java.util.List;
import java.util.ArrayList;

public class MockCarta extends Carta {
	private List<BoardSlot> ListaObjetivos;

	public MockCarta(int vida, int daño, int coste, String nombre) {
		super(vida, daño, coste, nombre);
		ListaObjetivos = new ArrayList<>();
		
	}
	
	public void agregarObjetivo(BoardSlot objetivo) {ListaObjetivos.add(objetivo);}
	
	@Override
	public List<BoardSlot> getObjetivos(int miFila, int miCol, Tablero tablero, int jugador){
		return ListaObjetivos;
	}
	
	@Override
	public void receiveDamage(int fil, int col, int damageTaken)
	{
		vida-=damageTaken;
		if (vida < 0)
			vida = 0;
	}
}