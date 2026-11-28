package Test;

import java.util.ArrayList;
import java.util.List;
import codi.Tablero;
import static org.junit.jupiter.api.Assertions.*;
import codi.Carta;
import codi.BoardSlot;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;



import org.junit.jupiter.api.Test;

class CartaTest {
	private Tablero tablero;
    private Carta carta;
    private static final int JUGADOR_1 = 1;
	private static final int JUGADOR_2 = -1;
	
	@BeforeEach
    void setUp() {
        tablero = mock(Tablero.class);
        carta = new Carta(5, 2, 1, "Soldado");
    }
	/* ---------------------------- Helpers ---------------------------- */

	/**
	 * Fa que el tauler (mock) retorni un BoardSlot real a (fila, col), amb la
	 * carta indicada o buit si contenido és null.
	 */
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

	/** Posa un enemic a les 8 caselles veïnes de (fila, col). */
	private void rodearDeEnemigos(int fila, int col) {
		for (int f = fila - 1; f <= fila + 1; f++) {
			for (int c = col - 1; c <= col + 1; c++) {
				if (f != fila || c != col) {
					ponerSlot(f, c, enemigo());
				}
			}
		}
	}

	/* ------------------------- Constructor i getters ------------------------- */

	@Test
	void testCarta() {
		assertEquals(5, carta.getHealth());
		assertEquals(2, carta.getDamage());
		assertEquals(1, carta.getCost());
		assertEquals("Soldado", carta.getName());
	}

	/* ---------------------------- receiveDamage ---------------------------- */

	@Test
	void testReceiveDamageRestaVida() {
		carta.receiveDamage(0, 0, 2);

		assertEquals(3, carta.getHealth());
	}

	@Test
	void testReceiveDamageAcumulat() {
		carta.receiveDamage(0, 0, 2);
		carta.receiveDamage(0, 0, 1);

		assertEquals(2, carta.getHealth());
	}

	@Test
	void testReceiveDamageCeroEsIgual() {
		carta.receiveDamage(0, 0, 0);

		assertEquals(5, carta.getHealth());
	}

	@Test
	void testReceiveDamageTotalIgualaZero() {
		carta.receiveDamage(0, 0, 5);

		assertEquals(0, carta.getHealth());
	}

	@Test
	void testReceiveDamageOverKill() {
		carta.receiveDamage(0, 0, 99);

		assertEquals(0, carta.getHealth());
	}

	@Test
	void testReceiveDamageNoAlteraAtributs() {
		carta.receiveDamage(0, 0, 2);

		assertEquals(2, carta.getDamage());
		assertEquals(1, carta.getCost());
		assertEquals("Soldado", carta.getName());
	}

	/* ---------------------------- getObjetivos ---------------------------- */

	/* hi ha una carta al davant */
	@Test
	void testGetObjetivosHiHaCartaAlDavant() {
		BoardSlot slotDavant = ponerSlot(1, 2, enemigo());

		List<BoardSlot> objetivos = carta.getObjetivos(1, 1, tablero, JUGADOR_1);

		assertEquals(1, objetivos.size());
		assertSame(slotDavant, objetivos.get(0));
		assertEquals(1, objetivos.get(0).getRow());
		assertEquals(2, objetivos.get(0).getCol());
	}

	/* la casella del davant és buida */
	@Test
	void testGetObjetivosSlotDelanteVacio() {
		BoardSlot davant = ponerSlot(1, 2, null);

		List<BoardSlot> objetivos = carta.getObjetivos(1, 1, tablero, JUGADOR_1);

		assertEquals(1, objetivos.size());
		assertSame(davant, objetivos.get(0));
		assertTrue(objetivos.get(0).isEmpty());
	}

	/* hi ha cartes en diagonal, però no al davant */
	@Test
	void testGetObjetivosCartaEnDiagonalNoObjectiu() {
		ponerSlot(0, 2, enemigo());
		ponerSlot(2, 2, enemigo());
		BoardSlot davant = ponerSlot(1, 2, null);

		List<BoardSlot> objetivos = carta.getObjetivos(1, 1, tablero, JUGADOR_1);

		assertEquals(1, objetivos.size());
		assertSame(davant, objetivos.get(0));
	}

	/* cartes a dalt, a baix i al darrere tampoc són objectiu */
	@Test
	void testGetObjetivosIgnoraCartasQueNoEstanAlDavant() {
		rodearDeEnemigos(1, 1);
		BoardSlot davant = ponerSlot(1, 2, null); // el del davant queda buit

		List<BoardSlot> objetivos = carta.getObjetivos(1, 1, tablero, JUGADOR_1);

		assertEquals(1, objetivos.size());
		assertSame(davant, objetivos.get(0));
	}

