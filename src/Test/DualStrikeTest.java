package Test;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import codi.BoardSlot;
import codi.Carta;
import codi.DualStrike;
import codi.Tablero;

class DualStrikeTest {
	
	private Tablero tauler;
	
	@BeforeEach
	void setUp() {
		tauler = new Tablero();
	}
	
	@Test
	void testGetObjetivos() {
	    List<BoardSlot> slots = new ArrayList<>();
	    
	    Carta carta1 = new Carta(2, 3, 2, "Pato");
	    BoardSlot slot1 = new BoardSlot(1, 2);
	    slot1.placeCard(carta1);
	    
	    Carta carta2 = new Carta(2, 3, 2, "Gato");
	    BoardSlot slot2 = new BoardSlot(3, 2);
	    slot2.placeCard(carta2);
	    
	    tauler.setSlot(1, 2, slot1);
	    tauler.setSlot(3, 2, slot2);
	    
	    DualStrike cartaPrincipal = new DualStrike(2, 3, 2, "Papagallo");
	    BoardSlot slotPrincipal = new BoardSlot(2, 1);
	    slotPrincipal.placeCard(cartaPrincipal);
	    tauler.setSlot(2, 1, slotPrincipal);
	    
	    slots = cartaPrincipal.getObjetivos(2, 1, tauler);
	    
	    //confirmem si les cartes s'han posat correctament
	    assertEquals("Pato", tauler.getSlot(1,2).getCard().getName());
	    assertEquals("Gato", tauler.getSlot(3, 2).getCard().getName());
	    
	    //confirmem que la mida que hauria de tindre la llista es la correcta
	    assertEquals(2, slots.size());
	    
	    //fem el test individual per cadascuna de les cartes
	    
	    //carta pato. primer fila i despres columna
	    assertEquals(1, slots.get(0).getRow());
	    assertEquals(2, slots.get(0).getCol());
	    
	    //carta gato, primer fila i despres columna
	    assertEquals(3, slots.get(1).getRow());
	    assertEquals(2, slots.get(1).getCol());
	}
	
	@Test
	void testGetObjetivosEnBordeSuperior() {
	    Tablero tauler = new Tablero();
	    
	    DualStrike cartaPrincipal = new DualStrike(2, 3, 2, "Papagallo");
	    BoardSlot slotPrincipal = new BoardSlot(0, 1);
	    slotPrincipal.placeCard(cartaPrincipal);
	    tauler.setSlot(0, 1, slotPrincipal);
	    
	    List<BoardSlot> slots = cartaPrincipal.getObjetivos(0, 1, tauler);
	    
	    assertNotNull(slots);
	    assertTrue(slots.size() <= 1); 
	}
}