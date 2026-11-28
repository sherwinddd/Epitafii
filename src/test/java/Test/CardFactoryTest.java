package Test;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import codi.CardFactory;
import codi.Carta;

class CardFactoryTest {

	private static final String CARTAS_CSV_PATH = "src/main/java/resources/cartas.csv";
	private static final String CABECERA = "type,health,damage,cost,name";

	private CardFactory factory;

	@TempDir
	Path tempDir;

	@BeforeEach
	void setUp() {
		factory = new CardFactory();
	}

	/* ---------------------------- Helpers ---------------------------- */

	/** Crea un catálogo temporal con la cabecera y las líneas indicadas. */
	private Path crearCatalogo(String... lineas) throws IOException {
		Path file = tempDir.resolve("cartas_test.csv");
		Files.writeString(file, CABECERA + "\n" + String.join("\n", lineas));
		return file;
	}

	/* ------------------------------ loadCatalog ------------------------------ */

	@Test
	void testLoadCatalogCargaTodasLasCartasDelArchivo() throws IOException {
		factory.loadCatalog(crearCatalogo("DE,2,1,1,Lobo", "SH,4,0,3,Tortuga").toString());

		Carta lobo = factory.createCard("Lobo");
		Carta tortuga = factory.createCard("Tortuga");

		assertEquals(2, lobo.getHealth());
		assertEquals(1, lobo.getDamage());
		assertEquals(1, lobo.getCost());
		assertEquals("Tortuga", tortuga.getName());
		assertEquals(4, tortuga.getHealth());
	}

	@Test
	void testLoadCatalogConArchivoInexistenteLanzaIOException() {
		assertThrows(IOException.class,
				() -> factory.loadCatalog(tempDir.resolve("no_existe.csv").toString()));
	}

	@Test
	void testLoadCatalogConSoloLaCabeceraDejaElCatalogoVacio() throws IOException {
		factory.loadCatalog(crearCatalogo().toString());

		assertThrows(IllegalArgumentException.class, () -> factory.createCard("Lobo"));
	}

	@Test
	void testLoadCatalogIgnoraLineasEnBlancoYLineasIncompletas() throws IOException {
		Path csv = crearCatalogo("", "DE,2,1,1", "   ", "DE,2,1,1,Lobo");   // la 2.ª línea tiene 4 campos

		assertDoesNotThrow(() -> factory.loadCatalog(csv.toString()));

		assertEquals("Lobo", factory.createCard("Lobo").getName());
	}

	@Test
	void testLoadCatalogRecortaLosEspaciosDeCadaCampo() throws IOException {
		factory.loadCatalog(crearCatalogo(" DE , 2 , 1 , 1 , Lobo ").toString());

		Carta lobo = factory.createCard("Lobo");

		assertEquals("Lobo", lobo.getName());
		assertEquals(2, lobo.getHealth());
	}

	@Test
	void testLoadCatalogDosVecesReemplazaElCatalogoAnterior() throws IOException {
		Path primero = crearCatalogo("DE,2,1,1,CartaA");
		factory.loadCatalog(primero.toString());
		Files.writeString(primero, CABECERA + "\nDE,3,1,1,CartaB");

		factory.loadCatalog(primero.toString());

		assertThrows(IllegalArgumentException.class, () -> factory.createCard("CartaA"));
		assertEquals("CartaB", factory.createCard("CartaB").getName());
	}

	@Test
	void testLoadCatalogConValorNoNumericoLanzaNumberFormatException() throws IOException {
		Path csv = crearCatalogo("DE,x,1,1,Roto");

		assertThrows(NumberFormatException.class, () -> factory.loadCatalog(csv.toString()));
	}

	@Test
	void testLoadCatalogConElArchivoRealDeCartas() throws IOException {
		assertDoesNotThrow(() -> factory.loadCatalog(CARTAS_CSV_PATH));

		assertEquals("Wolf", factory.createCard("Wolf").getName());
	}

	/* ------------------------------- createCard ------------------------------- */

	// Una partición por cada tipo soportado
	@ParameterizedTest
	@CsvSource({
		"DE,Carta", "SH,Shielded", "DS,DualStrike", "TS,TrippleStrike",
		"TH,Thorns", "EV,Evolving", "SN,Sniper" })
	void testCreateCardInstanciaLaClaseSegunElTipo(String tipo, String claseEsperada) throws IOException {
		factory.loadCatalog(crearCatalogo(tipo + ",4,2,3,Prueba").toString());

		Carta carta = factory.createCard("Prueba");

		assertEquals(claseEsperada, carta.getClass().getSimpleName());
		assertEquals(4, carta.getHealth());
		assertEquals(2, carta.getDamage());
		assertEquals(3, carta.getCost());
		assertEquals("Prueba", carta.getName());
	}

	@Test
	void testCreateCardConTipoDesconocidoLanzaExcepcion() throws IOException {
		factory.loadCatalog(crearCatalogo("XX,1,1,1,Rara").toString());

		assertThrows(IllegalArgumentException.class, () -> factory.createCard("Rara"));
	}

	@Test
	void testCreateCardConNombreInexistenteLanzaExcepcion() throws IOException {
		factory.loadCatalog(crearCatalogo("DE,2,1,1,Lobo").toString());

		assertThrows(IllegalArgumentException.class, () -> factory.createCard("Inventada"));
	}

	@Test
	void testCreateCardDistingueMayusculasDeMinusculas() throws IOException {
		factory.loadCatalog(crearCatalogo("DE,2,1,1,Lobo").toString());

		assertThrows(IllegalArgumentException.class, () -> factory.createCard("lobo"));
	}

	@Test
	void testCreateCardRecortaLosEspaciosDelNombreBuscado() throws IOException {
		factory.loadCatalog(crearCatalogo("DE,2,1,1,Lobo").toString());

		assertEquals("Lobo", factory.createCard("  Lobo ").getName());
	}

	@Test
	void testCreateCardSinHaberCargadoElCatalogoLanzaExcepcion() {
		assertThrows(IllegalArgumentException.class, () -> factory.createCard("Lobo"));
	}

	@Test
	void testCreateCardDevuelveInstanciasIndependientes() throws IOException {
		factory.loadCatalog(crearCatalogo("DE,2,1,1,Lobo").toString());

		Carta primera = factory.createCard("Lobo");
		Carta segunda = factory.createCard("Lobo");

		assertNotSame(primera, segunda);
		primera.receiveDamage(0, 0, 1);
		assertEquals(1, primera.getHealth());
		assertEquals(2, segunda.getHealth());
	}
}
