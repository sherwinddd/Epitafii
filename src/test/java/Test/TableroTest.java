package Test;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import codi.Tablero;

class TableroTest {

	private Tablero tablero;

	@BeforeEach
	void setUp() {
		tablero = new Tablero();
	}
	/** Carta mock amb la vida i el dany indicats. Per defecte no ataca a ningú. */
	private MockCarta nuevaCarta(int vida, int daño, String nombre) {
		return new MockCarta(vida, daño, 1, nombre);
	}
	
	/** Atacante en el frente con un único objetivo vacío: suma 'daño' de daño directo. */
	private void atacarEspacioVacio(int fila, int col, int daño) {
	    MockCarta atacante = nuevaCarta(5, daño, "Atacante");
	    int colObjetivo = (col == 1) ? 2 : 1;
	    tablero.placeCard(fila, col, atacante);
	    atacante.agregarObjetivo(tablero.getSlot(fila, colObjetivo));
	}

	/* ----------------------------- efectuarTurno ----------------------------- */

	@Test
	void testEfectuarTurnoConTableroVacioNoFalla() {
		assertDoesNotThrow(() -> tablero.efectuarTurno());
	}

	@Test
	void testLasCartasDeAtrasAvanzanAlFrente() {
		MockCarta jugador1 = nuevaCarta(5, 1, "J1");
		MockCarta jugador2 = nuevaCarta(5, 1, "J2");
		tablero.placeCard(1, 0, jugador1);
		tablero.placeCard(1, 3, jugador2);

		tablero.efectuarTurno();

		assertSame(jugador1, tablero.getSlot(1, 1).getCard());
		assertSame(jugador2, tablero.getSlot(1, 2).getCard());
		assertTrue(tablero.getSlot(1, 0).isEmpty());
		assertTrue(tablero.getSlot(1, 3).isEmpty());
	}

	@Test
	void testUnaCartaNoAvanzaSiElDestinoEstaOcupado() {
		MockCarta espera = nuevaCarta(5, 1, "Espera");
		MockCarta delante = nuevaCarta(5, 1, "Delante");
		tablero.placeCard(1, 0, espera);
		tablero.placeCard(1, 1, delante);

		tablero.efectuarTurno();

		assertSame(espera, tablero.getSlot(1, 0).getCard());
		assertSame(delante, tablero.getSlot(1, 1).getCard());
	}

	@Test
	void testElAtacanteDañaALaCartaObjetivo() {
		MockCarta atacante = nuevaCarta(5, 3, "Atacante");
		MockCarta defensor = nuevaCarta(5, 1, "Defensor");
		tablero.placeCard(1, 1, atacante);
		tablero.placeCard(1, 2, defensor);
		atacante.agregarObjetivo(tablero.getSlot(1, 2)); // el mock devolverà aquest objectiu

		tablero.efectuarTurno();

		assertEquals(1, defensor.getVecesQueRecibioDaño());
		assertEquals(3, defensor.getUltimoDaño());
		assertEquals(1, defensor.getFilaAtacante());
		assertEquals(1, defensor.getColAtacante());
		assertEquals(0, atacante.getVecesQueRecibioDaño()); // el defensor no té objectius
	}

	@Test
	void testCadaColumnaDelFrenteCalculaConSuJugador() {
		MockCarta izquierda = nuevaCarta(5, 1, "Izquierda");
		MockCarta derecha = nuevaCarta(5, 1, "Derecha");
		tablero.placeCard(2, 1, izquierda);
		tablero.placeCard(2, 2, derecha);

		tablero.efectuarTurno();

		assertEquals(1, izquierda.getLlamadasGetObjetivos());
		assertEquals(2, izquierda.getUltimaFila());
		assertEquals(1, izquierda.getUltimaCol());
		assertEquals(1, izquierda.getUltimoJugador());

		assertEquals(1, derecha.getLlamadasGetObjetivos());
		assertEquals(2, derecha.getUltimaFila());
		assertEquals(2, derecha.getUltimaCol());
		assertEquals(-1, derecha.getUltimoJugador());
	}

	@Test
	void testAtacarUnEspacioVacioSumaDañoDirectoAlBalance() {
		MockCarta atacante = nuevaCarta(5, 3, "Atacante");
		tablero.placeCard(1, 1, atacante);
		atacante.agregarObjetivo(tablero.getSlot(1, 2)); // casella buida

		tablero.efectuarTurno();

		assertEquals(3, tablero.getBalance());
	}

