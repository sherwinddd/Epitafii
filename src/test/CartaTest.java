package Test;

import codi.*;
import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;

import org.junit.jupiter.api.Test;

import CodiDesenvolupat.BoardSlot;
import CodiDesenvolupat.Carta;
import CodiDesenvolupat.Tablero;

class CartaTest {
	
	private Tablero tauler;

	@BeforeEach
	void setUp() {
		tauler = new Tablero();
	}
	
	@Test
	void testgetObjetivos() {
		
			Carta carta = new Carta(2,3,2,"Pato");
			BoardSlot piezaAProbar = new BoardSlot(1,3);
			piezaAProbar.placeCard(carta);
			List<BoardSlot> Slots = new ArrayList<>();
			tauler.setSlot(1,3,piezaAProbar);
			
			/* primer test: hi ha una carta al davant*/
		
			Slots = carta.getObjetivos(1, 2, tauler);
			
			assertEquals(1, Slots.size());
			assertEquals(1, Slots.get(0).getRow());
			assertEquals(3, Slots.get(0).getCol());
			
	}

}
