package Test;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import codi.Carta;
import codi.Jugador;
import codi.Mazo;
import codi.Partida;
import codi.Sacrificio;
import codi.Tablero;
import controlador.Controlador;
import controlador.EstadoVista;
import controlador.Vista;

class ControladorTest {

	private static final String RUTA_CARTAS = "src/main/java/resources/cartas.csv";
	private static final String RUTA_MAZOS = "src/main/java/resources/mazos.csv";

	static class VistaFalsa implements Vista {
		Controlador controlador;
		boolean resolverSolo = true;
		int resoluciones = 0;
		final List<Integer> tiposDePaso = new ArrayList<>();
		final List<String> atacantes = new ArrayList<>();
		final Deque<Integer> mazosAElegir = new ArrayDeque<>();
		final List<EstadoVista> estados = new ArrayList<>();
		final List<String> mensajes = new ArrayList<>();
		final List<Integer> relevos = new ArrayList<>();
		int ganadorAvisado = 0;
		boolean jugarOtraPartida = false;

		@Override public void setControlador(Controlador controlador) { this.controlador = controlador; }
		@Override public Optional<Integer> pedirMazo(int jugador, Map<Integer, String> mazos) {
			return Optional.ofNullable(mazosAElegir.poll());
		}
		@Override public void mostrar(EstadoVista estado) { estados.add(estado); }
		@Override public void mostrarMensaje(String mensaje) { mensajes.add(mensaje); }
		@Override public void empezarResolucion() {
			resoluciones++;
			if (resolverSolo) {
				while (controlador.alSiguientePaso()) {
				}
				controlador.alFinalizarResolucion();
			}
		}
		@Override public void mostrarPaso(EstadoVista estado) {
			Tablero t = estado.partida().getTablero();
			tiposDePaso.add(t.getUltimoPaso());
			atacantes.add(t.getUltimoAtacante() == null ? "" : t.getUltimoAtacante().getCard().getName());
			estados.add(estado);
		}
		@Override public void avisarCambioDeTurno(int jugador) { relevos.add(jugador); }
		@Override public boolean mostrarGanador(int jugador) { ganadorAvisado = jugador; return jugarOtraPartida; }

		EstadoVista ultimoEstado() { return estados.get(estados.size() - 1); }
		String ultimoMensaje() { return mensajes.get(mensajes.size() - 1); }
	}

	private VistaFalsa vista;
	private Tablero tablero;
	private Partida partida;
	private Controlador controlador;

	@BeforeEach
	void setUp() {
		vista = new VistaFalsa();
		tablero = new Tablero();
		partida = crearPartida(tablero);
		controlador = new Controlador(vista, partida);
	}

	private Jugador crearJugador(int id) {
		List<Carta> normales = new ArrayList<>();
		for (int i = 0; i < 5; i++)
			normales.add(new Carta(2, 1, 1, "Normal" + i));
		return new Jugador(id, new Mazo(1, "Mazo_Test", normales, 24));
	}

	private Partida crearPartida(Tablero tablero) {
		Partida p = new Partida(crearJugador(Jugador.JUGADOR_1), crearJugador(Jugador.JUGADOR_2), tablero);
		p.iniciar();
		return p;
	}

	private Carta sacrificioDeLaMano() {
		return partida.getJugadorActual().getMano().stream()
				.filter(c -> c instanceof Sacrificio).findFirst().orElseThrow();
	}

	@Test
	void testIniciarConDosMazosCreaLaPartidaYAvisaAlJugador1() {
		VistaFalsa v = new VistaFalsa();
		v.mazosAElegir.add(1);
		v.mazosAElegir.add(2);
		Controlador c = new Controlador(v, RUTA_CARTAS, RUTA_MAZOS);

		c.iniciar();

		assertNotNull(c.getPartida());
		assertEquals(Jugador.JUGADOR_1, c.getPartida().getJugadorActual().getId());
		assertEquals(List.of(Jugador.JUGADOR_1), v.relevos);
		assertTrue(v.ultimoEstado().manoVisible());
		assertEquals(4, c.getPartida().getJugador(Jugador.JUGADOR_1).getMano().size());
		assertEquals(4, c.getPartida().getJugador(Jugador.JUGADOR_2).getMano().size());
	}

	@Test
	void testIniciarOcultaLaManoAntesDelAvisoDeRelevo() {
		VistaFalsa v = new VistaFalsa();
		v.mazosAElegir.add(1);
		v.mazosAElegir.add(1);
		Controlador c = new Controlador(v, RUTA_CARTAS, RUTA_MAZOS);

		c.iniciar();

		assertFalse(v.estados.get(0).manoVisible());
		assertTrue(v.estados.get(1).manoVisible());
	}

	@Test
	void testIniciarSiElJugador1CancelaNoCreaPartida() {
		VistaFalsa v = new VistaFalsa();
		Controlador c = new Controlador(v, RUTA_CARTAS, RUTA_MAZOS);

		c.iniciar();

		assertNull(c.getPartida());
		assertTrue(v.estados.isEmpty());
	}