	/* encara que hi hagi cartes al voltant, només retorna la del davant */
	@Test
	void testGetObjetivosSoloDevuelveLaDeDelante() {
		rodearDeEnemigos(1, 1);
		BoardSlot slotDavant = ponerSlot(1, 2, enemigo());

		List<BoardSlot> objetivos = carta.getObjetivos(1, 1, tablero, JUGADOR_1);

		assertEquals(1, objetivos.size());
		assertSame(slotDavant, objetivos.get(0));
	}

	/* ------------------- getObjetivos: segons el jugador ------------------- */

	/* el jugador 2 mira a l'esquerra */
	@Test
	void testGetObjetivosJ2() {
		BoardSlot slotDavant = ponerSlot(1, 1, enemigo());

		List<BoardSlot> objetivos = carta.getObjetivos(1, 2, tablero, JUGADOR_2);

		assertEquals(1, objetivos.size());
		assertSame(slotDavant, objetivos.get(0));
		assertEquals(1, objetivos.get(0).getRow());
		assertEquals(1, objetivos.get(0).getCol());
	}

	/* el jugador 2 no ataca cap a la dreta encara que hi hagi una carta */
	@Test
	void testGetObjetivosJugador2IgnoraDerecha() {
		ponerSlot(1, 3, enemigo());
		BoardSlot davant = ponerSlot(1, 1, null);

		List<BoardSlot> objetivos = carta.getObjetivos(1, 2, tablero, JUGADOR_2);

		assertEquals(1, objetivos.size());
		assertSame(davant, objetivos.get(0));
	}

	/* el jugador 1 no ataca cap a l'esquerra encara que hi hagi una carta */
	@Test
	void testGetObjetivosJugador1IgnoraLaIzquierda() {
		ponerSlot(1, 0, enemigo());
		BoardSlot davant = ponerSlot(1, 2, null);

		List<BoardSlot> objetivos = carta.getObjetivos(1, 1, tablero, JUGADOR_1);

		assertEquals(1, objetivos.size());
		assertSame(davant, objetivos.get(0));
	}

	/* la resta de veïns tampoc compta per al jugador 2 */
	@Test
	void testGetObjetivosJugador2IgnoraCartasQueNoEstanAlDavant() {
		rodearDeEnemigos(1, 2);
		BoardSlot davant = ponerSlot(1, 1, null);

		List<BoardSlot> objetivos = carta.getObjetivos(1, 2, tablero, JUGADOR_2);

		assertEquals(1, objetivos.size());
		assertSame(davant, objetivos.get(0));
	}
	
	// Fronteras del tablero: 0 y 3 son válidos
	@ParameterizedTest
	@CsvSource({ "0,0", "0,3", "3,0", "3,3" })
	void testReceiveDamageAceptaCoordenadasEnLasEsquinasDelTablero(int fila, int col) {
		assertDoesNotThrow(() -> carta.receiveDamage(fila, col, 1));

		assertEquals(4, carta.getHealth());
	}

	// Fronteras del tablero: -1 y 4 no lo son (cada eje por separado y combinados)
	@ParameterizedTest
	@CsvSource({ "-1,0", "4,0", "0,-1", "0,4", "-1,-1", "4,4" })
	void testReceiveDamageLanzaExcepcionConCoordenadasFueraDelTablero(int fila, int col) {
		assertThrows(IllegalArgumentException.class, () -> carta.receiveDamage(fila, col, 1));
			assertEquals(5, carta.getHealth());   // un intento fallido no cambia la vida
	}
		@Test
	void testReceiveDamageLanzaExcepcionConDañoNegativo() {
	
		assertThrows(IllegalArgumentException.class, () -> carta.receiveDamage(0, 0, -1));

		assertEquals(5, carta.getHealth());
	}

		// Fronteras del daño respecto a la vida (5): vida-1, vida y vida+1
		@ParameterizedTest
		@CsvSource({ "4,1", "5,0", "6,0" })
		void testReceiveDamageFronteraDeLaVida(int daño, int vidaEsperada) {
			carta.receiveDamage(0, 0, daño);

			assertEquals(vidaEsperada, carta.getHealth());
		}

		// Regresión: un segundo golpe a una carta ya a 0 (mismo turno) no falla ni deja vida negativa
		@Test
		void testReceiveDamageSobreCartaYaMuertaNoFallaYSigueEnCero() {
			carta.receiveDamage(0, 0, 5);

			assertDoesNotThrow(() -> carta.receiveDamage(0, 0, 3));

			assertEquals(0, carta.getHealth());
		}


		// J1 en la columna 3 miraría a la 4 y J2 en la 0 a la -1: el tablero real lanza excepción de índice
		@ParameterizedTest
		@CsvSource({ "3,1", "0,-1" })
		void testGetObjetivosMirandoFueraDelTableroLanzaExcepcionDeIndice(int col, int jugador) {
			Tablero real = new Tablero();

			assertThrows(ArrayIndexOutOfBoundsException.class, () -> carta.getObjetivos(0, col, real, jugador));
		}
	}
