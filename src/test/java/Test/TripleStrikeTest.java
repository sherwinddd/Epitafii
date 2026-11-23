package Test;

import codi.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class TripleStrikeTest {
	
	private Tablero tablero;
	private TrippleStrike cartaTriple;
	private static final int JUGADOR_1 = 1;
	private static final int JUGADOR_2 = -1;

	@BeforeEach
	void setUp() {
		tablero = mock(Tablero.class);
		cartaTriple = new TrippleStrike(4, 2, 2, "Mantis");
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
	
	/* comprovem que, donat un cert cas, retorna els valors esperats*/

	@Test
	void testTrippleStrikeDevuelveTresSlots() {
		TrippleStrike carta = new TrippleStrike(2, 1, 2, "Triple");
		List<BoardSlot> objetivos = carta.getObjetivos(2, 2, tablero, JUGADOR_2);
		assertEquals(3, objetivos.size());
		
		assertSame(tablero.getSlot(1, 1), objetivos.get(0));
		assertSame(tablero.getSlot(2, 1), objetivos.get(1));
		assertSame(tablero.getSlot(3, 1), objetivos.get(2));
	}
	@Test
	void testTrippleStrike() {
		TrippleStrike t1 = new TrippleStrike(2,1,2,"Triple");
		
		assertEquals(t1.getHealth(), 2);
		assertEquals(t1.getDamage(), 1);
		assertEquals(t1.getCost(), 2);
		assertEquals(t1.getName(), "Triple");
	}

}
