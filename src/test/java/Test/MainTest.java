package Test;

import codi.*;
import java.io.*;
import java.util.Scanner;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

class MainTest {

	
	private static final String RUTA_CARTAS = "src/main/java/resources/cartas.csv";
	private static final String RUTA_MAZOS = "src/main/java/resources/mazos.csv";
	
	private ByteArrayOutputStream bufferSalida;
	private PrintStream salida;
	
	@BeforeEach
	void setUp() {
		bufferSalida = new ByteArrayOutputStream();
		salida = new PrintStream(bufferSalida, true, StandardCharsets.UTF_8);
	}
	
	//helpers
	private Scanner simularEntrada(String... lineas) {
		return new Scanner(String.join("\n", lineas) + "\n");
	}

	private String textoSalida() {
		return bufferSalida.toString(StandardCharsets.UTF_8);
	}

	@Test
	void testDescribirFormateaCarta() {
		Carta carta = new Carta(4, 2, 1, "Lobo");

		String descripcion = Main.describir(carta);

		assertEquals("Lobo (vida 4, ataque 2, coste 1)", descripcion);
	}
	
	@Test
	void testLeerDevuelveEnteroYImprimeMensaje() {
		Scanner entrada = simularEntrada("3");

		int valor = Main.leer(entrada, salida, "Accion:");

		assertEquals(3, valor);
		assertTrue(textoSalida().contains("Accion:"));
	}
	
	@Test
	void testElegirJugadorCreaJugadorConMazoValido() throws IOException {
		CardFactory factory = new CardFactory();
		factory.loadCatalog(RUTA_CARTAS);
		Scanner entrada = simularEntrada("1");

		Jugador j1 = Main.elegirJugador(1, entrada, salida, RUTA_MAZOS, factory);

		assertNotNull(j1);
		assertEquals(1, j1.getId());
		assertTrue(textoSalida().contains("Mazo del jugador 1:"));
	}
	
	@Test
	void testMostrarImprimeEstadoTableroYMano() throws IOException {
		CardFactory factory = new CardFactory();
		factory.loadCatalog(RUTA_CARTAS);
		Jugador j1 = new Jugador(1, Mazo.cargarDesdeCsv(RUTA_MAZOS, 1, factory));
		Jugador j2 = new Jugador(-1, Mazo.cargarDesdeCsv(RUTA_MAZOS, 1, factory));
		Partida partida = new Partida(j1, j2, new Tablero());
		partida.iniciar();

		Main.mostrar(partida, salida);

		String out = textoSalida();
		assertTrue(out.contains("Jugador 1 | Energia:"));
		assertTrue(out.contains("Fila 1:"));
		assertTrue(out.contains("Fila 4:"));
	
	}
	
	@Test
	void testEjecutarFlujoBasicoDeAccionesYSalida() {
		// Mazo J1 (1), Mazo J2 (1), 1 (robar), 2 (sacrificio), 3-1-1 (jugar carta 1 en fila 1), 5 (terminar turno), 0 (salir)
		Scanner entrada = simularEntrada("1", "1", "1", "2", "3", "1", "1", "5", "0");

		Main.ejecutar(entrada, salida, RUTA_CARTAS, RUTA_MAZOS);

		String out = textoSalida();
		assertTrue(out.contains("Mazos disponibles:"));
		assertTrue(out.contains("Jugador 2 | Energia:"));
		assertTrue(out.contains("Partida cerrada sin declarar ganador."));
	}
}
