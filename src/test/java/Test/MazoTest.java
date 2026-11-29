package Test;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.params.provider.CsvSource;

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
	
	/** Crea un archivo mazos.csv temporal con el contenido indicado. */
	private Path crearMazosCsvTemporal(String contenido) throws IOException {
		Path file = tempDir.resolve("mazos_test.csv");
		Files.writeString(file, contenido);
		return file;
	}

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
	
	/* ------------- Loop testing: bucle de sacrificios del constructor ------------- */

	// Bucle simple: 0 (se salta), 1, 2, m (12), n-1 (23), n (24 = valor por defecto), n+1 (25)
	@ParameterizedTest
	@ValueSource(ints = { 0, 1, 2, 12, 23, 24, 25 })
	void testConstructorCreaTantosSacrificiosComoSeIndica(int cantidad) {
		Mazo mazo = new Mazo(1, "Bucle", List.of(), cantidad);

		assertEquals(cantidad, mazo.getSacrificeCards().size());
		assertTrue(mazo.getCardDeck().isEmpty());
	}

	// Valor fuera de rango: el bucle no entra y el mazo queda sin sacrificios
	@Test
	void testConstructorConCantidadNegativaSaltaElBucle() {
		Mazo mazo = new Mazo(1, "Negativo", List.of(), -1);

		assertTrue(mazo.getSacrificeCards().isEmpty());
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

	/* ----------------------------- Barajar ----------------------------- */

	@Test
	void testBarajarMantieneExactamenteLasMismasCartas() {
		List<Carta> iniciales = crearCartas(
				"Living_Wall", "Wolf", "Coyote", "Wojtek", "Mantis",
				"Spider", "Barricade", "Anomalocaris", "Cowboy", "Turtle"
		);
		Mazo mazo = new Mazo(1, "Barajable", iniciales, 24);

		mazo.barajarCartas();

		assertEquals(iniciales.size(), mazo.getCardDeck().size());
		assertTrue(mazo.getCardDeck().containsAll(iniciales));
		assertEquals(24, mazo.getSacrificeCards().size());
	}

	/* ---------------------- Carga desde CSV (temporal) ---------------------- */

	@Test
	void testCargarDesdeCsvInstanciaTodosLosTiposDeCartaCorrectamente() throws IOException {
		String contenidoCsv = String.join("\n",
				"deck_id,deck_name,sacrifices,cards",
				"10,Todos_Los_Tipos,24,Wolf;Turtle;Mantis;Spider;Porcupine;Anomalocaris;Cowboy"
		);
		Path csv = crearMazosCsvTemporal(contenidoCsv);

		Mazo mazo = Mazo.cargarDesdeCsv(csv.toString(), 10, factory);

		assertEquals(10, mazo.getId());
		assertEquals("Todos_Los_Tipos", mazo.getNombre());
		assertEquals(7, mazo.getCardDeck().size());
		assertEquals(24, mazo.getSacrificeCards().size());

		// DE -> Carta base
		Carta de = mazo.robarCarta();
		assertEquals(Carta.class, de.getClass());
		assertEquals("Wolf", de.getName());
		assertEquals(3, de.getHealth());
		assertEquals(1, de.getDamage());
		assertEquals(2, de.getCost());

		// SH -> Shielded
		Carta sh = mazo.robarCarta();
		assertInstanceOf(Shielded.class, sh);
		assertEquals("Turtle", sh.getName());
		assertFalse(((Shielded) sh).getHasBeenDamaged());

		// DS -> DualStrike
		Carta ds = mazo.robarCarta();
		assertInstanceOf(DualStrike.class, ds);
		assertEquals("Mantis", ds.getName());

		// TS -> TrippleStrike
		Carta ts = mazo.robarCarta();
		assertInstanceOf(TrippleStrike.class, ts);
		assertEquals("Spider", ts.getName());

		// TH -> Thorns
		Carta th = mazo.robarCarta();
		assertInstanceOf(Thorns.class, th);
		assertEquals("Porcupine", th.getName());

		// EV -> Evolving
		Carta ev = mazo.robarCarta();
		assertInstanceOf(Evolving.class, ev);
		assertEquals("Anomalocaris", ev.getName());
		assertFalse(((Evolving) ev).hasEvolved());

		// SN -> Sniper
		Carta sn = mazo.robarCarta();
		assertInstanceOf(Sniper.class, sn);
		assertEquals("Cowboy", sn.getName());
	}

	@Test
	void testCargarDesdeCsvConMultiplicadoresCreaCopiasIndependientes() throws IOException {
		String contenidoCsv = String.join("\n",
				"deck_id,deck_name,sacrifices,cards",
				"1,Copias_Test,24,Reinforced_Wall:2;Grower_Entity:2"
		);
		Path csv = crearMazosCsvTemporal(contenidoCsv);

		Mazo mazo = Mazo.cargarDesdeCsv(csv.toString(), 1, factory);

		assertEquals(4, mazo.getCardDeck().size());

		Shielded muro1 = (Shielded) mazo.robarCarta();
		Shielded muro2 = (Shielded) mazo.robarCarta();
		assertNotSame(muro1, muro2);

		// Dañar el escudo de muro1 no activa el escudo de muro2
		muro1.receiveDamage(0, 0, 2);
		assertTrue(muro1.getHasBeenDamaged());
		assertFalse(muro2.getHasBeenDamaged());

		Evolving evo1 = (Evolving) mazo.robarCarta();
		Evolving evo2 = (Evolving) mazo.robarCarta();
		assertNotSame(evo1, evo2);

		// Evolucionar evo1 no evoluciona evo2
		evo1.Evolve();
		assertTrue(evo1.hasEvolved());
		assertEquals(3, evo1.getHealth());
		assertEquals(2, evo1.getDamage());
		assertFalse(evo2.hasEvolved());
		assertEquals(2, evo2.getHealth());
		assertEquals(1, evo2.getDamage());
	}

	@Test
	void testCargarDesdeCsvUsa24SacrificiosPorDefectoSiLaColumnaEstaVacia() throws IOException {
		String contenidoCsv = String.join("\n",
				"deck_id,deck_name,sacrifices,cards",
				"5,Default_Sacrifices,,Wolf:2;Turtle"
		);
		Path csv = crearMazosCsvTemporal(contenidoCsv);

		Mazo mazo = Mazo.cargarDesdeCsv(csv.toString(), 5, factory);

		assertEquals(24, mazo.getSacrificeCards().size());
		assertEquals(3, mazo.getCardDeck().size());
	}

	@Test
	void testModificarUnaCartaRobadaNoAfectaAOtroMazoCargadoConElMismoId() throws IOException {
		String contenidoCsv = String.join("\n",
				"deck_id,deck_name,sacrifices,cards",
				"1,Mazo_A,24,Wojtek"
		);
		Path csv = crearMazosCsvTemporal(contenidoCsv);

		Mazo mazoA = Mazo.cargarDesdeCsv(csv.toString(), 1, factory);
		Mazo mazoB = Mazo.cargarDesdeCsv(csv.toString(), 1, factory);

		Carta cartaA = mazoA.robarCarta();
		Carta cartaB = mazoB.robarCarta();

		cartaA.receiveDamage(0, 0, 3);

		assertEquals(1, cartaA.getHealth());
		assertEquals(4, cartaB.getHealth());
	}

	/* ------------------------ Casos de error ------------------------ */

	@Test
	void testCargarDesdeCsvLanzaExcepcionSiElIdNoExiste() throws IOException {
		String contenidoCsv = String.join("\n",
				"deck_id,deck_name,sacrifices,cards",
				"1,Unico_Mazo,24,Wolf"
		);
		Path csv = crearMazosCsvTemporal(contenidoCsv);

		assertThrows(IllegalArgumentException.class,
				() -> Mazo.cargarDesdeCsv(csv.toString(), 999, factory));
	}

	@Test
	void testCargarDesdeCsvLanzaExcepcionSiUnaCartaNoExisteEnElGlosario() throws IOException {
		String contenidoCsv = String.join("\n",
				"deck_id,deck_name,sacrifices,cards",
				"1,Mazo_Invalido,24,Wolf;Carta_Inventada"
		);
		Path csv = crearMazosCsvTemporal(contenidoCsv);

		assertThrows(IllegalArgumentException.class,
				() -> Mazo.cargarDesdeCsv(csv.toString(), 1, factory));
	}

	@Test
	void testCargarDesdeCsvLanzaExcepcionSiElArchivoNoExiste() {
		assertThrows(IOException.class,
				() -> Mazo.cargarDesdeCsv("src/main/java/resources/no_existe.csv", 1, factory));
	}

	/* ------------------ Integracion con resources reales ------------------ */

	@Test
	void testCargaMazoDesdeResourcesRealesSiExisteElArchivo() throws IOException {
		Path realMazos = Path.of(MAZOS_CSV_PATH);
		Assumptions.assumeTrue(
				Files.exists(realMazos),
				"Se omite si aun no has creado src/main/java/resources/mazos.csv"
		);

		Mazo mazo = Mazo.cargarDesdeCsv(MAZOS_CSV_PATH, 1, factory);

		assertNotNull(mazo);
		assertEquals(1, mazo.getId());
		assertFalse(mazo.getCardDeck().isEmpty());
		assertEquals(24, mazo.getSacrificeCards().size());
	}
	

		/* ------------- Ampliación barajarCartas ------------- */

		@Test
		void testBarajarMazoVacioNoFallaYSigueVacio() {
			Mazo mazo = new Mazo(1, "Vacio", List.of(), 0);

			assertDoesNotThrow(() -> mazo.barajarCartas());

			assertTrue(mazo.getCardDeck().isEmpty());
		}

		@Test
		void testBarajarMazoDeUnaCartaLaMantiene() {
			List<Carta> iniciales = crearCartas("Wolf");
			Mazo mazo = new Mazo(1, "Una", iniciales, 0);

			mazo.barajarCartas();

			assertEquals(1, mazo.getCardDeck().size());
			assertSame(iniciales.get(0), mazo.robarCarta());
		}

		/* ------------- cargarDesdeCsv ------------- */

		private static final String CSV_TRES_MAZOS = String.join("\n",
				"deck_id,deck_name,sacrifices,cards",
				"1,Primero,24,Wolf",
				"2,Medio,10,Wolf:2;Turtle",
				"3,Ultimo,5,Coyote");

		// Fronteras: primer mazo, mazo intermedio y último mazo del archivo
		@ParameterizedTest
		@CsvSource({ "1,Primero,1,24", "2,Medio,3,10", "3,Ultimo,1,5" })
		void testCargarDesdeCsvEncuentraElMazoEnCualquierPosicion(int id, String nombre, int normales,
				int sacrificios) throws IOException {
			Path csv = crearMazosCsvTemporal(CSV_TRES_MAZOS);

			Mazo mazo = Mazo.cargarDesdeCsv(csv.toString(), id, factory);

			assertEquals(id, mazo.getId());
			assertEquals(nombre, mazo.getNombre());
			assertEquals(normales, mazo.getCardDeck().size());
			assertEquals(sacrificios, mazo.getSacrificeCards().size());
		}

		@Test
		void testCargarDesdeCsvIgnoraLineasEnBlancoYLineasIncompletas() throws IOException {
			Path csv = crearMazosCsvTemporal(String.join("\n",
					"deck_id,deck_name,sacrifices,cards",
					"",
					"1,Incompleto,24",   // menos de 4 campos
					"   ",
					"2,Valido,24,Wolf"));

			Mazo mazo = Mazo.cargarDesdeCsv(csv.toString(), 2, factory);

			assertEquals("Valido", mazo.getNombre());
		}

		@Test
		void testCargarDesdeCsvLanzaExcepcionSiLaLineaDelMazoEstaIncompleta() throws IOException {
			Path csv = crearMazosCsvTemporal(String.join("\n",
					"deck_id,deck_name,sacrifices,cards",
					"1,Incompleto,24"));

			assertThrows(IllegalArgumentException.class,
					() -> Mazo.cargarDesdeCsv(csv.toString(), 1, factory));
		}

		@Test
		void testCargarDesdeCsvConSoloLaCabeceraLanzaExcepcion() throws IOException {
			Path csv = crearMazosCsvTemporal("deck_id,deck_name,sacrifices,cards");

			assertThrows(IllegalArgumentException.class,
					() -> Mazo.cargarDesdeCsv(csv.toString(), 1, factory));
		}

		@Test
		void testCargarDesdeCsvConIdNoNumericoLanzaNumberFormatException() throws IOException {
			Path csv = crearMazosCsvTemporal(String.join("\n",
					"deck_id,deck_name,sacrifices,cards",
					"abc,Roto,24,Wolf"));

			assertThrows(NumberFormatException.class,
					() -> Mazo.cargarDesdeCsv(csv.toString(), 1, factory));
		}

		// Frontera: 0 sacrificios explícitos no es lo mismo que columna vacía (que da 24)
		@Test
		void testCargarDesdeCsvConCeroSacrificiosNoUsaElValorPorDefecto() throws IOException {
			Path csv = crearMazosCsvTemporal(String.join("\n",
					"deck_id,deck_name,sacrifices,cards",
					"1,SinSacrificios,0,Wolf"));

			Mazo mazo = Mazo.cargarDesdeCsv(csv.toString(), 1, factory);

			assertTrue(mazo.getSacrificeCards().isEmpty());
		}

		/* ------------- Ampliación caja negra: parsearCartas (bucles anidados) ------------- */

		@Test
		void testParsearCartasConCampoVacioDevuelveListaVacia() {
			assertTrue(Mazo.parsearCartas("", factory).isEmpty());
		}

		// entradas x cantidad: 1 entrada sin cantidad, cantidad 0/1/2, varias entradas, entradas vacías, cantidad negativa
		@ParameterizedTest
		@CsvSource({
			"Wolf,1", "Wolf:0,0", "Wolf:1,1", "Wolf:2,2", "Wolf:2;Turtle,3",
			"Wolf;Turtle;Coyote,3", "Wolf:2;;Turtle:3,5", "Wolf:2;,2", ";Wolf,1", "Wolf:-1,0" })
		void testParsearCartasCuentaLasCartasEsperadas(String campo, int esperadas) {
			assertEquals(esperadas, Mazo.parsearCartas(campo, factory).size());
		}

		@Test
		void testParsearCartasRespetaElOrdenYRecortaEspacios() {
			List<Carta> cartas = Mazo.parsearCartas(" Wolf : 2 ; Turtle ", factory);

			assertEquals(3, cartas.size());
			assertEquals("Wolf", cartas.get(0).getName());
			assertEquals("Wolf", cartas.get(1).getName());
			assertEquals("Turtle", cartas.get(2).getName());
		}

		@Test
		void testParsearCartasConCantidadNoNumericaLanzaNumberFormatException() {
			assertThrows(NumberFormatException.class, () -> Mazo.parsearCartas("Wolf:x", factory));
		}

		@Test
		void testParsearCartasConCartaDesconocidaLanzaExcepcion() {
			assertThrows(IllegalArgumentException.class, () -> Mazo.parsearCartas("Wolf;Inventada", factory));
		}
		
		/* ------------- listarMazos (selección de mazo en la vista) ------------- */

		@Test
		void testListarMazosDevuelveTodosLosMazosEnElOrdenDelArchivo() throws IOException {
			Path csv = crearMazosCsvTemporal(CSV_TRES_MAZOS);

			Map<Integer, String> mazos = Mazo.listarMazos(csv.toString());

			assertEquals(List.of(1, 2, 3), new ArrayList<>(mazos.keySet()));
			assertEquals("Primero", mazos.get(1));
			assertEquals("Medio", mazos.get(2));
			assertEquals("Ultimo", mazos.get(3));
		}

		@Test
		void testListarMazosConSoloLaCabeceraDevuelveUnMapaVacio() throws IOException {
			Path csv = crearMazosCsvTemporal("deck_id,deck_name,sacrifices,cards");

			assertTrue(Mazo.listarMazos(csv.toString()).isEmpty());
		}

		@Test
		void testListarMazosIgnoraLineasEnBlancoYLineasIncompletas() throws IOException {
			Path csv = crearMazosCsvTemporal(String.join("\n",
					"deck_id,deck_name,sacrifices,cards",
					"",
					"1,Incompleto,24",
					"   ",
					"2,Valido,24,Wolf"));

			Map<Integer, String> mazos = Mazo.listarMazos(csv.toString());

			assertEquals(1, mazos.size());
			assertEquals("Valido", mazos.get(2));
		}

		@Test
		void testListarMazosConArchivoInexistenteLanzaIOException() {
			assertThrows(IOException.class, () -> Mazo.listarMazos(tempDir.resolve("no_existe.csv").toString()));
		}

		@Test
		void testListarMazosConIdNoNumericoLanzaNumberFormatException() throws IOException {
			Path csv = crearMazosCsvTemporal(String.join("\n",
					"deck_id,deck_name,sacrifices,cards",
					"abc,Roto,24,Wolf"));

			assertThrows(NumberFormatException.class, () -> Mazo.listarMazos(csv.toString()));
		}

		@Test
		void testListarMazosConElArchivoRealDevuelveLosTresMazosPreestablecidos() throws IOException {
			Map<Integer, String> mazos = Mazo.listarMazos("src/main/java/resources/mazos.csv");

			assertEquals(List.of(1, 2, 3, 4), new ArrayList<>(mazos.keySet()));
			assertEquals("Wilds_Aggro", mazos.get(1));
			assertEquals("Iron_Defense", mazos.get(2));
			assertEquals("Old_Eyes", mazos.get(3));
		}
}