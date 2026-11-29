package Test;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import codi.Carta;
import codi.Jugador;
import codi.Mazo;
import codi.Sacrificio;
import codi.Tablero;

class JugadorTest {

	private Tablero tablero;
	private Jugador j1;
	private Jugador j2;

	/**
	 * j1 y j2 tienen la mano inicial ya repartida:
	 * 3 normales (coste 1, 2 y 3) + 1 sacrificio, y 4 sacrificios más en el mazo.
	 * Ninguno ha robado todavía en este turno.
	 */
	@BeforeEach
	void setUp() {
		tablero = new Tablero();
		j1 = crearJugadorConManoRepartida(Jugador.JUGADOR_1);
		j2 = crearJugadorConManoRepartida(Jugador.JUGADOR_2);
	}

	/* ---------------------------- Helpers ---------------------------- */

	/** Lista de n cartas normales de coste 1. */
	private List<Carta> crearNormales(int n) {
		List<Carta> cartas = new ArrayList<>();
		for (int i = 0; i < n; i++)
			cartas.add(new MockCarta(2, 1, 1, "Normal" + i));
		return cartas;
	}

	/** Jugador con un mazo de 'normales' cartas normales y 'sacrificios' sacrificios, sin repartir. */
	private Jugador crearJugador(int id, int normales, int sacrificios) {
		return new Jugador(id, new MockMazo(crearNormales(normales), sacrificios));
	}

	/** Mano inicial determinista: el mazo solo tiene 3 normales, así que la mano las contiene todas. */
	private Jugador crearJugadorConManoRepartida(int id) {
		List<Carta> normales = List.of(
				new MockCarta(2, 1, 1, "Barata"),
				new MockCarta(2, 1, 2, "Media"),
				new MockCarta(2, 1, 3, "Cara"));
		Jugador j = new Jugador(id, new MockMazo(normales, 5));
		j.repartirManoInicial();
		return j;
	}

	/** Carta de la mano con el coste indicado (coste 0 = un sacrificio). */
	private Carta cartaConCoste(Jugador j, int coste) {
		return j.getMano().stream()
				.filter(c -> c.getCost() == coste)
				.findFirst()
				.orElseThrow();
	}

	private Carta sacrificioDe(Jugador j) {
		return j.getMano().stream()
				.filter(c -> c instanceof Sacrificio)
				.findFirst()
				.orElseThrow();
	}

	/** Roba un sacrificio para cumplir la regla "robar antes de actuar". */
	private void robarParaPoderActuar(Jugador j) {
		j.robarSacrificio();
	}

	/**
	 * Da 'cantidad' de energía (máx. 4) colocando cartas ficticias en la columna
	 * inicial del jugador y sacrificándolas. Requiere que el jugador ya haya robado.
	 */
	private void ganarEnergia(Jugador j, int cantidad) {
		int col = j.getColumnaInicial();
		for (int fila = 0; fila < cantidad; fila++) {
			tablero.placeCard(fila, col, new MockCarta(1, 0, 0, "Victima"));
			j.sacrificarDelTablero(fila, col, tablero);
		}
	}

	private int contarCartasEnTablero() {
		int total = 0;
		for (int f = 0; f < Tablero.ROWS; f++)
			for (int c = 0; c < Tablero.COLS; c++)
				if (!tablero.getSlot(f, c).isEmpty())
					total++;
		return total;
	}

	/* -------------------- Constructor y estado inicial -------------------- */

	@Test
	void testConstructorInicializaEstadoInicial() {
		MockMazo mazo = new MockMazo(crearNormales(3), 5);
		Jugador j = new Jugador(Jugador.JUGADOR_1, mazo);

		assertEquals(Jugador.JUGADOR_1, j.getId());
		assertSame(mazo, j.getMazo());
		assertEquals(0, j.getEnergy());
		assertTrue(j.getMano().isEmpty());
		assertFalse(j.haRobadoEsteTurno());
	}

	@Test
	void testConstructorAceptaJugador2() {
		Jugador j = crearJugador(Jugador.JUGADOR_2, 3, 5);

		assertEquals(Jugador.JUGADOR_2, j.getId());
	}