	@Test
	void testSeRetiranLasCartasMuertasYSeQuedanLasVivas() {
		MockCarta muerta = nuevaCarta(0, 1, "Muerta");
		MockCarta viva = nuevaCarta(5, 1, "Viva");
		tablero.placeCard(0, 1, muerta);
		tablero.placeCard(3, 2, viva);

		tablero.efectuarTurno();

		assertTrue(tablero.getSlot(0, 1).isEmpty());
		assertSame(viva, tablero.getSlot(3, 2).getCard());
	}
	
	/* ------------------------ Varios objetivos ------------------------ */

	@Test
	void testUnaCartaDañaATodosSusObjetivos() {
	    MockCarta atacante = nuevaCarta(5, 2, "Triple");
	    MockCarta arriba = nuevaCarta(5, 1, "Arriba");
	    MockCarta centro = nuevaCarta(5, 1, "Centro");
	    MockCarta abajo = nuevaCarta(5, 1, "Abajo");
	    tablero.placeCard(1, 1, atacante);
	    tablero.placeCard(0, 2, arriba);
	    tablero.placeCard(1, 2, centro);
	    tablero.placeCard(2, 2, abajo);
	    atacante.agregarObjetivo(tablero.getSlot(0, 2));
	    atacante.agregarObjetivo(tablero.getSlot(1, 2));
	    atacante.agregarObjetivo(tablero.getSlot(2, 2));

	    tablero.efectuarTurno();

	    for (MockCarta objetivo : new MockCarta[] { arriba, centro, abajo }) {
	        assertEquals(1, objetivo.getVecesQueRecibioDaño());
	        assertEquals(2, objetivo.getUltimoDaño());
	        assertEquals(1, objetivo.getFilaAtacante());
	        assertEquals(1, objetivo.getColAtacante());
	    }
	}

	@Test
	void testObjetivosOcupadosYVaciosSeTratanPorSeparado() {
	    MockCarta atacante = nuevaCarta(5, 2, "Triple");
	    MockCarta defensor = nuevaCarta(5, 1, "Defensor");
	    tablero.placeCard(1, 1, atacante);
	    tablero.placeCard(1, 2, defensor);
	    atacante.agregarObjetivo(tablero.getSlot(1, 2)); // ocupado
	    atacante.agregarObjetivo(tablero.getSlot(0, 2)); // vacío
	    atacante.agregarObjetivo(tablero.getSlot(2, 2)); // vacío

	    tablero.efectuarTurno();

	    assertEquals(1, defensor.getVecesQueRecibioDaño());
	    assertEquals(4, tablero.getBalance()); // 2 vacíos * 2 de daño
	}

	@Test
	void testDosAtacantesPuedenGolpearAlMismoObjetivo() {
	    MockCarta atacanteArriba = nuevaCarta(5, 2, "Arriba");
	    MockCarta atacanteAbajo = nuevaCarta(5, 3, "Abajo");
	    MockCarta defensor = nuevaCarta(5, 1, "Defensor");
	    tablero.placeCard(0, 1, atacanteArriba);
	    tablero.placeCard(2, 1, atacanteAbajo);
	    tablero.placeCard(1, 2, defensor);
	    atacanteArriba.agregarObjetivo(tablero.getSlot(1, 2));
	    atacanteAbajo.agregarObjetivo(tablero.getSlot(1, 2));

	    tablero.efectuarTurno();

	    assertEquals(2, defensor.getVecesQueRecibioDaño());
	}

	/* ----------------------------- Sniper ----------------------------- */

	@Test
	void testUnObjetivoEnOtraFilaRecibeDaño() {
	    MockCarta sniper = nuevaCarta(5, 4, "Sniper");
	    MockCarta lejano = nuevaCarta(5, 1, "Lejano");
	    MockCarta cercano = nuevaCarta(5, 1, "Cercano");
	    tablero.placeCard(0, 1, sniper);
	    tablero.placeCard(3, 2, lejano);
	    tablero.placeCard(0, 2, cercano);
	    sniper.agregarObjetivo(tablero.getSlot(3, 2));

	    tablero.efectuarTurno();

	    assertEquals(1, lejano.getVecesQueRecibioDaño());
	    assertEquals(4, lejano.getUltimoDaño());
	    assertEquals(0, cercano.getVecesQueRecibioDaño());
	}

