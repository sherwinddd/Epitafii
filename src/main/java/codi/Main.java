package codi;

import java.io.*;
import java.nio.file.*;
import java.util.*;

public class Main {
    
	
	public static String describir(Carta carta) {
        return carta.getName() + " (vida " + carta.getHealth() + ", ataque " + carta.getDamage() + ", coste " + carta.getCost() + ")";
    }
	
	public static int leer(Scanner entrada, PrintStream salida, String mensaje) {
        while (true) {
            salida.println(mensaje);
            String linea = entrada.nextLine();
            try { return Integer.parseInt(linea.trim()); }
            catch (NumberFormatException e) { salida.println("Introduce un numero entero"); }
        }
    }
	
	public static Jugador elegirJugador(int id, Scanner entrada, PrintStream salida, String ruta, CardFactory factory) throws IOException {
        while (true) {
            try {
                int mazo = leer(entrada, salida, "Mazo del jugador " + (id == 1 ? 1 : 2) + ":");
                Mazo elegido = Mazo.cargarDesdeCsv(ruta, mazo, factory);
                if (elegido.getCardDeck().size() < 3 || elegido.getSacrificeCards().isEmpty())
                    throw new IllegalArgumentException("Mazo insuficiente para repartir");
                return new Jugador(id, elegido);
            } catch (IllegalArgumentException e) { salida.println(e.getMessage()); }
        }
    }
	
	
}