	@Test
	void testIniciarSiElJugador2CancelaNoCreaPartida() {
		VistaFalsa v = new VistaFalsa();
		v.mazosAElegir.add(1);
		Controlador c = new Controlador(v, RUTA_CARTAS, RUTA_MAZOS);

		c.iniciar();

		assertNull(c.getPartida());
	}

	@Test
	void testIniciarConArchivoInexistenteMuestraUnMensajeDeError() {
		VistaFalsa v = new VistaFalsa();
		Controlador c = new Controlador(v, "no_existe_cartas.csv", RUTA_MAZOS);

		c.iniciar();

		assertNull(c.getPartida());
		assertTrue(v.ultimoMensaje().startsWith("No se ha podido iniciar la partida"));
	}

	@Test
	void testRobarSacrificioAnadeUnaCartaALaManoYRedibuja() {
		controlador.alRobarSacrificio();

		assertEquals(5, partida.getJugadorActual().getMano().size());
		assertTrue(vista.ultimoEstado().manoVisible());
	}

	@Test
	void testRobarDosVecesEnElMismoTurnoMuestraElMotivo() {
		controlador.alRobarSacrificio();

		controlador.alRobarCarta();

		assertEquals("Ya has robado una carta este turno", vista.ultimoMensaje());
		assertEquals(5, partida.getJugadorActual().getMano().size());
	}

	@Test
	void testTerminarTurnoPasaAlJugador2YAvisaDelRelevo() {
		controlador.alRobarSacrificio();

		controlador.alTerminarTurno();

		assertEquals(Jugador.JUGADOR_2, partida.getJugadorActual().getId());
		assertEquals(List.of(Jugador.JUGADOR_2), vista.relevos);
	}

	@Test
	void testTerminarTurnoSinRobarMuestraElMotivoYNoCambiaDeTurno() {
		controlador.alTerminarTurno();

		assertEquals("Has de robar antes de pasar el turno", vista.ultimoMensaje());
		assertEquals(Jugador.JUGADOR_1, partida.getJugadorActual().getId());
		assertTrue(vista.relevos.isEmpty());
	}

	@Test
	void testSeleccionarUnaCartaLaGuardaYRedibuja() {
		Carta carta = sacrificioDeLaMano();

		controlador.alSeleccionarCarta(carta);

		assertSame(carta, controlador.getSeleccion());
		assertSame(carta, vista.ultimoEstado().seleccion());
	}

	@Test
	void testSeleccionarLaMismaCartaDosVecesLaDeselecciona() {
		Carta carta = sacrificioDeLaMano();
		controlador.alSeleccionarCarta(carta);

		controlador.alSeleccionarCarta(carta);

		assertNull(controlador.getSeleccion());
	}

	@Test
	void testActivarElModoSacrificioDeseleccionaLaCarta() {
		controlador.alSeleccionarCarta(sacrificioDeLaMano());

		controlador.alActivarModoSacrificio();

		assertTrue(controlador.isModoSacrificio());
		assertNull(controlador.getSeleccion());
	}

	@Test
	void testPulsarCasillaDeAtrasConCartaSeleccionadaLaColoca() {
		controlador.alRobarSacrificio();
		Carta sacrificio = sacrificioDeLaMano();
		controlador.alSeleccionarCarta(sacrificio);

		controlador.alPulsarCasilla(2, 0);

		assertSame(sacrificio, tablero.getSlot(2, 0).getCard());
		assertNull(controlador.getSeleccion());
		assertEquals("", vista.ultimoMensaje());
	}

	@Test
	void testPulsarCasillaDeOtraColumnaConCartaSeleccionadaMuestraElMotivo() {
		controlador.alRobarSacrificio();
		Carta sacrificio = sacrificioDeLaMano();
		controlador.alSeleccionarCarta(sacrificio);

		controlador.alPulsarCasilla(2, 1);

		assertEquals("Las cartas se colocan en tu columna de atrás", vista.ultimoMensaje());
		assertSame(sacrificio, controlador.getSeleccion());
		assertTrue(tablero.getSlot(2, 1).isEmpty());
	}

	@Test
	void testModoSacrificioSacrificaUnaCartaPropiaYDaEnergia() {
		controlador.alRobarSacrificio();
		controlador.alSeleccionarCarta(sacrificioDeLaMano());
		controlador.alPulsarCasilla(0, 0);
		controlador.alActivarModoSacrificio();

		controlador.alPulsarCasilla(0, 0);

		assertTrue(tablero.getSlot(0, 0).isEmpty());
		assertEquals(Jugador.ENERGIA_POR_SACRIFICIO, partida.getJugadorActual().getEnergy());
		assertFalse(controlador.isModoSacrificio());
	}

	private void jugarUnaRondaCompleta() {
		controlador.alRobarSacrificio();
		controlador.alTerminarTurno();
		controlador.alRobarSacrificio();
		controlador.alTerminarTurno();
	}

	@Test
	void testTrasLaResolucionEmpiezaElTurnoDelJugador1() {
		jugarUnaRondaCompleta();

		assertEquals(Jugador.JUGADOR_1, partida.getJugadorActual().getId());
		assertEquals(Jugador.JUGADOR_1, (int) vista.relevos.get(vista.relevos.size() - 1));
		assertTrue(vista.ultimoEstado().manoVisible());
	}
}