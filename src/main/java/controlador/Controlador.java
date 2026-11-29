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

public class Controlador {

	public static final String RUTA_CARTAS = "src/main/java/resources/cartas.csv";
	public static final String RUTA_MAZOS = "src/main/java/resources/mazos.csv";

	private final Vista vista;
	private final String rutaCartas;
	private final String rutaMazos;

	private Partida partida;
	private Carta seleccion;

	public Controlador(Vista vista) {
		this(vista, RUTA_CARTAS, RUTA_MAZOS);
	}

	public Controlador(Vista vista, String rutaCartas, String rutaMazos) {
		this.vista = vista;
		this.rutaCartas = rutaCartas;
		this.rutaMazos = rutaMazos;
		vista.setControlador(this);
	}

	public Controlador(Vista vista, Partida partidaIniciada) {
		this(vista);
		this.partida = partidaIniciada;
	}

	public Partida getPartida() { return partida; }
	public Carta getSeleccion() { return seleccion; }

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

	public void alRobarCarta() {
		ejecutar(() -> partida.robarCarta());
	}

	public void alRobarSacrificio() {
		ejecutar(() -> partida.robarSacrificio());
	}

	public void alSeleccionarCarta(Carta carta) {
		if (partida == null) return;
		seleccion = (seleccion == carta) ? null : carta;
		refrescar();
	}

	public void alPulsarCasilla(int fila, int col) {
		if (partida == null) return;
		if (seleccion != null) {
			if (col != partida.getJugadorActual().getColumnaInicial()) {
				vista.mostrarMensaje("Las cartas se colocan en tu columna de atrás");
				return;
			}
			Carta carta = seleccion;
			ejecutar(() -> partida.jugarCarta(carta, fila));
		} else {
			vista.mostrarMensaje("Selecciona una carta de tu mano");
		}
	}

	public void alTerminarTurno() {
		if (partida == null) return;
		try {
			partida.terminarTurnoPorPasos();
		} catch (IllegalStateException e) {
			vista.mostrarMensaje(e.getMessage());
			return;
		}
		vista.mostrarMensaje("");
		empezarTurno();
	}

	private void empezarTurno() {
		seleccion = null;
		vista.mostrarMensaje("");
		vista.mostrar(estado(false));
		vista.avisarCambioDeTurno(partida.getJugadorActual().getId());
		vista.mostrar(estado(true));
	}

	private void ejecutar(Runnable accion) {
		if (partida == null) return;
		try {
			accion.run();
			seleccion = null;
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
		return new EstadoVista(partida, seleccion, manoVisible);
	}
}