package Test;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import codi.BoardSlot;
import codi.Carta;
import codi.Tablero;

class BoardSlotTest {

	private BoardSlot slot;

	@BeforeEach
	void setUp() {
		slot = new BoardSlot(1, 2);
	}

	/* ---------------------------- Helpers ---------------------------- */

	/** n casillas vacías para usar como objetivos. */
	private List<BoardSlot> objetivosVacios(int n) {
		List<BoardSlot> objetivos = new ArrayList<>();
		for (int i = 0; i < n; i++)
			objetivos.add(new BoardSlot(0, i % Tablero.COLS));
		return objetivos;
	}

	/** Casilla ocupada por un MockCarta, que registra los golpes que recibe. */
	private BoardSlot objetivoOcupado(int fila, int col, MockCarta carta) {
		BoardSlot objetivo = new BoardSlot(fila, col);
		objetivo.placeCard(carta);
		return objetivo;
	}

	/* ------------------------------ Constructor ------------------------------ */

	@Test
	void testConstructorGuardaLaPosicionYEmpiezaVacia() {
		assertEquals(1, slot.getRow());
		assertEquals(2, slot.getCol());
		assertTrue(slot.isEmpty());
		assertNull(slot.getCard());
	}

	// Fronteras del tablero: las cuatro esquinas
	@ParameterizedTest
	@CsvSource({ "0,0", "0,3", "3,0", "3,3" })
	void testConstructorEnLasEsquinasDelTablero(int fila, int col) {
		BoardSlot esquina = new BoardSlot(fila, col);

		assertEquals(fila, esquina.getRow());
		assertEquals(col, esquina.getCol());
		assertTrue(esquina.isEmpty());
	}

	/* ------------------- placeCard / getCard / isEmpty / removeCard ------------------- */

	@Test
	void testPlaceCardGuardaLaCartaYLaCasillaDejaDeEstarVacia() {
		Carta carta = new Carta(2, 1, 1, "Carta");

		slot.placeCard(carta);

		assertFalse(slot.isEmpty());
		assertSame(carta, slot.getCard());
	}

	@Test
	void testPlaceCardSobreCasillaOcupadaSustituyeLaCarta() {
		Carta primera = new Carta(2, 1, 1, "Primera");
		Carta segunda = new Carta(3, 1, 1, "Segunda");
		slot.placeCard(primera);

		slot.placeCard(segunda);

		assertSame(segunda, slot.getCard());
	}

	@Test
	void testPlaceCardNullVaciaLaCasilla() {
		slot.placeCard(new Carta(2, 1, 1, "Carta"));

		slot.placeCard(null);

		assertTrue(slot.isEmpty());
	}

	@Test
	void testRemoveCardDevuelveLaCartaYVaciaLaCasilla() {
		Carta carta = new Carta(2, 1, 1, "Carta");
		slot.placeCard(carta);

		Carta retirada = slot.removeCard();

		assertSame(carta, retirada);
		assertTrue(slot.isEmpty());
	}

	@Test
	void testRemoveCardEnCasillaVaciaDevuelveNull() {
		assertNull(slot.removeCard());
		assertTrue(slot.isEmpty());
	}

	/* --------------------------------- isDead --------------------------------- */

	@Test
	void testIsDeadDeUnaCasillaVaciaEsVerdadero() {
		assertTrue(slot.isDead());
	}

	// Fronteras de la vida: 5 (sana), 1 (última vida), 0 (muerta), -1 (por debajo de la frontera)
	@ParameterizedTest
	@CsvSource({ "5,false", "1,false", "0,true", "-1,true" })
	void testIsDeadSegunLaVidaDeLaCarta(int vida, boolean esperado) {
		slot.placeCard(new Carta(vida, 1, 1, "Carta"));

		assertEquals(esperado, slot.isDead());
	}

	/* ------------------------------- recieveDamage ------------------------------- */

	@Test
	void testRecieveDamageReduceLaVidaDeLaCarta() {
		Carta carta = new Carta(5, 1, 1, "Carta");
		slot.placeCard(carta);

		slot.recieveDamage(0, 0, 2);

		assertEquals(3, carta.getHealth());
	}

