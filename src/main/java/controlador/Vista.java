package controlador;

import java.util.Map;
import java.util.Optional;

public interface Vista {

	void setControlador(Controlador controlador);

	Optional<Integer> pedirMazo(int jugador, Map<Integer, String> mazos);

	void mostrar(EstadoVista estado);

	void mostrarMensaje(String mensaje);

	void avisarCambioDeTurno(int jugador);

	void empezarResolucion();

	void mostrarPaso(EstadoVista estado);

	boolean mostrarGanador(int jugador);
}