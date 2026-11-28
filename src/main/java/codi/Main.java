package codi;

import java.io.*;
import java.nio.file.*;
import java.util.*;

public class Main {
    //public static void main(String[] args);
    public static void ejecutar(Scanner entrada, PrintStream salida, String cartas, String mazos) throws IOException {
    	CardFactory factory = new CardFactory();
    	factory.loadCatalog(cartas);
    	
    	salida.println("MazosDisponibles:");
    	for (String linea : Files.readAllLines(Path.of(mazos)).stream().skip(1).toList()) {
             String[] campos = linea.split(",", 4);
             if (campos.length == 4) salida.println(campos[0] + ": " + campos[1]);
        }
    	Jugador uno = elegirJugador(1, entrada, salida, mazos, factory);
        Jugador dos = elegirJugador(-1, entrada, salida, mazos, factory);
    }
    //private static Jugador elegirJugador(int id, Scanner entrada, PrintStream salida, String ruta, CardFactory factory) throws IOException;
    //private static int leer(Scanner entrada, PrintStream salida, String mensaje);
    //private static String describir(Carta carta):
    //private static void mostrar(Partida partida, PrintStream salida);
}