	@Test
	void testRecieveDamagePasaALaCartaLaPosicionDelAtacanteYElDaño() {
		MockCarta carta = new MockCarta(5, 1, 1, "Mock");
		slot.placeCard(carta);

		slot.recieveDamage(3, 0, 4);

		assertEquals(1, carta.getVecesQueRecibioDaño());
		assertEquals(3, carta.getFilaAtacante());
		assertEquals(0, carta.getColAtacante());
		assertEquals(4, carta.getUltimoDaño());
	}

	/* ----------------------- doDamage (bucle sobre los objetivos) ----------------------- */

	// El atacante está en la casilla (1,2) y tiene 3 de daño
	@Test
	void testDoDamageSinObjetivosNoHaceDaño() {
		slot.placeCard(new Carta(5, 3, 1, "Atacante"));

		assertEquals(0, slot.doDamage(new ArrayList<>()));
	}

	// Bucle simple: 1, 2, 3 y 4 objetivos vacíos (4 = máximo, el Sniper) suman daño directo
	@ParameterizedTest
	@CsvSource({ "1,3", "2,6", "3,9", "4,12" })
	void testDoDamageSobreCasillasVaciasSumaDañoDirecto(int objetivos, int esperado) {
		slot.placeCard(new Carta(5, 3, 1, "Atacante"));

		assertEquals(esperado, slot.doDamage(objetivosVacios(objetivos)));
	}

	@Test
	void testDoDamageSobreObjetivoOcupadoNoSumaDañoDirecto() {
		slot.placeCard(new Carta(5, 3, 1, "Atacante"));
		MockCarta victima = new MockCarta(5, 1, 1, "Victima");
		List<BoardSlot> objetivos = List.of(objetivoOcupado(1, 1, victima));

		int directo = slot.doDamage(objetivos);

		assertEquals(0, directo);
		assertEquals(1, victima.getVecesQueRecibioDaño());
		assertEquals(3, victima.getUltimoDaño());
		assertEquals(1, victima.getFilaAtacante());   // la posición del atacante, no la del objetivo
		assertEquals(2, victima.getColAtacante());
	}

	@Test
	void testDoDamageConObjetivosVaciosYOcupadosMezclados() {
		slot.placeCard(new Carta(5, 3, 1, "Atacante"));
		MockCarta victima = new MockCarta(5, 1, 1, "Victima");
		List<BoardSlot> objetivos = List.of(
				new BoardSlot(0, 1),
				objetivoOcupado(1, 1, victima),
				new BoardSlot(2, 1));

		int directo = slot.doDamage(objetivos);

		assertEquals(6, directo);                      // solo cuentan las dos casillas vacías
		assertEquals(1, victima.getVecesQueRecibioDaño());
	}

	@Test
	void testDoDamageConAtacanteSinDañoDevuelveCero() {
		slot.placeCard(new Carta(1, 0, 0, "Sacrificio"));

		assertEquals(0, slot.doDamage(objetivosVacios(2)));
	}

	/* ------------------------------- getObjetivos ------------------------------- */

	@Test
	void testGetObjetivosDeCasillaVaciaDevuelveListaVacia() {
		assertTrue(slot.getObjetivos(new Tablero(), 1).isEmpty());
	}

	// Se delega en la carta con la posición de la casilla y el jugador recibido
	@ParameterizedTest
	@CsvSource({ "1", "-1" })
	void testGetObjetivosDelegaEnLaCartaConSuPosicionYElJugador(int jugador) {
		MockCarta carta = new MockCarta(5, 1, 1, "Mock");
		BoardSlot objetivo = new BoardSlot(1, 3);
		carta.agregarObjetivo(objetivo);
		slot.placeCard(carta);

		List<BoardSlot> objetivos = slot.getObjetivos(new Tablero(), jugador);

		assertEquals(1, carta.getLlamadasGetObjetivos());
		assertEquals(1, carta.getUltimaFila());
		assertEquals(2, carta.getUltimaCol());
		assertEquals(jugador, carta.getUltimoJugador());
		assertEquals(1, objetivos.size());
		assertSame(objetivo, objetivos.get(0));
	}

	/* --------------------------------- endTurn --------------------------------- */

	@Test
	void testEndTurnEnCasillaVaciaNoFalla() {
		assertDoesNotThrow(() -> slot.endTurn());
	}

	@Test
	void testEndTurnAvisaALaCartaUnaSolaVez() {
		MockCarta carta = new MockCarta(5, 1, 1, "Mock");
		slot.placeCard(carta);

		slot.endTurn();

		assertEquals(1, carta.getVecesEndTurn());
	}
}
