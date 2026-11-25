package Test;
import codi.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class SniperTest {
	
	private Tablero tablero;
	private Sniper cartaSniper;
	private static final int JUGADOR_1 = 1;
	private static final int JUGADOR_2 = -1;

	@BeforeEach
	void setUp() {
		tablero = mock(Tablero.class);
		cartaSniper = new Sniper(4, 2, 2, "Sniper");
	}

	@Test
	void testGetObjetivosSniperColumna() {
		fail("Not yet implemented");
	}

	@Test
	void testSniper() {
		assertEquals(cartaSniper.getHealth(), 4);
		assertEquals(cartaSniper.getDamage(), 2);
		assertEquals(cartaSniper.getCost(), 2);
		assertEquals(cartaSniper.getName(), "Sniper");
	}

}