	@ParameterizedTest
	@ValueSource(ints = { 0, 2, -2, 100, Integer.MAX_VALUE, Integer.MIN_VALUE })
	void testConstructorLanzaExcepcionConIdInvalido(int idInvalido) {
		MockMazo mazo = new MockMazo(crearNormales(3), 5);

		assertThrows(IllegalArgumentException.class, () -> new Jugador(idInvalido, mazo));
	}

	@Test
	void testConstructorLanzaExcepcionConMazoNull() {
		assertThrows(IllegalArgumentException.class, () -> new Jugador(Jugador.JUGADOR_1, null));
	}

	/* ------------------------- getColumnaInicial ------------------------- */

	@Test
	void testColumnaInicialDelJugador1EsLaCero() {
		assertEquals(0, j1.getColumnaInicial());
	}

	@Test
	void testColumnaInicialDelJugador2EsLaUltima() {
		assertEquals(Tablero.COLS - 1, j2.getColumnaInicial());
	}

	/* ------------------------------ getMano ------------------------------ */

	@Test
	void testGetManoDevuelveUnaVistaDeSoloLectura() {
		assertThrows(UnsupportedOperationException.class,
				() -> j1.getMano().add(new MockCarta(1, 1, 1, "Intrusa")));
		assertThrows(UnsupportedOperationException.class, () -> j1.getMano().clear());
		assertEquals(4, j1.getMano().size());
	}

	/* ------------------------- repartirManoInicial ------------------------- */

	@Test
	void testRepartirManoInicialDa3NormalesY1Sacrificio() {
		assertEquals(4, j1.getMano().size());

		long sacrificios = j1.getMano().stream().filter(c -> c instanceof Sacrificio).count();
		long normales = j1.getMano().stream().filter(c -> !(c instanceof Sacrificio)).count();
		assertEquals(1, sacrificios);
		assertEquals(3, normales);
	}

	@Test
	void testRepartirManoInicialContieneLasCartasDelMazo() {
		assertNotNull(cartaConCoste(j1, 1));
		assertNotNull(cartaConCoste(j1, 2));
		assertNotNull(cartaConCoste(j1, 3));
		assertNotNull(cartaConCoste(j1, 0));
	}

	@Test
	void testRepartirManoInicialNoCuentaComoRoboNiDaEnergia() {
		assertFalse(j1.haRobadoEsteTurno());
		assertEquals(0, j1.getEnergy());
	}

	@Test
	void testRepartirManoInicialRetiraLasCartasDelMazo() {
		MockMazo mazo = (MockMazo) j1.getMazo();
		assertEquals(1, mazo.barajados);
		assertEquals(3, mazo.robosNormales);
		assertEquals(1, mazo.robosSacrificios);
		assertEquals(0, mazo.getCardDeck().size());
		assertEquals(4, mazo.getSacrificeCards().size());
	}

	@Test
	void testRepartirManoInicialDosVecesLanzaExcepcionYNoCambiaLaMano() {
		MockMazo mazo = (MockMazo) j1.getMazo();
		assertThrows(IllegalStateException.class, () -> j1.repartirManoInicial());

		assertEquals(1, mazo.barajados);
		assertEquals(3, mazo.robosNormales);
		assertEquals(1, mazo.robosSacrificios);
		assertEquals(4, j1.getMano().size());
		assertEquals(4, mazo.getSacrificeCards().size());
	}

	// Fronteras: 3 normales y 1 sacrificio es el mínimo exacto
	@ParameterizedTest
	@CsvSource({ "3,1", "4,1", "3,2", "10,24" })
	void testRepartirManoInicialFuncionaConMazoSuficiente(int normales, int sacrificios) {
		Jugador j = crearJugador(Jugador.JUGADOR_1, normales, sacrificios);
		MockMazo mazo = (MockMazo) j.getMazo();

		j.repartirManoInicial();

		assertEquals(1, mazo.barajados);
		assertEquals(3, mazo.robosNormales);
		assertEquals(1, mazo.robosSacrificios);
		assertEquals(4, j.getMano().size());
		assertEquals(normales - 3, mazo.getCardDeck().size());
		assertEquals(sacrificios - 1, mazo.getSacrificeCards().size());
	}

