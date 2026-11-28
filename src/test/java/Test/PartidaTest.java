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
        
        p.iniciar();
        assertEquals(1, uno.repartos); assertEquals(1, dos.repartos);
        assertThrows(IllegalStateException.class, p::iniciar);
        assertThrows(IllegalStateException.class, p::terminarTurno);
        assertSame(uno, p.getJugadorActual());
        
        p.robarCarta();
        Carta carta = new Carta(1, 1, 0, "Prueba");
        p.jugarCarta(carta, 2);
        assertSame(carta, uno.jugada); assertEquals(2, uno.fila);
        assertSame(tablero, uno.tableroRecibido);
        
        p.sacrificar(1, 0); assertEquals(1, uno.fila); assertEquals(0, uno.columna);
        p.terminarTurno();
        assertSame(dos, p.getJugadorActual()); assertEquals(1, uno.finales);
        
        p.robarSacrificio(); assertEquals(1, dos.sacrificios);
        p.terminarTurno();
        verify(tablero).efectuarTurno(); assertSame(uno, p.getJugadorActual());
        assertEquals(0, p.getGanador());
        
        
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