	/* --------------------- Solo ataca el frente --------------------- */

	@Test
	void testLasCartasDeRetaguardiaNoAtacan() {
	    MockCarta esperaJ1 = nuevaCarta(5, 1, "EsperaJ1");
	    MockCarta frenteJ1 = nuevaCarta(5, 1, "FrenteJ1");
	    MockCarta frenteJ2 = nuevaCarta(5, 1, "FrenteJ2");
	    MockCarta esperaJ2 = nuevaCarta(5, 1, "EsperaJ2");
	    tablero.placeCard(1, 0, esperaJ1);
	    tablero.placeCard(1, 1, frenteJ1);
	    tablero.placeCard(1, 2, frenteJ2);
	    tablero.placeCard(1, 3, esperaJ2);

	    tablero.efectuarTurno();

	    assertEquals(0, esperaJ1.getLlamadasGetObjetivos());
	    assertEquals(0, esperaJ2.getLlamadasGetObjetivos());
	    assertEquals(1, frenteJ1.getLlamadasGetObjetivos());
	    assertEquals(1, frenteJ2.getLlamadasGetObjetivos());
	}

	/* ---------------------------- endTurn ---------------------------- */

	@Test
	void testCadaCartaDelFrenteRecibeEndTurnUnaVezPorTurno() {
	    MockCarta izquierda = nuevaCarta(5, 1, "Izquierda");
	    MockCarta derecha = nuevaCarta(5, 1, "Derecha");
	    tablero.placeCard(1, 1, izquierda);
	    tablero.placeCard(1, 2, derecha);

	    tablero.efectuarTurno();

	    assertEquals(1, izquierda.getVecesEndTurn());
	    assertEquals(1, derecha.getVecesEndTurn());
	}

	/* endTurn después de TODO el daño, para que sea igual para los dos jugadores */
	@Test
	void testEndTurnSeLlamaCuandoTodoElDañoDelTurnoYaSeHaAplicado() {
	    MockCarta izquierda = nuevaCarta(5, 1, "Izquierda");
	    MockCarta derecha = nuevaCarta(5, 1, "Derecha");
	    tablero.placeCard(1, 1, izquierda);
	    tablero.placeCard(1, 2, derecha);
	    izquierda.agregarObjetivo(tablero.getSlot(1, 2));
	    derecha.agregarObjetivo(tablero.getSlot(1, 1));

	    tablero.efectuarTurno();

	    assertEquals(1, izquierda.getDañosRecibidosCuandoEndTurn());
	    assertEquals(1, derecha.getDañosRecibidosCuandoEndTurn());
	}
	
	/* ----------------------------- Balance ----------------------------- */

	@Test
	void testElBalanceEmpiezaEnCero() {
	    assertEquals(0, tablero.getBalance());
	}

	@Test
	void testDañoDirectoDelJugador2RestaAlBalance() {
	    atacarEspacioVacio(1, 2, 3);

	    tablero.efectuarTurno();

	    assertEquals(-3, tablero.getBalance());
	}

	@Test
	void testNoHayDañoDirectoSiElObjetivoEstaOcupado() {
	    MockCarta atacante = nuevaCarta(5, 3, "Atacante");
	    MockCarta defensor = nuevaCarta(5, 1, "Defensor");
	    tablero.placeCard(1, 1, atacante);
	    tablero.placeCard(1, 2, defensor);
	    atacante.agregarObjetivo(tablero.getSlot(1, 2));

	    tablero.efectuarTurno();

	    assertEquals(0, tablero.getBalance());
	}

	@Test
	void testElDañoDirectoDeLosDosJugadoresSeCompensa() {
	    atacarEspacioVacio(0, 1, 4); // jugador 1: +4
	    atacarEspacioVacio(1, 2, 3); // jugador 2: -3

	    tablero.efectuarTurno();

	    assertEquals(1, tablero.getBalance());
	}

	@Test
	void testElBalanceSeAcumulaEntreTurnos() {
	    atacarEspacioVacio(1, 1, 2);

	    tablero.efectuarTurno();
	    tablero.efectuarTurno();

	    assertEquals(4, tablero.getBalance());
	}

	/* ----------------------- Final de partida ----------------------- */

