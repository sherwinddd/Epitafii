package Test;

import java.util.ArrayList;
import java.util.List;
import codi.Tablero;
import static org.junit.jupiter.api.Assertions.*;
import codi.Carta;
import codi.BoardSlot;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.*;



import org.junit.jupiter.api.Test;

class CartaTest {

	@Test
	void testgetObjetivos() {
		
			Carta carta = new Carta(2,3,2,"Pato");
			BoardSlot piezaAProbar = new BoardSlot(1,3);
			piezaAProbar.placeCard(carta);
			List<BoardSlot> Slots = new ArrayList<>();
			Tablero tauler = new Tablero();
			tauler.setSlot(1,3,piezaAProbar);
			
			/* primer test: hi ha una carta al davant*/
		
			Slots = carta.getObjetivos(1, 2, tauler);
			
			assertEquals(1, Slots.size());
			assertEquals(1, Slots.get(0).getRow());
			assertEquals(3, Slots.get(0).getCol());
			
			/*segon test: hi ha una carta en diagonal.*/
			
			Tablero tauler2 = new Tablero();
			List<BoardSlot> Slots2 = new ArrayList<>();
			Slots2 = carta.getObjetivos(2, 2, tauler2);
			
			assertTrue(Slots2.isEmpty());
	}

	@Test
	void testReceiveDamage() {
		fail("Not yet implemented");
	}

	@Test
	void testCarta() {
		fail("Not yet implemented");
	}

}

