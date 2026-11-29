package controlador;

import java.util.Map;
import java.util.Optional;

/**
 * Lo que el controlador necesita de cualquier vista. Así el controlador no depende de Swing
 * y se puede probar con una vista falsa.
 */
public interface Vista {

	/** Conecta la vista con el controlador al que avisará de las acciones del usuario. */
	void setControlador(Controlador controlador);

	/** Pide a un jugador (1 o -1) que elija un mazo. Optional vacío si cancela. */
	Optional<Integer> pedirMazo(int jugador, Map<Integer, String> mazos);

	/** Redibuja todo con el estado actual. */
	void mostrar(EstadoVista estado);

	/** Mensaje de error o aviso; cadena vacía para borrarlo. */
	void mostrarMensaje(String mensaje);

	/** Pantalla de relevo: se bloquea hasta que el siguiente jugador está listo. */
	void avisarCambioDeTurno(int jugador);

	/**
	 * Empieza la resolución del tablero paso a paso. La vista llama a controlador.alSiguientePaso()
	 * al ritmo que quiera mientras devuelva true y, cuando haya enseñado el último paso,
	 * a controlador.alFinalizarResolucion().
	 */
	void empezarResolucion();

	/** Enseña el paso que acaba de ejecutarse: el tablero guarda qué carta ha atacado, a qué casillas y cuánto ha cambiado el balance. */
	void mostrarPaso(EstadoVista estado);

	/** Anuncia al ganador. Devuelve true si quieren jugar otra partida. */
	boolean mostrarGanador(int jugador);
}