	@ParameterizedTest
	@CsvSource({ "2,1", "1,5", "0,5", "3,0", "0,0", "2,0" })
	void testRepartirManoInicialLanzaExcepcionConMazoInsuficiente(int normales, int sacrificios) {
		Jugador j = crearJugador(Jugador.JUGADOR_1, normales, sacrificios);
		MockMazo mazo = (MockMazo) j.getMazo();

		assertThrows(IllegalStateException.class, () -> j.repartirManoInicial());

		// un reparto fallido no debe dejar nada a medias ni llamar al mazo
		assertEquals(0, mazo.barajados);
		assertEquals(0, mazo.robosNormales);
		assertEquals(0, mazo.robosSacrificios);
		assertTrue(j.getMano().isEmpty());
		assertEquals(normales, mazo.getCardDeck().size());
		assertEquals(sacrificios, mazo.getSacrificeCards().size());
	}

	/* ------------------------------ robarCarta ------------------------------ */

	@Test
	void testRobarCartaAnadeLaPrimeraCartaDelMazoALaMano() {
		Carta primera = new MockCarta(2, 1, 1, "Primera");
		Carta segunda = new MockCarta(2, 1, 1, "Segunda");
		MockMazo mazo = new MockMazo(List.of(primera, segunda), 1);
		Jugador j = new Jugador(Jugador.JUGADOR_1, mazo);

		Carta robada = j.robarCarta();

		assertSame(primera, robada);
		assertEquals(1, mazo.robosNormales);
		assertEquals(1, j.getMano().size());
		assertSame(primera, j.getMano().get(0));
		assertEquals(1, mazo.getCardDeck().size());
		assertEquals(1, mazo.getSacrificeCards().size());
		assertTrue(j.haRobadoEsteTurno());
	}
	@Test
	void testRobarCartaDosVecesEnElMismoTurnoLanzaExcepcion() {
		Jugador j = crearJugador(Jugador.JUGADOR_1, 3, 3);
		MockMazo mazo = (MockMazo) j.getMazo();
		j.robarCarta();

		assertThrows(IllegalStateException.class, () -> j.robarCarta());

		assertEquals(1, mazo.robosNormales);
		assertEquals(1, j.getMano().size());
		assertEquals(2, mazo.getCardDeck().size());
	}

	@Test
	void testRobarCartaConMazoDeNormalesVacioLanzaExcepcionYNoCuentaComoRobo() {
		Jugador j = crearJugador(Jugador.JUGADOR_1, 0, 3);
		MockMazo mazo = (MockMazo) j.getMazo();

		assertThrows(IllegalStateException.class, () -> j.robarCarta());

		assertEquals(0, mazo.robosNormales);
		assertFalse(j.haRobadoEsteTurno());
		assertTrue(j.getMano().isEmpty());
		assertDoesNotThrow(() -> j.robarSacrificio()); // aún puede robar un sacrificio
	}

	@Test
	void testRobarCartaConExactamenteUnaCartaVaciaElMazo() {
		Jugador j = crearJugador(Jugador.JUGADOR_1, 1, 3);

		assertDoesNotThrow(() -> j.robarCarta());

		assertTrue(j.getMazo().getCardDeck().isEmpty());
		j.terminarTurno();
		assertFalse(j.puedeRobarCarta());
	}

	@Test
	void testRobarCartaDespuesDeTerminarTurnoEsPosible() {
		Jugador j = crearJugador(Jugador.JUGADOR_1, 3, 3);
		j.robarCarta();
		j.terminarTurno();

		assertDoesNotThrow(() -> j.robarCarta());

		assertEquals(2, ((MockMazo) j.getMazo()).robosNormales);
		assertEquals(2, j.getMano().size());
	}

	/* ---------------------------- robarSacrificio ---------------------------- */

