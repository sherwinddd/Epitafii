package Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

import org.junit.jupiter.api.BeforeEach;
import codi.*;
import org.junit.jupiter.api.Test;

class ShieldedTest {

	private Tablero tablero;
	private Evolving evolving;
	private static final int JUGADOR_1 = 1;
	private static final int JUGADOR_2 = -1;

	@BeforeEach
	void setUp() {
		tablero = mock(Tablero.class);
		evolving = new Evolving(4, 2, 2, "Evolving");
	}

	@Test
	void testShielded() {
		fail("Not yet implemented");
	}

}
