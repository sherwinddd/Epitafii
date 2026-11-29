package vista;

import java.util.Map;
import java.util.Optional;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.Timer;

import codi.Jugador;
import controlador.Controlador;
import controlador.EstadoVista;
import controlador.Vista;

/** VISTA Swing: ventana principal y cuadros de diálogo. No contiene reglas del juego. */
public class VentanaJuego implements Vista {

	private final JFrame frame = new JFrame("Epitafii");
	private static final int RETARDO_PASO_MS = 500;

	private final PanelJuego panel;
	private Controlador controlador;
	private Timer temporizador;

	public VentanaJuego(String carpetaImagenes) {
		panel = new PanelJuego(new ImagenesCartas(carpetaImagenes));
		panel.setAlSaltar(this::saltarResolucion);
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		frame.setContentPane(panel);
		frame.setSize(1000, 840);
		frame.setLocationRelativeTo(null);
	}

	public void mostrarVentana() {
		frame.setVisible(true);
	}

	@Override
	public void setControlador(Controlador controlador) {
		this.controlador = controlador;
		panel.setControlador(controlador);
	}

	@Override
	public Optional<Integer> pedirMazo(int jugador, Map<Integer, String> mazos) {
		if (mazos.isEmpty()) {
			mostrarMensaje("No hay mazos disponibles");
			return Optional.empty();
		}
		String[] opciones = mazos.entrySet().stream()
				.map(e -> e.getKey() + " - " + e.getValue().replace('_', ' '))
				.toArray(String[]::new);
		Object elegido = JOptionPane.showInputDialog(frame,
				"Jugador " + numero(jugador) + ": elige tu mazo", "Selección de mazo",
				JOptionPane.QUESTION_MESSAGE, null, opciones, opciones[0]);
		if (elegido == null) return Optional.empty();
		return Optional.of(Integer.parseInt(((String) elegido).split(" - ")[0]));
	}

	@Override
	public void mostrar(EstadoVista estado) {
		panel.mostrar(estado);
	}

	@Override
	public void mostrarMensaje(String mensaje) {
		panel.mostrarMensaje(mensaje);
	}

	@Override
	public void empezarResolucion() {
		panel.setResolviendo(true);
		temporizador = new Timer(RETARDO_PASO_MS, e -> avanzarPaso());
		temporizador.start();
	}

	@Override
	public void mostrarPaso(EstadoVista estado) {
		panel.mostrarPaso(estado);
	}

	/** Cada tic enseña un paso; tras el último se hace una pausa para que se vea antes de seguir. */
	private void avanzarPaso() {
		if (!controlador.alSiguientePaso()) {
			temporizador.stop();
			temporizador = new Timer(RETARDO_PASO_MS, e -> terminarResolucion());
			temporizador.setRepeats(false);
			temporizador.start();
		}
	}

	private void saltarResolucion() {
		temporizador.stop();
		while (controlador.alSiguientePaso()) {
			// se ejecutan los pasos que quedan sin esperar
		}
		terminarResolucion();
	}

	private void terminarResolucion() {
		panel.setResolviendo(false);
		controlador.alFinalizarResolucion();
	}

	@Override
	public void avisarCambioDeTurno(int jugador) {
		JOptionPane.showMessageDialog(frame,
				"Turno del Jugador " + numero(jugador) + "\nPulsa Aceptar cuando el otro jugador no mire la pantalla.",
				"Cambio de turno", JOptionPane.INFORMATION_MESSAGE);
	}

	@Override
	public boolean mostrarGanador(int jugador) {
		int respuesta = JOptionPane.showConfirmDialog(frame,
				"¡Gana el Jugador " + numero(jugador) + "!\n¿Jugar otra partida?",
				"Fin de la partida", JOptionPane.YES_NO_OPTION);
		return respuesta == JOptionPane.YES_OPTION;
	}

	private static int numero(int jugador) {
		return jugador == Jugador.JUGADOR_1 ? 1 : 2;
	}
}
