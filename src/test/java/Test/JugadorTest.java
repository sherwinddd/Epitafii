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

	private Jugador j1;
	private Jugador j2;

	/**
	 * j1 y j2 tienen la mano inicial ya repartida:
	 * 3 normales (coste 1, 2 y 3) + 1 sacrificio, y 4 sacrificios más en el mazo.
	 * Ninguno ha robado todavía en este turno.
	 */
	@BeforeEach
	void setUp() {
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
		return new Jugador(id, new Mazo(1, "Mazo_Test", crearNormales(normales), sacrificios));
	}

	/** Mano inicial determinista: el mazo solo tiene 3 normales, así que la mano las contiene todas. */
	private Jugador crearJugadorConManoRepartida(int id) {
		List<Carta> normales = List.of(
				new MockCarta(2, 1, 1, "Barata"),
				new MockCarta(2, 1, 2, "Media"),
				new MockCarta(2, 1, 3, "Cara"));
		Jugador j = new Jugador(id, new Mazo(1, "Mazo_Mano", normales, 5));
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

	/* -------------------- Constructor y estado inicial -------------------- */

	@Test
	void testConstructorInicializaEstadoInicial() {
		Mazo mazo = new Mazo(1, "M", crearNormales(3), 5);
		Jugador j = new Jugador(Jugador.JUGADOR_1, mazo);

		assertEquals(Jugador.JUGADOR_1, j.getId());
		assertSame(mazo, j.getMazo());
		assertEquals(0, j.getEnergy());
		assertTrue(j.getMano().isEmpty());
	}

	@Test
	void testConstructorAceptaJugador2() {
		Jugador j = crearJugador(Jugador.JUGADOR_2, 3, 5);

		assertEquals(Jugador.JUGADOR_2, j.getId());
	}

	@ParameterizedTest
	@ValueSource(ints = { 0, 2, -2, 100, Integer.MAX_VALUE, Integer.MIN_VALUE })
	void testConstructorLanzaExcepcionConIdInvalido(int idInvalido) {
		Mazo mazo = new Mazo(1, "M", crearNormales(3), 5);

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
	void testRepartirManoInicialRetiraLasCartasDelMazo() {
		assertEquals(0, j1.getMazo().getCardDeck().size());
		assertEquals(4, j1.getMazo().getSacrificeCards().size());
	}

	@Test
	void testRepartirManoInicialDosVecesLanzaExcepcionYNoCambiaLaMano() {
		assertThrows(IllegalStateException.class, () -> j1.repartirManoInicial());

		assertEquals(4, j1.getMano().size());
		assertEquals(4, j1.getMazo().getSacrificeCards().size());
	}

	// Fronteras: 3 normales y 1 sacrificio es el mínimo exacto
	@ParameterizedTest
	@CsvSource({ "3,1", "4,1", "3,2", "10,24" })
	void testRepartirManoInicialFuncionaConMazoSuficiente(int normales, int sacrificios) {
		Jugador j = crearJugador(Jugador.JUGADOR_1, normales, sacrificios);

		j.repartirManoInicial();

		assertEquals(4, j.getMano().size());
		assertEquals(normales - 3, j.getMazo().getCardDeck().size());
		assertEquals(sacrificios - 1, j.getMazo().getSacrificeCards().size());
	}

	@ParameterizedTest
	@CsvSource({ "2,1", "1,5", "0,5", "3,0", "0,0", "2,0" })
	void testRepartirManoInicialLanzaExcepcionConMazoInsuficiente(int normales, int sacrificios) {
		Jugador j = crearJugador(Jugador.JUGADOR_1, normales, sacrificios);

		assertThrows(IllegalStateException.class, () -> j.repartirManoInicial());

		// un reparto fallido no debe dejar nada a medias
		assertTrue(j.getMano().isEmpty());
		assertEquals(normales, j.getMazo().getCardDeck().size());
		assertEquals(sacrificios, j.getMazo().getSacrificeCards().size());
	}
}
