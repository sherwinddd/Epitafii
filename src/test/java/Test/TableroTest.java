package Test;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import codi.Tablero;

class TableroTest {

	private Tablero tablero;

	@BeforeEach
	void setUp() {
		tablero = new Tablero();
	}

	/* ---------------------------- Helpers ---------------------------- */

	/** Carta mock amb la vida i el dany indicats. Per defecte no ataca a ningú. */
	private MockCarta nuevaCarta(int vida, int daño, String nombre) {
		return new MockCarta(vida, daño, 1, nombre);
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

		assertEquals(1, tablero.getBalance());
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
}x