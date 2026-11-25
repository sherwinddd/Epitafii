package Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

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
		thorns.receiveDamage(2, 1, 1, tablero);
		assertEquals(card.getHealth(), 1);
		assertEquals(thorns.getHealth(), 3);
	}
	
	@Test 
	void testQuanCartaMorFaDanyIgualment(){
		Carta card = new Carta(2, 1, 2, "enemic");
		BoardSlot enemic = ponerSlot(2, 1, card);
		thorns.receiveDamage(5, 1, 1, tablero);
		assertEquals(card.getHealth(), 1);
		assertTrue(thorns.getHealth() < 0);
	}
	
}