	@Test
	void testRobarSacrificioAnadeUnSacrificioALaMano() {
		Jugador j = crearJugador(Jugador.JUGADOR_1, 3, 3);
		MockMazo mazo = (MockMazo) j.getMazo();

		Carta robada = j.robarSacrificio();

		assertInstanceOf(Sacrificio.class, robada);
		assertEquals(1, mazo.robosSacrificios);
		assertEquals(1, j.getMano().size());
		assertSame(robada, j.getMano().get(0));
		assertEquals(2, mazo.getSacrificeCards().size());
		assertEquals(3, mazo.getCardDeck().size());
		assertTrue(j.haRobadoEsteTurno());
	}

	@Test
	void testRobarSacrificioDosVecesEnElMismoTurnoLanzaExcepcion() {
		Jugador j = crearJugador(Jugador.JUGADOR_1, 3, 3);
		MockMazo mazo = (MockMazo) j.getMazo();
		j.robarSacrificio();

		assertThrows(IllegalStateException.class, () -> j.robarSacrificio());

		assertEquals(1, mazo.robosSacrificios);
		assertEquals(1, j.getMano().size());
		assertEquals(2, mazo.getSacrificeCards().size());
	}
	@Test
	void testRobarSacrificioSinSacrificiosEnElMazoLanzaExcepcion() {
		Jugador j = crearJugador(Jugador.JUGADOR_1, 3, 0);
		MockMazo mazo = (MockMazo) j.getMazo();

		assertThrows(IllegalStateException.class, () -> j.robarSacrificio());

		assertEquals(0, mazo.robosSacrificios);
		assertFalse(j.haRobadoEsteTurno());
		assertDoesNotThrow(() -> j.robarCarta()); // aún puede robar una normal
	}

	@Test
	void testRobarSacrificioConExactamenteUnoVaciaLaPila() {
		Jugador j = crearJugador(Jugador.JUGADOR_1, 3, 1);

		assertDoesNotThrow(() -> j.robarSacrificio());

		assertTrue(j.getMazo().getSacrificeCards().isEmpty());
		j.terminarTurno();
		assertFalse(j.puedeRobarSacrificio());
	}

	// Solo se roba UNA carta por turno, sea del tipo que sea
	@Test
	void testRobarNormalYLuegoSacrificioEnElMismoTurnoLanzaExcepcion() {
		Jugador j = crearJugador(Jugador.JUGADOR_1, 3, 3);
		MockMazo mazo = (MockMazo) j.getMazo();
		j.robarCarta();

		assertThrows(IllegalStateException.class, () -> j.robarSacrificio());
		assertEquals(0, mazo.robosSacrificios);
		assertEquals(1, j.getMano().size());
	}

	@Test
	void testRobarSacrificioYLuegoNormalEnElMismoTurnoLanzaExcepcion() {
		Jugador j = crearJugador(Jugador.JUGADOR_1, 3, 3);
		MockMazo mazo = (MockMazo) j.getMazo();
		j.robarSacrificio();

		assertThrows(IllegalStateException.class, () -> j.robarCarta());
		assertEquals(0, mazo.robosNormales);
		assertEquals(1, j.getMano().size());
	}

	/* ------------------------ puedeRobarCarta / Sacrificio ------------------------ */

	@Test
	void testPuedeRobarAlPrincipioDelTurnoConAmbasPilasConCartas() {
		assertTrue(j1.puedeRobarSacrificio());
		Jugador j = crearJugador(Jugador.JUGADOR_1, 3, 3);
		assertTrue(j.puedeRobarCarta());
		assertTrue(j.puedeRobarSacrificio());
	}

	@Test
	void testPuedeRobarEsFalsoTrasHaberRobado() {
		Jugador j = crearJugador(Jugador.JUGADOR_1, 3, 3);
		j.robarCarta();

		assertFalse(j.puedeRobarCarta());
		assertFalse(j.puedeRobarSacrificio());
	}

