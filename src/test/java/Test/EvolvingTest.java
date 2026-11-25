package Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import codi.*;
import org.junit.jupiter.api.Test;

class EvolvingTest {

	private Tablero tablero;
	private Evolving evolving;
	private static final int JUGADOR_1 = 1;
	private static final int JUGADOR_2 = -1;

	@BeforeEach
	void setUp() {
		tablero = mock(Tablero.class);
		evolving = new Evolving(4, 2, 2, "Evolving");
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
	
	@Test
	void testEvolvingConstructor() {
		assertEquals(evolving.getHealth(), 4);
		assertEquals(evolving.getDamage(), 2);
		assertEquals(evolving.getCost(), 2);
		assertEquals(evolving.getName(), "Evolving");
	}
	
	/* ------------------ test evolve ------------------*/
	
	@Test
	void testEvolve() {
		evolving.Evolve();
		assertEquals(3, evolving.getDamage());
		assertEquals(5, evolving.getHealth());
		assertTrue(evolving.hasEvolved());
	}
	
	@Test
	void testEvolveSolamentMilloraUnaVegada() {
		evolving.Evolve();
		evolving.Evolve();
		assertEquals(3, evolving.getDamage());
		assertEquals(5, evolving.getHealth());
		assertTrue(evolving.hasEvolved());
	}


}
