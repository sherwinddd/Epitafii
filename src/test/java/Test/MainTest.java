package Test;

import codi.Main;
import java.io.*;
import java.util.Scanner;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

class MainTest {

	
	private static final String RUTA_CARTAS = "src/main/java/resources/cartas.csv";
	private static final String RUTA_MAZOS = "src/main/java/resources/mazos.csv";
	
	private ByteArrayOutputStream bufferSalida;
	private PrintStream salida;
	
	@BeforeEach
	void setUp() {
		bufferSalida = new ByteArrayOutputStream();
		salida = new PrintStream(bufferSalida, true, StandardCharsets.UTF_8);
	}
	
	//helpers
	
	private Scanner simularEntrada(String... lineas) {
		return new Scanner(String.join("\n", lineas) + "\n");
	}

	private String textoSalida() {
		return bufferSalida.toString(StandardCharsets.UTF_8);
	}

	

}
