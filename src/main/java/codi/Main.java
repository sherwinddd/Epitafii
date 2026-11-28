package codi;

import java.io.*;
import java.nio.file.*;
import java.util.*;

public class Main {
    public static void main(String[] args);

    private static Jugador elegirJugador(int id, Scanner entrada, PrintStream salida, String ruta, CardFactory factory) throws IOException;
    private static int leer(Scanner entrada, PrintStream salida, String mensaje);
    private static String describir(Carta carta):
    private static void mostrar(Partida partida, PrintStream salida);
}