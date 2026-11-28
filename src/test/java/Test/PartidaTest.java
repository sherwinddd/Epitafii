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
	
	//comprova que quan la partida ha acabat, no es permeten fer mes accions, es comprova que el guanyador es l'esperat i
	// si s'intenta fer qualsevol accio, es llença una illegalstateexception
	@Test 
	void victoriaBloqueaAcciones() {
        int[] ganadores = {1, -1};
        for (int i = 0; i < ganadores.length; i++) {
            int ganador = ganadores[i];
            MockJugador uno = new MockJugador(1), dos = new MockJugador(-1);
            uno.agotado = dos.agotado = true;
            Tablero tablero = mock(Tablero.class);
            when(tablero.efectuarTurno()).thenReturn(ganador);
            Partida p = new Partida(uno, dos, tablero);
            p.iniciar(); p.terminarTurno(); p.terminarTurno();
            assertEquals(ganador, p.getGanador());
            assertThrows(IllegalStateException.class, p::terminarTurno);
            assertThrows(IllegalStateException.class, p::robarCarta);
            assertThrows(IllegalStateException.class, p::robarSacrificio);
            assertThrows(IllegalStateException.class, () -> p.jugarCarta(null, 0));
            assertThrows(IllegalStateException.class, () -> p.sacrificar(0, 0));
        }
    }

}
