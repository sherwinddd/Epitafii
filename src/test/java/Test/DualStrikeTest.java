package Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import codi.BoardSlot;
import codi.Carta;
import codi.DualStrike;
import codi.Tablero;

class DualStrikeTest {
	private Tablero tablero;
	private DualStrike cartaDual;
	private static final int JUGADOR_1 = 1;
	private static final int JUGADOR_2 = -1;

	@BeforeEach
	void setUp() {
		tablero = mock(Tablero.class);
		cartaDual = new DualStrike(4, 2, 2, "Mantis");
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

	/* -------------------- getObjetivos: Casos centrals -------------------- */

	/* particio equivalent: posició central J1 retorna les 2 diagonals frontals */
	@Test
	void testGetObjetivosJ1PosicionCentralDevuelveDosDiagonales() {
		BoardSlot diagSuperior = ponerSlot(0, 2, enemigo());
		BoardSlot diagInferior = ponerSlot(2, 2, null);
		ponerSlot(1, 2, enemigo());

		List<BoardSlot> objetivos = cartaDual.getObjetivos(1, 1, tablero, JUGADOR_1);

		assertEquals(2, objetivos.size());
		assertTrue(objetivos.contains(diagSuperior));
		assertTrue(objetivos.contains(diagInferior));
	}
	
	/* particio equivalent: posició central J2 */
	@Test
	void testGetObjetivosJ2PosicionCentralDevuelveDosDiagonales() {
		BoardSlot diagSuperior = ponerSlot(0, 1, enemigo());
		BoardSlot diagInferior = ponerSlot(2, 1, enemigo());
		ponerSlot(1, 1, enemigo()); //la de davant no ha de ser un objectiu

		List<BoardSlot> objetivos = cartaDual.getObjetivos(1, 2, tablero, JUGADOR_2);

		assertEquals(2, objetivos.size());
		assertTrue(objetivos.contains(diagSuperior));
		assertTrue(objetivos.contains(diagInferior));
	}
	
	/* ------------- valors limit-----------------------------------*/
	@Test
	void testGetObjetivosSuperiorDiagonalInferior() { //fila 0, sol existeix la diag inferior
		BoardSlot diagInferior = ponerSlot(1, 2, enemigo());

		List<BoardSlot> objetivos = cartaDual.getObjetivos(0, 1, tablero, JUGADOR_1);

		assertEquals(1, objetivos.size());
		assertEquals(diagInferior, objetivos.get(0));
	}
	
	@Test
	void testGetObjetivosInferiorDiagonalSuperior() {
		BoardSlot diagSuperior = ponerSlot(2, 2, null);

		List<BoardSlot> objetivos = cartaDual.getObjetivos(3, 1, tablero, JUGADOR_1);

		assertEquals(1, objetivos.size());
		assertSame(diagSuperior, objetivos.get(0));
	}
	
	// Cualquier jugador distinto de 1 y -1 es inválido (fronteras: 0, 2, -2)
		@ParameterizedTest
		@ValueSource(ints = { 0, 2, -2, 100 })
		void testGetObjetivosRechazaJugadoresInvalidos(int jugador) {
			assertThrows(IllegalArgumentException.class,
					() -> cartaDual.getObjetivos(1, 1, new Tablero(), jugador));
		}

		// Columna de borde: la columna objetivo cae fuera del tablero, así que no hay objetivos
		@Test
		void testGetObjetivosJ1EnUltimaColumnaDevuelveListaVacia() {
			assertTrue(cartaDual.getObjetivos(1, 3, new Tablero(), JUGADOR_1).isEmpty());
		}

		@Test
		void testGetObjetivosJ2EnPrimeraColumnaDevuelveListaVacia() {
			assertTrue(cartaDual.getObjetivos(1, 0, new Tablero(), JUGADOR_2).isEmpty());
		}

		// Fronteras de fila: la 0 y la 3 solo tienen una diagonal; la 1 y la 2 tienen dos
		@ParameterizedTest
		@CsvSource({ "0,1", "1,2", "2,2", "3,1" })
		void testGetObjetivosNumeroDeDiagonalesSegunLaFila(int fila, int esperados) {
			assertEquals(esperados, cartaDual.getObjetivos(fila, 1, new Tablero(), JUGADOR_1).size());
		}
	
	
	/* --------------------- test que han de fallar ----------------------*/
	
	@Test
	void testGetObjetivosJugadorInvalido() {
		BoardSlot diagSuperior = ponerSlot(2, 2, null);

		assertThrows(IllegalArgumentException.class, ()->{cartaDual.getObjetivos(3, 1, tablero, 3);});
	}
	
	
	

}