	@Test
	void testPuedeRobarEsFalsoSiLaPilaCorrespondienteEstaVacia() {
		Jugador sinNormales = crearJugador(Jugador.JUGADOR_1, 0, 3);
		Jugador sinSacrificios = crearJugador(Jugador.JUGADOR_1, 3, 0);

		assertFalse(sinNormales.puedeRobarCarta());
		assertTrue(sinNormales.puedeRobarSacrificio());
		assertTrue(sinSacrificios.puedeRobarCarta());
		assertFalse(sinSacrificios.puedeRobarSacrificio());
	}

	@Test
	void testPuedeRobarVuelveASerVerdaderoTrasTerminarTurno() {
		Jugador j = crearJugador(Jugador.JUGADOR_1, 3, 3);
		j.robarCarta();
		j.terminarTurno();

		assertTrue(j.puedeRobarCarta());
		assertTrue(j.puedeRobarSacrificio());
	}

	/* ---------------------------- sinCartasQueRobar ---------------------------- */

	@ParameterizedTest
	@CsvSource({ "0,0,true", "1,0,false", "0,1,false", "1,1,false", "5,5,false" })
	void testSinCartasQueRobarSoloSiAmbasPilasEstanVacias(int normales, int sacrificios, boolean esperado) {
		Jugador j = crearJugador(Jugador.JUGADOR_1, normales, sacrificios);

		assertEquals(esperado, j.sinCartasQueRobar());
	}

	/* -------------------------- sacrificarDelTablero -------------------------- */

	@Test
	void testSacrificarDelTableroRetiraLaCartaYDaEnergia() {
		robarParaPoderActuar(j1);
		tablero.placeCard(0, 0, new MockCarta(1, 0, 0, "Victima"));

		j1.sacrificarDelTablero(0, 0, tablero);

		assertTrue(tablero.getSlot(0, 0).isEmpty());
		assertEquals(Jugador.ENERGIA_POR_SACRIFICIO, j1.getEnergy());
	}

	@Test
	void testSacrificarVariasCartasAcumulaEnergia() {
		robarParaPoderActuar(j1);

		ganarEnergia(j1, 3);

		assertEquals(3 * Jugador.ENERGIA_POR_SACRIFICIO, j1.getEnergy());
	}

	// Frontera de pertenencia de columnas: J1 = {0,1}, J2 = {2,3}
	@ParameterizedTest
	@CsvSource({
		"1,0,true", "1,1,true", "1,2,false", "1,3,false",
		"-1,3,true", "-1,2,true", "-1,1,false", "-1,0,false" })
	void testSacrificarSoloPermiteCartasDeColumnasPropias(int id, int col, boolean valida) {
		Jugador j = (id == Jugador.JUGADOR_1) ? j1 : j2;
		robarParaPoderActuar(j);
		Carta victima = new MockCarta(1, 0, 0, "Victima");
		tablero.placeCard(0, col, victima);

		if (valida) {
			j.sacrificarDelTablero(0, col, tablero);
			assertTrue(tablero.getSlot(0, col).isEmpty());
			assertEquals(Jugador.ENERGIA_POR_SACRIFICIO, j.getEnergy());
		} else {
			assertThrows(IllegalArgumentException.class, () -> j.sacrificarDelTablero(0, col, tablero));
			assertSame(victima, tablero.getSlot(0, col).getCard());
			assertEquals(0, j.getEnergy());
		}
	}

	// Fronteras de fila: 0 y 3 son válidas
	@ParameterizedTest
	@ValueSource(ints = { 0, 3 })
	void testSacrificarFuncionaEnLasFilasLimiteDelTablero(int fila) {
		robarParaPoderActuar(j1);
		tablero.placeCard(fila, 0, new MockCarta(1, 0, 0, "Victima"));

		assertDoesNotThrow(() -> j1.sacrificarDelTablero(fila, 0, tablero));

		assertEquals(Jugador.ENERGIA_POR_SACRIFICIO, j1.getEnergy());
	}

