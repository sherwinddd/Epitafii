package Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;


import org.junit.jupiter.api.BeforeEach;
import codi.*;
import org.junit.jupiter.api.Test;

class ThornsTest {

	private Tablero tablero;
	private Thorns thorns;

	@BeforeEach
	void setUp() {
		tablero = mock(Tablero.class);
		thorns = new Thorns(4, 2, 2, "Thorns");
		thorns.setTablero(tablero);
	}
	
	/* ----------- helper ----------------*/
	private BoardSlot ponerSlot(int fila, int col, Carta contenido) {
		BoardSlot slot = new BoardSlot(fila, col);
		if (contenido != null) {
			slot.placeCard(contenido);
		}
		when(tablero.getSlot(fila, col)).thenReturn(slot);
		return slot;
	}
	
	

	@Test
	void testConstructor() {
		assertEquals(thorns.getHealth(), 4);
		assertEquals(thorns.getDamage(), 2);
		assertEquals(thorns.getCost(), 2);
		assertEquals(thorns.getName(), "Thorns");
	}
	
	/* ---------------------- test damage ------------------*/
	
	@Test
	void testGetDamage() { //aquesta funcio ha de rebre dany i retornar 1 de dany a la carta que l'ha atacat
		Carta card = new Carta(2, 1, 2, "enemic");
		BoardSlot enemic = ponerSlot(2, 1, card);
		thorns.receiveDamage(2, 1, 1);
		assertEquals(card.getHealth(), 1);
		assertEquals(thorns.getHealth(), 3);
	}
	
	@Test 
	void testQuanCartaMorFaDanyIgualment(){
		Carta card = new Carta(2, 5, 2, "enemic");
		BoardSlot enemic = ponerSlot(2, 1, card);
		thorns.receiveDamage(2, 1, 5);
		assertEquals(1, card.getHealth());
		assertTrue(thorns.getHealth() < 0);
	}
	
	@Test
	void testCartaAmbDany0NoRetornaDany() {
		Carta card = new Carta(2, 0, 2, "enemic");
		BoardSlot enemic = ponerSlot(2, 1, card);
		thorns.receiveDamage(2, 1, 0);
		
		assertEquals(2, card.getHealth());
		assertEquals(4, thorns.getHealth());
	}
	
	@Test
	void testCartaAmbDanyNegatiuNoRetornaDany() {
		assertThrows(IllegalArgumentException.class, ()->{thorns.receiveDamage(2, 1, -1);});
	}
	
	@Test
	void testPassarPosInvalida() {
		assertThrows(IllegalArgumentException.class, ()->{thorns.receiveDamage(4, 1, 5);});
	}
	
	// Fronteras del tablero: las esquinas son posiciones válidas
		@ParameterizedTest
		@CsvSource({ "0,0", "0,3", "3,0", "3,3" })
		void testThornsAceptaCoordenadasEnLasEsquinas(int fila, int col) {
			Tablero real = new Tablero();
			thorns.setTablero(real);
			Carta atacante = new Carta(2, 1, 1, "Atacante");
			real.placeCard(fila, col, atacante);

			thorns.receiveDamage(fila, col, 1);

			assertEquals(1, atacante.getHealth());
			assertEquals(3, thorns.getHealth());
		}

		// Fronteras del tablero: -1 y 4 en cada eje
		@ParameterizedTest
		@CsvSource({ "-1,1", "4,1", "1,-1", "1,4" })
		void testThornsLanzaExcepcionConCoordenadasFueraDelTablero(int fila, int col) {
			assertThrows(IllegalArgumentException.class,
					() -> thorns.receiveDamage(fila, col, 1));

			assertEquals(4, thorns.getHealth());
		}

		// Partición: el atacante tiene escudo, así que el daño de vuelta solo gasta el escudo
		@Test
		void testThornsContraAtacanteConEscudoSoloGastaElEscudo() {
			Tablero real = new Tablero();
			Shielded atacante = new Shielded(3, 1, 1, "Escudero");
			thorns.setTablero(real);
			real.placeCard(1, 1, atacante);

			thorns.receiveDamage(1, 1, 1);

			assertEquals(3, atacante.getHealth());
			assertTrue(atacante.getHasBeenDamaged());
			assertEquals(3, thorns.getHealth());
		}
	
}