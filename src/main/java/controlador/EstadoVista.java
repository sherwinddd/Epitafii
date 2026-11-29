package controlador;

import codi.Carta;
import codi.Partida;

public record EstadoVista(Partida partida, Carta seleccion, boolean modoSacrificio, boolean manoVisible) {
}