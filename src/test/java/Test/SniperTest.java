package Test;
import codi.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class SniperTest {
	
	private Tablero tablero;
	private Sniper cartaSniper;
	private static final int JUGADOR_1 = 1;
	private static final int JUGADOR_2 = -1;

	@BeforeEach
	void setUp() {
		tablero = mock(Tablero.class);
		cartaSniper = new Sniper(4, 2, 2, "Sniper");
	}
	
	/* ---------------------------- Helpers ---------------------------- */

	private BoardSlot ponerSlot(int fila, int col, Carta contenido) {
		BoardSlot slot = new BoardSlot(fila, col);
		if (contenido != null) {
			slot.placeCard(contenido);
		}
		when(tablero.getSlot(fila, col)).thenReturn(slot);
		return slot;
	}

	private Carta enemigo() {
		return new Carta(3, 1, 1, "Enemigo");
	}
	
	@Test
	void testSniper() {
		assertEquals(cartaSniper.getHealth(), 4);
		assertEquals(cartaSniper.getDamage(), 2);
		assertEquals(cartaSniper.getCost(), 2);
		assertEquals(cartaSniper.getName(), "Sniper");
	}
	
	/* ----------------------- test getObjetivos ----------------------------- */

	@Test
	void testGetObjetivosSniperColumna() {
		BoardSlot elegido = ponerSlot(3, 2, null);
		List<BoardSlot> objetivos = cartaSniper.getObjetivos(0, 1, tablero, JUGADOR_1, 3);
		assertEquals(1, objetivos.size());
		assertEquals(elegido, objetivos.get(0));
	}
	
	@Test
	void testSniperPermiteEmptySlot() {
		assertEquals(tablero.getSlot(0, 1), cartaSniper.getObjetivos(2, 2, tablero, JUGADOR_2, 0).get(0));
	}
	
	//comprovem que solament ataca des de la columna 1 (en el cas de j1) o 2 (en el cas de j2)
	@Test
	void testSniperNoAtacaDesdeColumnaInicial() {
		Sniper carta = new Sniper(1, 1, 1, "Sniper");

		assertTrue(carta.getObjetivos(0, 0, tablero, JUGADOR_1, 2).isEmpty());
		assertTrue(carta.getObjetivos(3, 3, tablero, JUGADOR_2, 1).isEmpty());
	}

}