	// Fuera del tablero: justo por debajo (-1) y justo por encima (4) de cada eje
	@ParameterizedTest
	@CsvSource({ "-1,0", "4,0", "0,-1", "0,4", "-1,-1", "4,4" })
	void testSacrificarLanzaExcepcionSiLaCasillaEstaFueraDelTablero(int fila, int col) {
		robarParaPoderActuar(j1);

		assertThrows(IllegalArgumentException.class, () -> j1.sacrificarDelTablero(fila, col, tablero));

		assertEquals(0, j1.getEnergy());
	}

	@Test
	void testSacrificarCasillaVaciaLanzaExcepcionYNoDaEnergia() {
		robarParaPoderActuar(j1);

		assertThrows(IllegalStateException.class, () -> j1.sacrificarDelTablero(0, 0, tablero));

		assertEquals(0, j1.getEnergy());
	}

	@Test
	void testSacrificarSinHaberRobadoLanzaExcepcion() {
		Carta victima = new MockCarta(1, 0, 0, "Victima");
		tablero.placeCard(0, 0, victima);

		assertThrows(IllegalStateException.class, () -> j1.sacrificarDelTablero(0, 0, tablero));

		assertSame(victima, tablero.getSlot(0, 0).getCard());
		assertEquals(0, j1.getEnergy());
	}

	@Test
	void testSacrificarSinHaberRobadoEsPosibleSiYaNoQuedanCartasQueRobar() {
		Jugador j = crearJugador(Jugador.JUGADOR_1, 0, 0);
		tablero.placeCard(0, 0, new MockCarta(1, 0, 0, "Victima"));

		assertDoesNotThrow(() -> j.sacrificarDelTablero(0, 0, tablero));

		assertEquals(Jugador.ENERGIA_POR_SACRIFICIO, j.getEnergy());
	}

	/* ------------------------------- puedeJugar ------------------------------- */

	// (coste, energía, resultado). Frontera: coste == energía es válido, coste == energía + 1 no.
	@ParameterizedTest
	@CsvSource({
		"0,0,true", "1,0,false", "1,1,true", "1,2,true",
		"2,1,false", "2,2,true", "2,3,true", "3,2,false", "3,3,true" })
	void testPuedeJugarSegunCosteYEnergia(int coste, int energia, boolean esperado) {
		robarParaPoderActuar(j1);
		ganarEnergia(j1, energia);

		assertEquals(esperado, j1.puedeJugar(cartaConCoste(j1, coste)));
	}

	@Test
	void testPuedeJugarEsFalsoConCartaNull() {
		robarParaPoderActuar(j1);

		assertFalse(j1.puedeJugar(null));
	}

	@Test
	void testPuedeJugarEsFalsoConCartaQueNoEstaEnLaMano() {
		robarParaPoderActuar(j1);

		assertFalse(j1.puedeJugar(new MockCarta(1, 1, 0, "Ajena")));
	}

	@Test
	void testPuedeJugarEsFalsoSiNoSeHaRobado() {
		assertFalse(j1.puedeJugar(sacrificioDe(j1)));
	}

	@Test
	void testPuedeJugarSinHaberRobadoEsVerdaderoSiNoQuedanCartasQueRobar() {
		Jugador j = crearJugador(Jugador.JUGADOR_1, 3, 1);
		j.repartirManoInicial(); // vacía ambas pilas
		assertTrue(j.sinCartasQueRobar());

		assertTrue(j.puedeJugar(sacrificioDe(j)));
	}

	/* ------------------------------- jugarCarta ------------------------------- */

	@Test
	void testJugarSacrificioGratisLoColocaEnLaColumnaInicialDelJugador1() {
		robarParaPoderActuar(j1);
		Carta sacrificio = sacrificioDe(j1);
		int manoAntes = j1.getMano().size();

		j1.jugarCarta(sacrificio, 2, tablero);

		assertSame(sacrificio, tablero.getSlot(2, 0).getCard());
		assertEquals(manoAntes - 1, j1.getMano().size());
		assertFalse(j1.getMano().contains(sacrificio));
		assertEquals(0, j1.getEnergy());
	}