	@Test
	void testEfectuarTurnoDevuelveCeroSiNadieHaGanado() {
	    assertEquals(0, tablero.efectuarTurno()); // tablero vacío
	}

	@ParameterizedTest
	@CsvSource({ "5, 0", "6, 1", "7, 1" })
	void testElJugador1GanaAlLlegarASeisDeBalance(int daño, int esperado) {
	    atacarEspacioVacio(1, 1, daño);

	    assertEquals(esperado, tablero.efectuarTurno());
	}

	@ParameterizedTest
	@CsvSource({ "5, 0", "6, -1", "7, -1" })
	void testElJugador2GanaAlLlegarAMenosSeisDeBalance(int daño, int esperado) {
	    atacarEspacioVacio(1, 2, daño);

	    assertEquals(esperado, tablero.efectuarTurno());
	}

	@Test
	void testElGanadorSeDecidePorElBalanceAcumulado() {
	    atacarEspacioVacio(1, 1, 3);

	    assertEquals(0, tablero.efectuarTurno()); // balance 3
	    assertEquals(1, tablero.efectuarTurno()); // balance 6
	}

	@Test
	void testGanaElBalanceNetoNoElDañoDeUnSoloJugador() {
	    atacarEspacioVacio(0, 1, 8); // jugador 1: +8
	    atacarEspacioVacio(1, 2, 5); // jugador 2: -5

	    assertEquals(0, tablero.efectuarTurno()); // neto +3
	    
	    
	}
	@Test
	void testTodasLasCasillasEmpiezanVacias() {
		for (int fila = 0; fila < Tablero.ROWS; fila++)
			for (int col = 0; col < Tablero.COLS; col++)
				assertTrue(tablero.getSlot(fila, col).isEmpty());
	}

	@Test
	void testCadaCasillaConoceSuPropiaPosicion() {
		for (int fila = 0; fila < Tablero.ROWS; fila++)
			for (int col = 0; col < Tablero.COLS; col++) {
				assertEquals(fila, tablero.getSlot(fila, col).getRow());
				assertEquals(col, tablero.getSlot(fila, col).getCol());
			}
	}

	// Fronteras: las cuatro esquinas son posiciones válidas
	@ParameterizedTest
	@CsvSource({ "0,0", "0,3", "3,0", "3,3" })
	void testPlaceCardEnLasEsquinasColocaLaCarta(int fila, int col) {
		MockCarta carta = nuevaCarta(5, 1, "Esquina");

		tablero.placeCard(fila, col, carta);

		assertSame(carta, tablero.getSlot(fila, col).getCard());
	}

	// Fronteras: -1 y 4 en cada eje
	@ParameterizedTest
	@CsvSource({ "-1,0", "4,0", "0,-1", "0,4" })
	void testGetSlotFueraDelTableroLanzaExcepcion(int fila, int col) {
		assertThrows(ArrayIndexOutOfBoundsException.class, () -> tablero.getSlot(fila, col));
	}

	@ParameterizedTest
	@CsvSource({ "-1,0", "4,0", "0,-1", "0,4" })
	void testPlaceCardFueraDelTableroLanzaExcepcion(int fila, int col) {
		MockCarta carta = nuevaCarta(5, 1, "Fuera");

		assertThrows(ArrayIndexOutOfBoundsException.class, () -> tablero.placeCard(fila, col, carta));
	}

	@Test
	void testPlaceCardSoloOcupaLaCasillaIndicada() {
		tablero.placeCard(1, 2, nuevaCarta(5, 1, "Unica"));

		int ocupadas = 0;
		for (int fila = 0; fila < Tablero.ROWS; fila++)
			for (int col = 0; col < Tablero.COLS; col++)
				if (!tablero.getSlot(fila, col).isEmpty())
					ocupadas++;
		assertEquals(1, ocupadas);
	}

	// Tablero no valida si la casilla está ocupada (eso lo comprueba Jugador): sustituye la carta
	@Test
	void testPlaceCardSobreCasillaOcupadaSustituyeLaCarta() {
		MockCarta primera = nuevaCarta(5, 1, "Primera");
		MockCarta segunda = nuevaCarta(5, 1, "Segunda");
		tablero.placeCard(0, 0, primera);

		tablero.placeCard(0, 0, segunda);

		assertSame(segunda, tablero.getSlot(0, 0).getCard());
	}
}