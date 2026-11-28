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
	
	
	
	
}