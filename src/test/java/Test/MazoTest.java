package Test;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;


import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import codi.CardFactory;
import codi.Carta;
import codi.DualStrike;
import codi.Evolving;
import codi.Mazo;
import codi.Sacrificio;
import codi.Shielded;
import codi.Sniper;
import codi.Thorns;
import codi.TrippleStrike;

class MazoTest {

	private static final String CARTAS_CSV_PATH = "src/main/java/resources/cartas.csv";
	private static final String MAZOS_CSV_PATH = "src/main/java/resources/mazos.csv";

	private CardFactory factory;

	@TempDir
	Path tempDir;

	@BeforeEach
	void setUp() throws IOException {
		factory = new CardFactory();
		factory.loadCatalog(CARTAS_CSV_PATH);
	}
	
	/* ---------------------------- Helpers ---------------------------- */

	/** Devuelve una lista de cartas reales creadas con la factory a partir de sus nombres. */
	private List<Carta> crearCartas(String... nombres) {
		return Arrays.stream(nombres)
				.map(factory::createCard)
				.toList();
	}
	
	/* -------------------- Constructor y estado inicial -------------------- */

	@Test
	void testConstructorInicializaDatosYCartasDeSacrificio() {
		List<Carta> iniciales = crearCartas("Wolf", "Coyote", "Turtle");
		Mazo mazo = new Mazo(1, "Mazo_Prueba", iniciales, 24);

		assertEquals(1, mazo.getId());
		assertEquals("Mazo_Prueba", mazo.getNombre());
		assertEquals(3, mazo.getCardDeck().size());
		assertEquals(24, mazo.getSacrificeCards().size());
	}

	@Test
	void testCartasDeSacrificioSonInstanciasIndependientesDeSacrificio() {
		Mazo mazo = new Mazo(1, "Mazo_Sacrificios", crearCartas("Wolf"), 5);

		Set<Carta> referencias = new HashSet<>();
		while (!mazo.getSacrificeCards().isEmpty()) {
			Carta c = mazo.robarSacrificio();
			assertNotNull(c);
			assertInstanceOf(Sacrificio.class, c);
			assertEquals("Sacrificio", c.getName());
			assertEquals(1, c.getHealth());
			assertEquals(0, c.getDamage());
			assertEquals(0, c.getCost());
			assertTrue(referencias.add(c), "Cada carta de sacrificio debe ser una instancia distinta");
		}
		assertEquals(5, referencias.size());
	}
	/* -------------------------- Robo de cartas -------------------------- */

	@Test
	void testRobarCartaRespetaElOrdenDelMazo() {
		List<Carta> iniciales = crearCartas("Living_Wall", "Wolf", "Coyote");
		Mazo mazo = new Mazo(1, "Orden", iniciales, 2);

		assertEquals("Living_Wall", mazo.robarCarta().getName());
		assertEquals("Wolf", mazo.robarCarta().getName());
		assertEquals("Coyote", mazo.robarCarta().getName());
		assertTrue(mazo.getCardDeck().isEmpty());
	}

	@Test
	void testRobarCartaConMazoVacioDevuelveNull() {
		Mazo mazo = new Mazo(1, "Vacio", List.of(), 0);

		assertNull(mazo.robarCarta());
		assertNull(mazo.robarSacrificio());
	}

	@Test
	void testRobarSacrificioReduceSoloLaPilaDeSacrificios() {
		Mazo mazo = new Mazo(1, "PilasSeparadas", crearCartas("Wolf", "Coyote"), 3);

		Carta sacrificio = mazo.robarSacrificio();

		assertInstanceOf(Sacrificio.class, sacrificio);
		assertEquals(2, mazo.getSacrificeCards().size());
		assertEquals(2, mazo.getCardDeck().size());
	}


}
