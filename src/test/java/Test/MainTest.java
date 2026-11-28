package Test;

import codi.Main;
import java.io.*;
import java.util.Scanner;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MainTest {

	
	//funcio que es repeteix a tots els tests
	private String ejecutar(String entrada) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        Main.ejecutar(new Scanner(entrada), new PrintStream(bytes),
                "src/main/java/resources/cartas.csv", "src/main/java/resources/mazos.csv");
        return bytes.toString();
    }
	
	@Test void consolaRecuperaErroresYCambiaTurno() {
        String salida = ejecutar("texto\n999\n1\n1\n5\n2\n3\n999\n3\n4\n1\n4\n1\n1\n5\n0\n");
        assertTrue(salida.contains("Introduce un numero entero"));
	}

}
