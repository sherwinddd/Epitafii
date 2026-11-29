package Test;

import codi.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SniperTest {

	private Tablero tablero;
	private Sniper cartaSniper;
	private static final int JUGADOR_1 = 1;
	private static final int JUGADOR_2 = -1;

	@BeforeEach
	void setUp() {
		tablero = new Tablero();
		cartaSniper = new Sniper(4, 2, 2, "Sniper");
	}

	/* ---------------------------- Helpers ---------------------------- */

	private Carta enemigo() {
		return new Carta(3, 1, 1, "Enemigo");
	}

	@Test
	void testSniper() {
		assertEquals(4, cartaSniper.getHealth());
		assertEquals(2, cartaSniper.getDamage());
		assertEquals(2, cartaSniper.getCost());
		assertEquals("Sniper", cartaSniper.getName());
	}

	/* ----------------------- test getObjetivos ----------------------------- */

	@Test
	void testGetObjetivosSniperDevuelveUnaUnicaCasillaConfigurada() {
		cartaSniper.setObjetivo(3, 2, JUGADOR_1);
		List<BoardSlot> objetivos = cartaSniper.getObjetivos(0, 1, tablero, JUGADOR_1);

		assertEquals(1, objetivos.size());
		assertSame(tablero.getSlot(3, 2), objetivos.get(0));
	}

	@Test
	void testSniperPermiteCasillaVaciaYCasillaConCarta() {
		cartaSniper.setObjetivo(0, 1, JUGADOR_2);
		List<BoardSlot> vacio = cartaSniper.getObjetivos(2, 2, tablero, JUGADOR_2);
		assertEquals(1, vacio.size());
		assertSame(tablero.getSlot(0, 1), vacio.get(0));

		tablero.placeCard(1, 1, enemigo());
		cartaSniper.setObjetivo(1, 1, JUGADOR_2);
		List<BoardSlot> ocupado = cartaSniper.getObjetivos(2, 2, tablero, JUGADOR_2);
		assertEquals(1, ocupado.size());
		assertSame(tablero.getSlot(1, 1), ocupado.get(0));
	}

	@Test
	void testSniperSinObjetivoNoAtaca() {
		List<BoardSlot> objetivos = cartaSniper.getObjetivos(0, 1, tablero, JUGADOR_1);
		assertTrue(objetivos.isEmpty());
	}

	@Test
	void testSniperNoAtacaDesdeColumnaInicial() {
		cartaSniper.setObjetivo(0, 2, JUGADOR_1);
		assertTrue(cartaSniper.getObjetivos(0, 0, tablero, JUGADOR_1).isEmpty());

		cartaSniper.setObjetivo(3, 1, JUGADOR_2);
		assertTrue(cartaSniper.getObjetivos(3, 3, tablero, JUGADOR_2).isEmpty());
	}

	@ParameterizedTest
	@ValueSource(ints = { 0, 2, -2, 100 })
	void testGetObjetivosRechazaJugadoresInvalidos(int jugador) {
		assertThrows(IllegalArgumentException.class,
				() -> cartaSniper.getObjetivos(0, 1, tablero, jugador));
	}

	@ParameterizedTest
	@CsvSource({ "1,0", "1,2", "1,3", "-1,0", "-1,1", "-1,3" })
	void testSniperNoAtacaDesdeCualquierColumnaQueNoSeaLaSuya(int jugador, int col) {
		assertTrue(cartaSniper.getObjetivos(0, col, tablero, jugador).isEmpty());
	}

	@ParameterizedTest
	@CsvSource({
			"1, 1, 3, 2",
			"-1, 2, 1, 1"
	})
	void testSniperDevuelveSoloLaCasillaElegidaEnSuLineaDeAtaque(
			int jugador, int colAtaque, int filaObj, int colObj) {
		cartaSniper.setObjetivo(filaObj, colObj, jugador);

		List<BoardSlot> objetivos = cartaSniper.getObjetivos(2, colAtaque, tablero, jugador);

		assertEquals(1, objetivos.size());
		assertSame(tablero.getSlot(filaObj, colObj), objetivos.get(0));
	}

	@Test
	void testSetObjetivoFueraDeLineaDeAtaqueLanzaExcepcion() {
		assertThrows(IllegalArgumentException.class,
				() -> cartaSniper.setObjetivo(1, 1, JUGADOR_1));
		assertThrows(IllegalArgumentException.class,
				() -> cartaSniper.setObjetivo(1, 2, JUGADOR_2));
	}
}