	@Test
	void testJugarCartaDelJugador2LaColocaEnLaUltimaColumna() {
		robarParaPoderActuar(j2);
		Carta sacrificio = sacrificioDe(j2);

		j2.jugarCarta(sacrificio, 1, tablero);

		assertSame(sacrificio, tablero.getSlot(1, 3).getCard());
		assertTrue(tablero.getSlot(1, 0).isEmpty());
	}

	@Test
	void testJugarCartaSoloOcupaUnaCasilla() {
		robarParaPoderActuar(j1);

		j1.jugarCarta(sacrificioDe(j1), 1, tablero);

		assertEquals(1, contarCartasEnTablero());
	}

	// Misma tabla de frontera que puedeJugar: coste == energía deja la energía a 0
	@ParameterizedTest
	@CsvSource({
		"0,0,true", "1,0,false", "1,1,true", "1,3,true",
		"2,1,false", "2,2,true", "3,2,false", "3,3,true" })
	void testJugarCartaSegunCosteYEnergia(int coste, int energia, boolean posible) {
		robarParaPoderActuar(j1);
		ganarEnergia(j1, energia);
		Carta carta = cartaConCoste(j1, coste);

		if (posible) {
			j1.jugarCarta(carta, 0, tablero);
			assertEquals(energia - coste, j1.getEnergy());
			assertSame(carta, tablero.getSlot(0, 0).getCard());
			assertFalse(j1.getMano().contains(carta));
		} else {
			assertThrows(IllegalStateException.class, () -> j1.jugarCarta(carta, 0, tablero));
			// un intento fallido no cambia nada
			assertEquals(energia, j1.getEnergy());
			assertTrue(tablero.getSlot(0, 0).isEmpty());
			assertTrue(j1.getMano().contains(carta));
		}
	}

	@ParameterizedTest
	@ValueSource(ints = { 0, 1, 2, 3 })
	void testJugarCartaFuncionaEnTodasLasFilasValidas(int fila) {
		robarParaPoderActuar(j1);
		Carta sacrificio = sacrificioDe(j1);

		j1.jugarCarta(sacrificio, fila, tablero);

		assertSame(sacrificio, tablero.getSlot(fila, 0).getCard());
	}

	@ParameterizedTest
	@ValueSource(ints = { -1, 4, Integer.MIN_VALUE, Integer.MAX_VALUE })
	void testJugarCartaLanzaExcepcionSiLaFilaEstaFueraDelTablero(int fila) {
		robarParaPoderActuar(j1);
		Carta sacrificio = sacrificioDe(j1);

		assertThrows(IllegalArgumentException.class, () -> j1.jugarCarta(sacrificio, fila, tablero));

		assertTrue(j1.getMano().contains(sacrificio));
		assertEquals(0, contarCartasEnTablero());
	}

	@Test
	void testJugarCartaEnCasillaOcupadaLanzaExcepcionYNoCobraEnergia() {
		robarParaPoderActuar(j1);
		ganarEnergia(j1, 2);
		Carta ocupante = new MockCarta(1, 1, 0, "Ocupante");
		tablero.placeCard(2, 0, ocupante);
		Carta media = cartaConCoste(j1, 2);

		assertThrows(IllegalStateException.class, () -> j1.jugarCarta(media, 2, tablero));

		assertSame(ocupante, tablero.getSlot(2, 0).getCard());
		assertEquals(2, j1.getEnergy());
		assertTrue(j1.getMano().contains(media));
	}

	@Test
	void testJugarCartaSinHaberRobadoLanzaExcepcion() {
		Carta sacrificio = sacrificioDe(j1);

		assertThrows(IllegalStateException.class, () -> j1.jugarCarta(sacrificio, 0, tablero));

		assertTrue(j1.getMano().contains(sacrificio));
		assertTrue(tablero.getSlot(0, 0).isEmpty());
	}

	@Test
	void testJugarCartaSinHaberRobadoEsPosibleSiYaNoQuedanCartasQueRobar() {
		Jugador j = crearJugador(Jugador.JUGADOR_1, 3, 1);
		j.repartirManoInicial(); // vacía ambas pilas
		Carta sacrificio = sacrificioDe(j);

		assertDoesNotThrow(() -> j.jugarCarta(sacrificio, 0, tablero));

		assertSame(sacrificio, tablero.getSlot(0, 0).getCard());
	}

