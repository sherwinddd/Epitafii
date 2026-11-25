package Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

import org.junit.jupiter.api.BeforeEach;
import codi.*;
import org.junit.jupiter.api.Test;

class ShieldedTest {

	private Tablero tablero;
	private Shielded shielded;
	private static final int JUGADOR_1 = 1;
	private static final int JUGADOR_2 = -1;

	@BeforeEach
	void setUp() {
		tablero = mock(Tablero.class);
		shielded = new Shielded(4, 2, 2, "Shielded");
	}

	@Test
	void testConstructor() {
		assertEquals(shielded.getHealth(), 4);
		assertEquals(shielded.getDamage(), 2);
		assertEquals(shielded.getCost(), 2);
		assertEquals(shielded.getName(), "Shielded");
	}
	
	@Test
	void testShielded() {
		shielded.receiveDamage(1,3,1);
		assertEquals(4, shielded.getHealth());
		shielded.receiveDamage(1,3,1);
		assertEquals(3, shielded.getHealth());
		assertTrue(shielded.getHasBeenDamaged());
	}
	
	@Test
	void testShieldedCeroNoConsumeEscudo() {
		shielded.receiveDamage(0, 0, 0);
		shielded.receiveDamage(0, 0, 2);

		assertEquals(2, shielded.getHealth());
	}
	
	@Test
	void testShieldedRechazaDañoNegativo() {
		assertThrows(IllegalArgumentException.class, () -> shielded.receiveDamage(0, 0, -1));
	}

}
