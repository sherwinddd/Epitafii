package Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;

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

	/** Vista falsa: guarda lo que el controlador le pide y responde con lo que el test le prepare. */
	static class VistaFalsa implements Vista {
		Controlador controlador;
		boolean resolverSolo = true;   // si es true, la vista falsa recorre todos los pasos nada más empezar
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
					// la vista real espera entre paso y paso; la falsa no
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

	/* ---------------------------- Helpers ---------------------------- */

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

	/* --------------------------------- iniciar --------------------------------- */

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

		assertFalse(v.estados.get(0).manoVisible());   // mientras se muestra el aviso
		assertTrue(v.estados.get(1).manoVisible());    // ya con el jugador listo
	}

	@Test
	void testIniciarSiElJugador1CancelaNoCreaPartida() {
		VistaFalsa v = new VistaFalsa();   // sin mazos preparados: pedirMazo devuelve vacío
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
	void testIniciarConMazoInexistenteMuestraUnMensajeDeError() {
		VistaFalsa v = new VistaFalsa();
		v.mazosAElegir.add(99);
		v.mazosAElegir.add(1);
		Controlador c = new Controlador(v, RUTA_CARTAS, RUTA_MAZOS);

		c.iniciar();

		assertNull(c.getPartida());
		assertTrue(v.ultimoMensaje().startsWith("No se ha podido iniciar la partida"));
	}

	/* ------------------------- Antes de iniciar la partida ------------------------- */

	@Test
	void testLasAccionesAntesDeIniciarNoHacenNadaNiFallan() {
		VistaFalsa v = new VistaFalsa();
		Controlador sinPartida = new Controlador(v);

		assertDoesNotThrow(() -> {
			sinPartida.alRobarCarta();
			sinPartida.alRobarSacrificio();
			sinPartida.alSeleccionarCarta(null);
			sinPartida.alActivarModoSacrificio();
			sinPartida.alPulsarCasilla(0, 0);
			sinPartida.alTerminarTurno();
			sinPartida.alSiguientePaso();
			sinPartida.alFinalizarResolucion();
		});

		assertTrue(v.estados.isEmpty());
	}

	/* ------------------------------ Robar y turnos ------------------------------ */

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
	void testTerminarTurnoReseteaLaSeleccionYElModoSacrificio() {
		controlador.alRobarSacrificio();
		controlador.alSeleccionarCarta(sacrificioDeLaMano());
		controlador.alActivarModoSacrificio();

		controlador.alTerminarTurno();

		assertNull(controlador.getSeleccion());
		assertFalse(controlador.isModoSacrificio());
	}

	/* ------------------------ Selección y modo sacrificio ------------------------ */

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
	void testActivarElModoSacrificioDosVecesLoApaga() {
		controlador.alActivarModoSacrificio();
		controlador.alActivarModoSacrificio();

		assertFalse(controlador.isModoSacrificio());
	}

	@Test
	void testSeleccionarUnaCartaApagaElModoSacrificio() {
		controlador.alActivarModoSacrificio();

		controlador.alSeleccionarCarta(sacrificioDeLaMano());

		assertFalse(controlador.isModoSacrificio());
	}

	/* ----------------------------- Pulsar una casilla ----------------------------- */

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
	void testPulsarCasillaSinSeleccionNiModoSacrificioMuestraAyuda() {
		controlador.alPulsarCasilla(0, 0);

		assertEquals("Selecciona una carta de tu mano o activa el modo sacrificio", vista.ultimoMensaje());
	}

	@Test
	void testColocarSinHaberRobadoMuestraElMotivoYConservaLaSeleccion() {
		Carta sacrificio = sacrificioDeLaMano();
		controlador.alSeleccionarCarta(sacrificio);

		controlador.alPulsarCasilla(0, 0);

		assertEquals("Debes robar una carta antes de jugar", vista.ultimoMensaje());
		assertSame(sacrificio, controlador.getSeleccion());
		assertTrue(tablero.getSlot(0, 0).isEmpty());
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

	@Test
	void testModoSacrificioSobreCasillaVaciaMuestraElMotivoYSigueActivo() {
		controlador.alRobarSacrificio();
		controlador.alActivarModoSacrificio();

		controlador.alPulsarCasilla(0, 0);

		assertEquals("No hay ninguna carta en esa casilla", vista.ultimoMensaje());
		assertTrue(controlador.isModoSacrificio());
	}

	@Test
	void testModoSacrificioSobreCartaDelRivalMuestraElMotivo() {
		controlador.alRobarSacrificio();
		tablero.placeCard(0, 3, new Carta(2, 1, 1, "Rival"));
		controlador.alActivarModoSacrificio();

		controlador.alPulsarCasilla(0, 3);

		assertEquals("Solo puedes sacrificar tus propias cartas", vista.ultimoMensaje());
		assertFalse(tablero.getSlot(0, 3).isEmpty());
	}

	/* ----------------------------------- Final ----------------------------------- */

	private void jugarUnaRondaCompleta() {
		controlador.alRobarSacrificio();
		controlador.alTerminarTurno();
		controlador.alRobarSacrificio();
		controlador.alTerminarTurno();
	}

	private Controlador controladorConDosCartasDelJugador1ListasParaGanar() {
		Tablero t = new Tablero();
		t.placeCard(0, 1, new Carta(5, 3, 1, "Atacante A"));
		t.placeCard(1, 1, new Carta(5, 3, 1, "Atacante B"));
		partida = crearPartida(t);
		tablero = t;
		return new Controlador(vista, partida);
	}

	@Test
	void testAlGanarUnJugadorSeAnunciaYNoSeReiniciaSiNoQuierenOtraPartida() {
		controlador = controladorConDosCartasDelJugador1ListasParaGanar();

		jugarUnaRondaCompleta();

		assertEquals(Jugador.JUGADOR_1, partida.getGanador());
		assertEquals(Jugador.JUGADOR_1, vista.ganadorAvisado);
		assertSame(partida, controlador.getPartida());
		assertFalse(vista.ultimoEstado().manoVisible());
	}

	@Test
	void testAlGanarSeReiniciaLaPartidaSiQuierenJugarOtra() {
		controlador = controladorConDosCartasDelJugador1ListasParaGanar();
		Partida anterior = partida;
		vista.jugarOtraPartida = true;
		vista.mazosAElegir.add(1);
		vista.mazosAElegir.add(2);

		jugarUnaRondaCompleta();

		assertNotSame(anterior, controlador.getPartida());
		assertEquals(0, controlador.getPartida().getGanador());
	}

	@Test
	void testTrasGanarLasAccionesMuestranQueLaPartidaNoEstaActiva() {
		controlador = controladorConDosCartasDelJugador1ListasParaGanar();
		jugarUnaRondaCompleta();

		controlador.alRobarCarta();

		assertEquals("La partida no esta activa", vista.ultimoMensaje());
	}

	/* ------------------------- Resolución del tablero por pasos ------------------------- */

	/** Tablero con una carta del jugador 1 y otra del jugador 2 que se atacan, listo para terminar la ronda. */
	private void prepararRondaConDosCartasEnfrentadas() {
		tablero.placeCard(1, 1, new Carta(5, 2, 1, "Atacante J1"));
		tablero.placeCard(1, 2, new Carta(5, 1, 1, "Atacante J2"));
	}

	@Test
	void testElTurnoDelJugador2SeResuelveEnPasosYLaVistaLosRecibeEnOrden() {
		prepararRondaConDosCartasEnfrentadas();

		jugarUnaRondaCompleta();

		assertEquals(1 + 2 + 1, vista.tiposDePaso.size());   // mover + un ataque por carta + limpieza
		assertEquals(Tablero.PASO_MOVER, (int) vista.tiposDePaso.get(0));
		assertEquals(Tablero.PASO_ATAQUE, (int) vista.tiposDePaso.get(1));
		assertEquals("Atacante J1", vista.atacantes.get(1));
		assertEquals("Atacante J2", vista.atacantes.get(2));
		assertEquals(Tablero.PASO_LIMPIEZA, (int) vista.tiposDePaso.get(3));
		assertEquals(1, vista.resoluciones);
	}

	@Test
	void testTrasLaResolucionEmpiezaElTurnoDelJugador1() {
		jugarUnaRondaCompleta();

		assertEquals(Jugador.JUGADOR_1, partida.getJugadorActual().getId());
		assertEquals(Jugador.JUGADOR_1, (int) vista.relevos.get(vista.relevos.size() - 1));
		assertTrue(vista.ultimoEstado().manoVisible());
	}

	@Test
	void testDuranteLaResolucionLaManoEstaOcultaYElTableroSeVaActualizando() {
		vista.resolverSolo = false;
		prepararRondaConDosCartasEnfrentadas();
		jugarUnaRondaCompleta();

		assertTrue(partida.estaResolviendo());
		assertEquals(1, vista.resoluciones);
		assertFalse(vista.ultimoEstado().manoVisible());

		assertTrue(controlador.alSiguientePaso());   // mover
		assertTrue(controlador.alSiguientePaso());   // ataque del jugador 1
		assertEquals(3, tablero.getSlot(1, 2).getCard().getHealth());   // 5 de vida - 2 de daño
		assertFalse(vista.ultimoEstado().manoVisible());
	}

	@Test
	void testAlSiguientePasoDevuelveFalseSoloAlEjecutarElUltimoPaso() {
		vista.resolverSolo = false;
		jugarUnaRondaCompleta();                       // tablero vacío: solo mover y limpieza

		assertTrue(controlador.alSiguientePaso());     // mover
		assertFalse(controlador.alSiguientePaso());    // limpieza (último)
		assertEquals(2, vista.tiposDePaso.size());
		assertFalse(controlador.alSiguientePaso());    // ya no hay resolución
		assertEquals(2, vista.tiposDePaso.size());
	}

	@Test
	void testAlFinalizarResolucionAnunciaElSiguienteTurnoUnaSolaVez() {
		vista.resolverSolo = false;
		jugarUnaRondaCompleta();
		while (controlador.alSiguientePaso()) {
		}
		int relevosAntes = vista.relevos.size();

		controlador.alFinalizarResolucion();
		controlador.alFinalizarResolucion();

		assertEquals(relevosAntes + 1, vista.relevos.size());
		assertEquals(Jugador.JUGADOR_1, partida.getJugadorActual().getId());
	}

	@Test
	void testAlFinalizarResolucionSinResolucionTerminadaNoHaceNada() {
		int estadosAntes = vista.estados.size();

		controlador.alFinalizarResolucion();

		assertEquals(estadosAntes, vista.estados.size());
		assertTrue(vista.relevos.isEmpty());
	}

	@Test
	void testAlSiguientePasoSinResolucionEnCursoDevuelveFalse() {
		assertFalse(controlador.alSiguientePaso());

		assertTrue(vista.tiposDePaso.isEmpty());
	}

	@Test
	void testDuranteLaResolucionLasAccionesMuestranQueLaPartidaNoEstaActiva() {
		vista.resolverSolo = false;
		jugarUnaRondaCompleta();

		controlador.alRobarCarta();

		assertEquals("La partida no esta activa", vista.ultimoMensaje());
	}

	/* ------------------- Tests con Mockito (Vista, Partida y Jugador mockeados) -------------------
	 * - mock(Vista.class): simula la interacción con la Vista (se comprueba QUÉ le pide el controlador).
	 * - mock(Partida.class) y mock(Jugador.class): aíslan el Controlador del Modelo.
	 */
	@Nested
	class ConMockito {

		private Vista vistaMock;
		private Partida partidaMock;
		private Controlador controladorMock;

		@BeforeEach
		void prepararMocks() {
			vistaMock = mock(Vista.class);
			partidaMock = mock(Partida.class);
			controladorMock = new Controlador(vistaMock, partidaMock);
		}

		@Test
		void testElConstructorRegistraElControladorEnLaVista() {
			verify(vistaMock).setControlador(controladorMock);
		}

		@Test
		void testRobarCartaLlamaAlModeloYRefrescaLaVistaSinMensajeDeError() {
			controladorMock.alRobarCarta();

			verify(partidaMock).robarCarta();
			verify(vistaMock).mostrarMensaje("");
			verify(vistaMock).mostrar(any(EstadoVista.class));
		}

		@Test
		void testSiElModeloRompeUnaReglaLaVistaMuestraElMotivo() {
			when(partidaMock.robarCarta()).thenThrow(new IllegalStateException("Ya has robado"));

			controladorMock.alRobarCarta();

			verify(vistaMock).mostrarMensaje("Ya has robado");
			verify(vistaMock, never()).mostrarMensaje("");   // no se borra el mensaje de error
			verify(vistaMock).mostrar(any(EstadoVista.class));   // aun así se redibuja
		}

		@Test
		void testTerminarTurnoDelJugador2EmpiezaLaResolucionYNoAvisaDeRelevo() {
			when(partidaMock.estaResolviendo()).thenReturn(true);

			controladorMock.alTerminarTurno();

			verify(partidaMock).terminarTurnoPorPasos();
			verify(vistaMock).empezarResolucion();
			verify(vistaMock, never()).avisarCambioDeTurno(anyInt());
		}

		@Test
		void testTerminarTurnoDelJugador1OcultaLaManoAvisaDelRelevoYLaVuelveAMostrar() {
			Jugador siguiente = mock(Jugador.class);
			when(siguiente.getId()).thenReturn(Jugador.JUGADOR_2);
			when(partidaMock.getJugadorActual()).thenReturn(siguiente);
			when(partidaMock.estaResolviendo()).thenReturn(false);

			controladorMock.alTerminarTurno();

			ArgumentCaptor<EstadoVista> estados = ArgumentCaptor.forClass(EstadoVista.class);
			InOrder orden = inOrder(vistaMock);
			orden.verify(vistaMock).mostrar(estados.capture());
			orden.verify(vistaMock).avisarCambioDeTurno(Jugador.JUGADOR_2);
			orden.verify(vistaMock).mostrar(estados.capture());
			verify(vistaMock, never()).empezarResolucion();

			List<EstadoVista> capturados = estados.getAllValues();
			assertFalse(capturados.get(0).manoVisible());   // durante el aviso, mano oculta
			assertTrue(capturados.get(1).manoVisible());    // después, visible para el nuevo jugador
		}

		@Test
		void testSiNoHayResolucionEnCursoAlSiguientePasoNoTocaElModeloNiLaVista() {
			when(partidaMock.estaResolviendo()).thenReturn(false);

			assertFalse(controladorMock.alSiguientePaso());

			verify(partidaMock, never()).siguientePaso();
			verify(vistaMock, never()).mostrarPaso(any(EstadoVista.class));
		}

		@Test
		void testAlAcabarLaResolucionConGanadorSeAnunciaYSiNoQuierenRepetirNoSeReinicia() {
			when(partidaMock.estaResolviendo()).thenReturn(true, false);   // un paso y se acaba
			when(partidaMock.getGanador()).thenReturn(Jugador.JUGADOR_1);
			when(vistaMock.mostrarGanador(Jugador.JUGADOR_1)).thenReturn(false);

			assertFalse(controladorMock.alSiguientePaso());   // era el último paso
			controladorMock.alFinalizarResolucion();

			verify(vistaMock).mostrarPaso(any(EstadoVista.class));
			verify(vistaMock).mostrarGanador(Jugador.JUGADOR_1);
			verify(vistaMock, never()).pedirMazo(anyInt(), anyMap());
			verify(vistaMock, never()).avisarCambioDeTurno(anyInt());
		}

		@Test
		void testSiLosJugadoresQuierenOtraPartidaSeVuelvenAPedirLosMazos() {
			when(partidaMock.estaResolviendo()).thenReturn(true, false);
			when(partidaMock.getGanador()).thenReturn(Jugador.JUGADOR_2);
			when(vistaMock.mostrarGanador(Jugador.JUGADOR_2)).thenReturn(true);

			controladorMock.alSiguientePaso();
			controladorMock.alFinalizarResolucion();

			// la vista mock devuelve Optional.empty() al pedir mazo, así que iniciar() se corta ahí
			verify(vistaMock).pedirMazo(eq(Jugador.JUGADOR_1), anyMap());
			verify(vistaMock, never()).pedirMazo(eq(Jugador.JUGADOR_2), anyMap());
		}
	}
}