	@Test
	void testJugarCartaQueNoEstaEnLaManoLanzaExcepcion() {
		robarParaPoderActuar(j1);
		Carta ajena = new MockCarta(1, 1, 0, "Ajena");

		assertThrows(IllegalArgumentException.class, () -> j1.jugarCarta(ajena, 0, tablero));

		assertTrue(tablero.getSlot(0, 0).isEmpty());
	}

	@Test
	void testJugarCartaNullLanzaExcepcion() {
		robarParaPoderActuar(j1);

		assertThrows(IllegalArgumentException.class, () -> j1.jugarCarta(null, 0, tablero));
	}

	@Test
	void testJugarLaMismaCartaDosVecesLanzaExcepcion() {
		robarParaPoderActuar(j1);
		Carta sacrificio = sacrificioDe(j1);
		j1.jugarCarta(sacrificio, 0, tablero);

		assertThrows(IllegalArgumentException.class, () -> j1.jugarCarta(sacrificio, 1, tablero));

		assertEquals(1, contarCartasEnTablero());
	}

	@Test
	void testJugarVariasCartasEnUnTurnoDescuentaLaEnergiaDeCadaUna() {
		robarParaPoderActuar(j1);
		ganarEnergia(j1, 3);

		j1.jugarCarta(cartaConCoste(j1, 1), 0, tablero);
		j1.jugarCarta(cartaConCoste(j1, 2), 1, tablero);

		assertEquals(0, j1.getEnergy());
		assertEquals(2, contarCartasEnTablero());
	}

	/* ------------------------------ terminarTurno ------------------------------ */

	@Test
	void testTerminarTurnoPierdeLaEnergiaSobrante() {
		robarParaPoderActuar(j1);
		ganarEnergia(j1, 2);

		j1.terminarTurno();

		assertEquals(0, j1.getEnergy());
	}

	@Test
	void testTerminarTurnoConEnergiaCeroLaDejaEnCero() {
		j1.terminarTurno();

		assertEquals(0, j1.getEnergy());
	}

	@Test
	void testTerminarTurnoPermiteVolverARobar() {
		robarParaPoderActuar(j1);
		assertTrue(j1.haRobadoEsteTurno());

		j1.terminarTurno();

		assertFalse(j1.haRobadoEsteTurno());
	}

	@Test
	void testTerminarTurnoNoModificaLaMano() {
		robarParaPoderActuar(j1);
		int manoAntes = j1.getMano().size();

		j1.terminarTurno();

		assertEquals(manoAntes, j1.getMano().size());
	}

	@Test
	void testTerminarTurnoDosVecesSeguidasEsIdempotente() {
		robarParaPoderActuar(j1);
		ganarEnergia(j1, 1);

		j1.terminarTurno();
		j1.terminarTurno();

		assertEquals(0, j1.getEnergy());
		assertFalse(j1.haRobadoEsteTurno());
	}

	/* --------------------- Integración: un turno completo --------------------- */

	@Test
	void testTurnoCompletoRobarJugarSacrificioSacrificarYJugarCartaConCoste() {
		j1.robarSacrificio();
		Carta sacrificio = sacrificioDe(j1);

		j1.jugarCarta(sacrificio, 0, tablero);          // gratis
		j1.sacrificarDelTablero(0, 0, tablero);         // +1 de energía, la casilla queda libre
		assertEquals(1, j1.getEnergy());

		Carta barata = cartaConCoste(j1, 1);
		j1.jugarCarta(barata, 0, tablero);              // cuesta 1

		assertEquals(0, j1.getEnergy());
		assertSame(barata, tablero.getSlot(0, 0).getCard());
		assertEquals(3, j1.getMano().size());

		j1.terminarTurno();
		assertFalse(j1.haRobadoEsteTurno());
		assertEquals(0, j1.getEnergy());
	}
}
