package vista;

import javax.swing.SwingUtilities;

import controlador.Controlador;

/** Punto de entrada de la versión gráfica (la de terminal es codi.Main): monta vista y controlador y arranca la partida. */
public class MainGrafico {

	public static final String CARPETA_IMAGENES = "src/main/java/resources/cartas";

	public static void main(String[] args) {
		SwingUtilities.invokeLater(() -> {
			VentanaJuego ventana = new VentanaJuego(CARPETA_IMAGENES);
			Controlador controlador = new Controlador(ventana);
			ventana.mostrarVentana();
			controlador.iniciar();
		});
	}
}
