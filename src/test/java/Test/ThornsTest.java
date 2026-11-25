package Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

import org.junit.jupiter.api.BeforeEach;
import codi.*;
import org.junit.jupiter.api.Test;

class ThornsTest {

	private Tablero tablero;
	private Thorns thorns;
	private static final int JUGADOR_1 = 1;
	private static final int JUGADOR_2 = -1;

	@BeforeEach
	void setUp() {
		tablero = mock(Tablero.class);
		thorns = new Thorns(4, 2, 2, "Thorns");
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
	void testGetDamage() { //aquesta funcio ha de 
		
	}
	
}