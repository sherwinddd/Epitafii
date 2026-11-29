package controlador;

import java.io.IOException;
import java.util.Map;
import java.util.Optional;

import codi.CardFactory;
import codi.Carta;
import codi.Jugador;
import codi.Mazo;
import codi.Partida;
import codi.Tablero;

/**
 * CONTROLADOR: traduce las acciones del usuario (que le avisa la vista) en llamadas al modelo
 * (Partida) y vuelve a pedir a la vista que se redibuje. También guarda el estado de la
 * interacción: qué carta de la mano está seleccionada y si el modo sacrificio está activo.
 */
public class Controlador {

	public static final String RUTA_CARTAS = "src/main/java/resources/cartas.csv";
	public static final String RUTA_MAZOS = "src/main/java/resources/mazos.csv";

	private final Vista vista;
	private final String rutaCartas;
	private final String rutaMazos;
	
	//especificamente para sniper
	private boolean seleccionandoObjetivo;
	private int objetivoFila = -1;
	private int objetivoCol = -1;

	private Partida partida;
	private Carta seleccion;
	private boolean modoSacrificio;
	private boolean cierrePendiente;   // true entre el último paso de la resolución y alFinalizarResolucion()

	public Controlador(Vista vista) {
		this(vista, RUTA_CARTAS, RUTA_MAZOS);
	}

	public Controlador(Vista vista, String rutaCartas, String rutaMazos) {
		this.vista = vista;
		this.rutaCartas = rutaCartas;
		this.rutaMazos = rutaMazos;
		vista.setControlador(this);
	}

	/** Para pruebas: arranca desde una partida ya creada e iniciada. */
	public Controlador(Vista vista, Partida partidaIniciada) {
		this(vista);
		this.partida = partidaIniciada;
	}

	public Partida getPartida() { return partida; }
	public Carta getSeleccion() { return seleccion; }
	public boolean isModoSacrificio() { return modoSacrificio; }

	/* ------------------------------ Inicio de partida ------------------------------ */

	/** Cada jugador elige un mazo y empieza la partida. */
	public void iniciar() {
		try {
			CardFactory factory = new CardFactory();
			factory.loadCatalog(rutaCartas);
			Map<Integer, String> mazos = Mazo.listarMazos(rutaMazos);

			Optional<Integer> eleccion1 = vista.pedirMazo(Jugador.JUGADOR_1, mazos);
			if (eleccion1.isEmpty()) return;
			Optional<Integer> eleccion2 = vista.pedirMazo(Jugador.JUGADOR_2, mazos);
			if (eleccion2.isEmpty()) return;

			Jugador uno = new Jugador(Jugador.JUGADOR_1, Mazo.cargarDesdeCsv(rutaMazos, eleccion1.get(), factory));
			Jugador dos = new Jugador(Jugador.JUGADOR_2, Mazo.cargarDesdeCsv(rutaMazos, eleccion2.get(), factory));
			partida = new Partida(uno, dos, new Tablero());
			partida.iniciar();
			empezarTurno();
		} catch (IOException | IllegalArgumentException | IllegalStateException e) {
			vista.mostrarMensaje("No se ha podido iniciar la partida: " + e.getMessage());
		}
	}

	/* ------------------------- Acciones que llegan desde la vista ------------------------- */

	public void alRobarCarta() {
		ejecutar(() -> partida.robarCarta());
	}

	public void alRobarSacrificio() {
		ejecutar(() -> partida.robarSacrificio());
	}

	/** Clic en una carta de la mano: la selecciona, o la deselecciona si ya lo estaba. */
	public void alSeleccionarCarta(Carta carta) {
	    if (partida == null) return;
	    if (seleccion == carta) {
	        limpiarSeleccion();
	    } else {
	        seleccion = carta;
	        modoSacrificio = false;
	        seleccionandoObjetivo = (carta instanceof codi.Sniper);
	        objetivoFila = -1;
	        objetivoCol = -1;
	    }
	    refrescar();
	}

	public void alActivarModoSacrificio() {
		if (partida == null) return;
		limpiarSeleccion();
		modoSacrificio = !modoSacrificio;
		seleccion = null;
		refrescar();
	}

