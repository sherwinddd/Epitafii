package Test;

import codi.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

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
	
	@Test
	void testTrippleStrike() {
		TrippleStrike t1 = new TrippleStrike(2,1,2,"Triple");
		
		assertEquals(t1.getHealth(), 2);
		assertEquals(t1.getDamage(), 1);
		assertEquals(t1.getCost(), 2);
		assertEquals(t1.getName(), "Triple");
	}
	
	/* comprovem que, donat un cert cas, retorna els valors esperats*/

	@Test
	void testTrippleStrikeDevuelveTresSlots() { //ens assegurem que en el cas en el que estigui en una posicio central, retorna 3 slots
		TrippleStrike carta = new TrippleStrike(2, 1, 2, "Triple");
		List<BoardSlot> objetivos = carta.getObjetivos(2, 2, tablero, JUGADOR_2);
		assertEquals(3, objetivos.size());
		
		assertSame(tablero.getSlot(1, 1), objetivos.get(0));
		assertSame(tablero.getSlot(2, 1), objetivos.get(1));
		assertSame(tablero.getSlot(3, 1), objetivos.get(2));
	}
	
	@Test
	void testTrippleStrikeEnBordeDevuelveDosSlots() { //ens assegurem que, quan esta en una de les bandes, retorna solament 2 slots
		TrippleStrike carta = new TrippleStrike(2, 1, 2, "Triple");

		assertEquals(2, carta.getObjetivos(3, 1, tablero, JUGADOR_1).size());
	}
	
	@Test
	void testDireccionInvalida() { //valors frontera: provem que si li passem una direccio que no es ni jugador 1 (1) ni 2 (-1) retorna una excepcio
		DualStrike dual = new DualStrike(2, 1, 1, "Dual");
		TrippleStrike triple = new TrippleStrike(2, 1, 2, "Triple");

		assertThrows(IllegalArgumentException.class, () -> dual.getObjetivos(1, 1, tablero, 0));
		assertThrows(IllegalArgumentException.class, () -> triple.getObjetivos(1, 1, tablero, 2));
	}
	
	// Cualquier jugador distinto de 1 y -1 es inválido (fronteras: 0, 2, -2)
		@ParameterizedTest
		@ValueSource(ints = { 0, 2, -2, 100 })
		void testGetObjetivosRechazaJugadoresInvalidos(int jugador) {
			assertThrows(IllegalArgumentException.class,
					() -> cartaTriple.getObjetivos(1, 1, new Tablero(), jugador));
		}

		// Columna de borde: la columna objetivo cae fuera del tablero, así que no hay objetivos
		@Test
		void testGetObjetivosJ1EnUltimaColumnaDevuelveListaVacia() {
			assertTrue(cartaTriple.getObjetivos(1, 3, new Tablero(), JUGADOR_1).isEmpty());
		}

		@Test
		void testGetObjetivosJ2EnPrimeraColumnaDevuelveListaVacia() {
			assertTrue(cartaTriple.getObjetivos(1, 0, new Tablero(), JUGADOR_2).isEmpty());
		}

		// Fronteras de fila: la 0 y la 3 tienen dos objetivos; la 1 y la 2 tienen tres
		@ParameterizedTest
		@CsvSource({ "0,2", "1,3", "2,3", "3,2" })
		void testGetObjetivosNumeroDeObjetivosSegunLaFila(int fila, int esperados) {
			assertEquals(esperados, cartaTriple.getObjetivos(fila, 1, new Tablero(), JUGADOR_1).size());
		}

}
