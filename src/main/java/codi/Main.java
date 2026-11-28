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
	
	public static void mostrar(Partida partida, PrintStream salida) {
        Jugador jugador = partida.getJugadorActual();
        salida.println("Jugador " + (jugador.getId() == 1 ? 1 : 2) + " | Energia: " + jugador.getEnergy() + " | Balance: " + partida.getTablero().getBalance());
        salida.println("Columnas 1-2: J1; columnas 3-4: J2");
        for (int fila = 0; fila < Tablero.ROWS; fila++) {
            salida.print("Fila " + (fila + 1) + ": ");
            for (int col = 0; col < Tablero.COLS; col++) {
                BoardSlot slot = partida.getTablero().getSlot(fila, col);
                salida.print("[" + (slot.isEmpty() ? "vacio" : describir(slot.getCard())) + "] ");
            }
            salida.println();
        }
        for (int i = 0; i < jugador.getMano().size(); i++) salida.println((i + 1) + ": " + describir(jugador.getMano().get(i)));
    }
	
	public static void ejecutar(Scanner entrada, PrintStream salida, String cartas, String mazos) {
        try {
            CardFactory factory = new CardFactory(); factory.loadCatalog(cartas);
            salida.println("Mazos disponibles:");
            for (String linea : Files.readAllLines(Path.of(mazos)).stream().skip(1).toList()) {
                String[] campos = linea.split(",", 4);
                if (campos.length == 4) salida.println(campos[0] + ": " + campos[1]);
            }
            Jugador uno = elegirJugador(1, entrada, salida, mazos, factory);
            Jugador dos = elegirJugador(-1, entrada, salida, mazos, factory);
            Partida partida = new Partida(uno, dos, new Tablero()); partida.iniciar();
            while (partida.getGanador() == 0) {
                mostrar(partida, salida);
                salida.println("1 Robar normal | 2 Robar sacrificio | 3 Jugar | 4 Sacrificar | 5 Terminar turno | 0 Salir");
                try {
                    switch (leer(entrada, salida, "Accion:")) {
                        case 0 -> { salida.println("Partida cerrada sin declarar ganador."); return; }
                        case 1 -> partida.robarCarta();
                        case 2 -> partida.robarSacrificio();
                        case 3 -> {
                            int indice = leer(entrada, salida, "Carta de la mano (desde 1):") - 1;
                            List<Carta> mano = partida.getJugadorActual().getMano();
                            if (indice < 0 || indice >= mano.size()) throw new IllegalArgumentException("Carta fuera de la mano");
                            partida.jugarCarta(mano.get(indice), leer(entrada, salida, "Fila (1-4):") - 1);
                        }
                        case 4 -> partida.sacrificar(leer(entrada, salida, "Fila (1-4):") - 1,
                                leer(entrada, salida, "Columna (1-4):") - 1);
                        case 5 -> partida.terminarTurno();
                        default -> salida.println("Accion desconocida");
                    }
                } catch (IllegalArgumentException | IllegalStateException e) { salida.println(e.getMessage()); }
            }
            salida.println("Ganador: jugador " + (partida.getGanador() == 1 ? 1 : 2));
        } catch (NoSuchElementException e) { salida.println("Entrada finalizada. Partida cerrada."); }
        catch (IOException | IllegalArgumentException | IllegalStateException e) { salida.println("No se pudo iniciar: " + e.getMessage()); }
    }
	
	
}