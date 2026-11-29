package Test;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import codi.Carta;
import codi.Jugador;
import codi.Mazo;
import codi.Partida;
import codi.Tablero;

class PartidaPasosTest {

	private Tablero tablero;
	private Partida partida;

	@BeforeEach
	void setUp() {
		tablero = new Tablero();
		partida = crearPartida(tablero);
	}

	/* ---------------------------- Helpers ---------------------------- */

	private Jugador crearJugador(int id) {
		List<Carta> normales = new ArrayList<>();
		for (int i = 0; i < 5; i++)
			normales.add(new Carta(2, 1, 1, "Normal" + i));
		return new Jugador(id, new Mazo(1, "Mazo_Test", normales, 24));
	}

	private Partida crearPartida(Tablero t) {
		Partida p = new Partida(crearJugador(Jugador.JUGADOR_1), crearJugador(Jugador.JUGADOR_2), t);
		p.iniciar();
		return p;
	}

	/** Dos cartas del jugador 1 en el centro que suman 6 de balance y le hacen ganar al acabar la ronda. */
	private void prepararVictoriaDelJugador1() {
		tablero.placeCard(0, 1, new Carta(5, 3, 1, "A"));
		tablero.placeCard(1, 1, new Carta(5, 3, 1, "B"));
	}

	private void terminarTurnoDelJugador1PorPasos() {
		partida.robarSacrificio();
		partida.terminarTurnoPorPasos();
	}

	private void terminarTurnoDelJugador2PorPasos() {
		partida.robarSacrificio();
		partida.terminarTurnoPorPasos();
	}

	private void resolverTodo() {
		while (partida.estaResolviendo())
			partida.siguientePaso();
	}

	/* --------------------------- terminarTurnoPorPasos --------------------------- */

	@Test
	void testTerminarTurnoPorPasosDelJugador1PasaAlJugador2SinResolver() {
		terminarTurnoDelJugador1PorPasos();

		assertEquals(Jugador.JUGADOR_2, partida.getJugadorActual().getId());
		assertFalse(partida.estaResolviendo());
	}

	@Test
	void testTerminarTurnoPorPasosDelJugador2EmpiezaLaResolucion() {
		terminarTurnoDelJugador1PorPasos();

		terminarTurnoDelJugador2PorPasos();

		assertTrue(partida.estaResolviendo());
		assertEquals(Jugador.JUGADOR_2, partida.getJugadorActual().getId());
		assertEquals(0, partida.getGanador());
	}

	@Test
	void testTerminarTurnoPorPasosSinRobarLanzaExcepcion() {
		assertThrows(IllegalStateException.class, () -> partida.terminarTurnoPorPasos());

		assertEquals(Jugador.JUGADOR_1, partida.getJugadorActual().getId());
	}

	/* ------------------------------- siguientePaso ------------------------------- */

	@Test
	void testSiguientePasoSinResolucionEnCursoLanzaExcepcion() {
		assertThrows(IllegalStateException.class, () -> partida.siguientePaso());
	}

	@Test
	void testElPrimerPasoDeLaResolucionEsMoverLasCartas() {
		terminarTurnoDelJugador1PorPasos();
		terminarTurnoDelJugador2PorPasos();

		int tipo = partida.siguientePaso();

		assertEquals(Tablero.PASO_MOVER, tipo);
		assertTrue(partida.estaResolviendo());
	}

	@Test
	void testAlTerminarLosPasosSinGanadorVuelveElJugador1() {
		terminarTurnoDelJugador1PorPasos();
		terminarTurnoDelJugador2PorPasos();

		resolverTodo();

		assertFalse(partida.estaResolviendo());
		assertEquals(0, partida.getGanador());
		assertEquals(Jugador.JUGADOR_1, partida.getJugadorActual().getId());
	}

	@Test
	void testAlTerminarLosPasosConGanadorLoRegistraYNoVuelveElJugador1() {
		prepararVictoriaDelJugador1();
		terminarTurnoDelJugador1PorPasos();
		terminarTurnoDelJugador2PorPasos();

		resolverTodo();

		assertFalse(partida.estaResolviendo());
		assertEquals(Jugador.JUGADOR_1, partida.getGanador());
		assertEquals(Jugador.JUGADOR_2, partida.getJugadorActual().getId());
	}

	/* ------------------------- Acciones mientras se resuelve ------------------------- */

	@Test
	void testDuranteLaResolucionNoSePuedeHacerNingunaAccion() {
		terminarTurnoDelJugador1PorPasos();
		terminarTurnoDelJugador2PorPasos();
		Carta cualquiera = partida.getJugadorActual().getMano().get(0);

		assertThrows(IllegalStateException.class, () -> partida.robarCarta());
		assertThrows(IllegalStateException.class, () -> partida.robarSacrificio());
		assertThrows(IllegalStateException.class, () -> partida.jugarCarta(cualquiera, 0));
		assertThrows(IllegalStateException.class, () -> partida.sacrificar(0, 3));
		assertThrows(IllegalStateException.class, () -> partida.terminarTurno());
		assertThrows(IllegalStateException.class, () -> partida.terminarTurnoPorPasos());
	}

	@Test
	void testTrasLaResolucionYaSePuedeActuarDeNuevo() {
		terminarTurnoDelJugador1PorPasos();
		terminarTurnoDelJugador2PorPasos();
		resolverTodo();

		assertDoesNotThrow(() -> partida.robarSacrificio());
	}

	@Test
	void testTerminarTurnoPorPasosConLaPartidaAcabadaLanzaExcepcion() {
		prepararVictoriaDelJugador1();
		terminarTurnoDelJugador1PorPasos();
		terminarTurnoDelJugador2PorPasos();
		resolverTodo();

		assertThrows(IllegalStateException.class, () -> partida.terminarTurnoPorPasos());
	}

	/* ------------------- Equivalencia con terminarTurno (de golpe) ------------------- */

	@Test
	void testTerminarTurnoDeGolpeSigueResolviendoLaRondaEntera() {
		prepararVictoriaDelJugador1();
		partida.robarSacrificio();
		partida.terminarTurno();
		partida.robarSacrificio();

		partida.terminarTurno();

		assertFalse(partida.estaResolviendo());
		assertEquals(Jugador.JUGADOR_1, partida.getGanador());
	}

	@Test
	void testPorPasosYDeGolpeTerminanConElMismoGanadorYBalance() {
		Tablero otroTablero = new Tablero();
		Partida deGolpe = crearPartida(otroTablero);
		prepararVictoriaDelJugador1();
		otroTablero.placeCard(0, 1, new Carta(5, 3, 1, "A"));
		otroTablero.placeCard(1, 1, new Carta(5, 3, 1, "B"));

		deGolpe.robarSacrificio();
		deGolpe.terminarTurno();
		deGolpe.robarSacrificio();
		deGolpe.terminarTurno();
		terminarTurnoDelJugador1PorPasos();
		terminarTurnoDelJugador2PorPasos();
		resolverTodo();

		assertEquals(deGolpe.getGanador(), partida.getGanador());
		assertEquals(otroTablero.getBalance(), tablero.getBalance());
	}
}