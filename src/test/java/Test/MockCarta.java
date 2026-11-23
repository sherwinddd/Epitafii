package Test;
import codi.Carta;
import codi.Tablero;
import codi.BoardSlot;
import java.util.List;
import java.util.ArrayList;

public class MockCarta extends Carta {
	private List<BoardSlot> ListaObjetivos;
	// Registre de les crides a getObjetivos
	private int llamadasGetObjetivos = 0;
	private int ultimaFila;
	private int ultimaCol;
	private int ultimoJugador;

	// Registre de les crides a receiveDamage
	private int vecesQueRecibioDaño = 0;
	private int ultimoDaño;
	private int filaAtacante;
	private int colAtacante;
	
	private int vecesEndTurn = 0;
	private int dañosRecibidosCuandoEndTurn = -1;

	public MockCarta(int vida, int daño, int coste, String nombre) {
		super(vida, daño, coste, nombre);
		ListaObjetivos = new ArrayList<>();
		
	}
	
	public void agregarObjetivo(BoardSlot objetivo) {ListaObjetivos.add(objetivo);}
	
	@Override
	public List<BoardSlot> getObjetivos(int miFila, int miCol, Tablero tablero, int jugador) {
	    llamadasGetObjetivos++;
	    ultimaFila = miFila;
	    ultimaCol = miCol;
	    ultimoJugador = jugador;
	    return ListaObjetivos;
	}

	@Override
	public void receiveDamage(int fil, int col, int damageTaken) {
		vecesQueRecibioDaño++;
		filaAtacante = fil;
		colAtacante = col;
		ultimoDaño = damageTaken;
	}
	
	@Override
	public void endTurn() {
	    vecesEndTurn++;
	    dañosRecibidosCuandoEndTurn = vecesQueRecibioDaño;
	}

	public int getVecesEndTurn() { return vecesEndTurn; }
	public int getDañosRecibidosCuandoEndTurn() { return dañosRecibidosCuandoEndTurn; }

	// ---- Getters del registre de getObjetivos ----
	public int getLlamadasGetObjetivos() { return llamadasGetObjetivos; }
	public int getUltimaFila() { return ultimaFila; }
	public int getUltimaCol() { return ultimaCol; }
	public int getUltimoJugador() { return ultimoJugador; }

	// ---- Getters del registre de receiveDamage ----
	public int getVecesQueRecibioDaño() { return vecesQueRecibioDaño; }
	public int getUltimoDaño() { return ultimoDaño; }
	public int getFilaAtacante() { return filaAtacante; }
	public int getColAtacante() { return colAtacante; }
}