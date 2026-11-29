package controlador;

import codi.Carta;
import codi.Partida;

/**
 * Lo que la vista necesita saber para dibujarse. La vista solo debe LEER de partida;
 * todo cambio pasa por el Controlador.
 *
 * @param seleccion      carta de la mano elegida para jugar (puede ser null)
 * @param modoSacrificio true si el siguiente clic en una carta propia del tablero la sacrifica
 * @param manoVisible    false mientras se cambia de turno, para no enseñar la mano al otro jugador
 */
public record EstadoVista(Partida partida, Carta seleccion, boolean modoSacrificio, boolean seleccionandoObjetivo, boolean manoVisible) {
}
