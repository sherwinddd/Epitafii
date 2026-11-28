package Test;

import codi.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PartidaTest {

	@Test 
	void cicloYDelegacion() {
        MockJugador uno = new MockJugador(1), dos = new MockJugador(-1);
        Tablero tablero = mock(Tablero.class);
        Partida p = new Partida(uno, dos, tablero);
        assertThrows(IllegalStateException.class, p::terminarTurno);
        assertThrows(IllegalStateException.class, p::robarCarta);
	}
	@Test
	void testIniciar() {
		fail("Not yet implemented");
	}

	@Test
	void testGetJugadorActual() {
		fail("Not yet implemented");
	}

	@Test
	void testGetTablero() {
		fail("Not yet implemented");
	}

	@Test
	void testGetGanador() {
		fail("Not yet implemented");
	}

}