	/** Clic en una casilla del tablero: coloca la carta seleccionada o sacrifica, según el modo. */
	/** Clic en una casilla del tablero: fija objetivo de Sniper, coloca la carta o sacrifica, según el modo. */
	public void alPulsarCasilla(int fila, int col) {
		if (partida == null) return;

		if (seleccion != null && seleccionandoObjetivo) {
			int jugadorActual = partida.getJugadorActual().getId();
			if (seleccion instanceof codi.Sniper sniper && !sniper.esObjetivoValido(fila, col, jugadorActual)) {
				vista.mostrarMensaje("Solo puedes seleccionar una casilla de la línea de ataque (columna "
						+ (codi.Sniper.getColumnaObjetivo(jugadorActual) + 1) + ")");
				return;
			}
			objetivoFila = fila;
			objetivoCol = col;
			seleccionandoObjetivo = false;
			vista.mostrarMensaje("Objetivo fijado en (" + (fila + 1) + ", " + (col + 1)
					+ "). Ahora elige tu casilla de retaguardia para colocar la carta.");
			refrescar();
			return;
		}

		if (seleccion != null) {
			if (col != partida.getJugadorActual().getColumnaInicial()) {
				vista.mostrarMensaje("Las cartas se colocan en tu columna de atrás");
				return;
			}
			Carta carta = seleccion;
			int fObj = objetivoFila;
			int cObj = objetivoCol;
			int jugadorActual = partida.getJugadorActual().getId();
			ejecutar(() -> {
				if (carta instanceof codi.Sniper sniper && fObj >= 0 && cObj >= 0) {
					sniper.setObjetivo(fObj, cObj, jugadorActual);
				}
				partida.jugarCarta(carta, fila);
			});
		} else if (modoSacrificio) {
			ejecutar(() -> partida.sacrificar(fila, col));
		} else {
			vista.mostrarMensaje("Selecciona una carta de tu mano o activa el modo sacrificio");
		}
	}

	public void alTerminarTurno() {
		limpiarSeleccion();
		if (partida == null) return;
		try {
			partida.terminarTurnoPorPasos();
		} catch (IllegalStateException e) {
			vista.mostrarMensaje(e.getMessage());
			return;
		}
		vista.mostrarMensaje("");
		if (partida.estaResolviendo()) {
			// acabó el turno del jugador 2: el tablero se resuelve paso a paso, con la mano oculta
			seleccion = null;
			modoSacrificio = false;
			vista.mostrar(estado(false));
			vista.empezarResolucion();
		} else {
			empezarTurno();
		}
	}

	/** La vista pide el siguiente paso de la resolución. Devuelve true si todavía quedan más pasos. */
	public boolean alSiguientePaso() {
		if (partida == null || !partida.estaResolviendo()) return false;
		partida.siguientePaso();
		vista.mostrarPaso(estado(false));
		cierrePendiente = !partida.estaResolviendo();
		return !cierrePendiente;
	}

	/** La vista avisa de que ya ha enseñado el último paso: se anuncia al ganador o empieza el siguiente turno. */
	public void alFinalizarResolucion() {
		if (partida == null || !cierrePendiente) return;
		cierrePendiente = false;
		if (partida.getGanador() != 0) {
			vista.mostrar(estado(false));
			if (vista.mostrarGanador(partida.getGanador()))
				iniciar();
		} else {
			empezarTurno();
		}
	}

	/* ---------------------------------- Auxiliares ---------------------------------- */

	/** Oculta la mano, avisa del relevo y vuelve a mostrarla para el jugador que empieza. */
	private void empezarTurno() {
		limpiarSeleccion();
		seleccion = null;
		modoSacrificio = false;
		vista.mostrarMensaje("");
		vista.mostrar(estado(false));
		vista.avisarCambioDeTurno(partida.getJugadorActual().getId());
		vista.mostrar(estado(true));
	}

	/** Ejecuta una acción del modelo; si rompe una regla, la vista muestra el motivo. */
	private void ejecutar(Runnable accion) {
		if (partida == null) return;
		try {
			accion.run();
			seleccion = null;
			modoSacrificio = false;
			vista.mostrarMensaje("");
		} catch (IllegalStateException | IllegalArgumentException e) {
			vista.mostrarMensaje(e.getMessage());
		}
		refrescar();
	}

	private void refrescar() {
		vista.mostrar(estado(true));
	}

	private EstadoVista estado(boolean manoVisible) {
		return new EstadoVista(partida, seleccion, modoSacrificio, seleccionandoObjetivo, manoVisible);
	}
	
	private void limpiarSeleccion() {seleccion = null; seleccionandoObjetivo = false; objetivoFila = -1; objetivoCol = -1; }
}
