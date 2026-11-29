package codi;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Jugador {

	public static final int JUGADOR_1 = 1;
	public static final int JUGADOR_2 = -1;

	public static final int NORMALES_INICIALES = 3;
	public static final int SACRIFICIOS_INICIALES = 1;
	public static final int ENERGIA_POR_SACRIFICIO = 1;              
	
	private final int id;                 // JUGADOR_1 o JUGADOR_2 (también es su dirección de ataque)
	private final Mazo mazoJugador;
	private final List<Carta> hand = new ArrayList<>();
	private int energy;
	private boolean haRobado;             // solo se puede robar una carta por turno
	private boolean manoRepartida;
	
	/** INVARIANTE DE CLASE: id ∈ {1,-1}, mazo ≠ null, energía ≥ 0, mano sin null ni repetidas. */
	private boolean invariante() {
	    return (id == JUGADOR_1 || id == JUGADOR_2)
	            && mazoJugador != null
	            && energy >= 0
	            && !hand.contains(null)
	            && hand.stream().distinct().count() == hand.size();
	}

	public Jugador(int id, Mazo mazo) {
		if (id != JUGADOR_1 && id != JUGADOR_2)
			throw new IllegalArgumentException("El id de jugador debe ser 1 o -1");
		if (mazo == null)
			throw new IllegalArgumentException("El jugador necesita un mazo");
		this.id = id;
		this.mazoJugador = mazo;
		this.energy = 0;
		
		assert invariante();
	}

	public int getId() { return id; }
	public int getEnergy() { return energy; }
	public Mazo getMazo() { return mazoJugador; }
	/** Vista de solo lectura: la mano solo se modifica a través de los métodos de Jugador. */
	public List<Carta> getMano() { return Collections.unmodifiableList(hand); }
	public boolean haRobadoEsteTurno() { return haRobado; }

	/** Columna de atrás: 0 para el jugador 1, 3 para el jugador 2. */
	public int getColumnaInicial() {
		return (id == JUGADOR_1) ? 0 : Tablero.COLS - 1;
	}

	/** Baraja y reparte 3 cartas normales y 1 de sacrificio. Solo puede hacerse una vez. */
	public void repartirManoInicial() {
		if (manoRepartida)
			throw new IllegalStateException("La mano inicial ya fue repartida");
		if (mazoJugador.getCardDeck().size() < NORMALES_INICIALES
				|| mazoJugador.getSacrificeCards().size() < SACRIFICIOS_INICIALES)
			throw new IllegalStateException("El mazo no tiene cartas suficientes para la mano inicial");
		
		int manoAntes = hand.size();
		
		mazoJugador.barajarCartas();
		for (int i = 0; i < NORMALES_INICIALES; i++)
			hand.add(mazoJugador.robarCarta());
		for (int i = 0; i < SACRIFICIOS_INICIALES; i++)
			hand.add(mazoJugador.robarSacrificio());
		manoRepartida = true;
		
		assert hand.size() == manoAntes + NORMALES_INICIALES + SACRIFICIOS_INICIALES && invariante();
		
		
	}

	// ---------- Robar (una sola vez por turno) ----------

	public boolean puedeRobarCarta() {
		return !haRobado && !mazoJugador.getCardDeck().isEmpty();
	}

	public boolean puedeRobarSacrificio() {
		return !haRobado && !mazoJugador.getSacrificeCards().isEmpty();
	}

	public Carta robarCarta() {
		if (haRobado)
			throw new IllegalStateException("Ya has robado una carta este turno");
		if (mazoJugador.getCardDeck().isEmpty())
			throw new IllegalStateException("No quedan cartas normales en el mazo");
		return incorporarAMano(mazoJugador.robarCarta());
	}

	public Carta robarSacrificio() {
		if (haRobado)
			throw new IllegalStateException("Ya has robado una carta este turno");
		if (mazoJugador.getSacrificeCards().isEmpty())
			throw new IllegalStateException("No quedan cartas de sacrificio en el mazo");
		return incorporarAMano(mazoJugador.robarSacrificio());
	}

	private Carta incorporarAMano(Carta carta) {
	    int manoAntes = hand.size();
	    hand.add(carta);
	    haRobado = true;
	    assert hand.size() == manoAntes + 1 && haRobado && invariante();
	    return carta;
	}

	public boolean sinCartasQueRobar() {
		return mazoJugador.getCardDeck().isEmpty() && mazoJugador.getSacrificeCards().isEmpty();
	}

	private void comprobarHaRobado() {
		if (!haRobado && !sinCartasQueRobar())
			throw new IllegalStateException("Debes robar una carta antes de jugar");
	}

	/** Sacrifica una carta propia que ya está en el tablero a cambio de energía. */
	public void sacrificarDelTablero(int fila, int col, Tablero tablero) {
		comprobarHaRobado();
		if (fila < 0 || fila >= Tablero.ROWS || col < 0 || col >= Tablero.COLS)
			throw new IllegalArgumentException("Casilla fuera del tablero");
		if (!esColumnaPropia(col))
			throw new IllegalArgumentException("Solo puedes sacrificar tus propias cartas");

		BoardSlot slot = tablero.getSlot(fila, col);
		if (slot.isEmpty())
			throw new IllegalStateException("No hay ninguna carta en esa casilla");

		int energiaAntes = energy;
		
		slot.removeCard();
		energy += ENERGIA_POR_SACRIFICIO;
		
		assert energy == energiaAntes + ENERGIA_POR_SACRIFICIO && slot.isEmpty() && invariante();
	}

	/** J1 es dueño de las columnas 0 y 1, J2 de la 2 y la 3 (igual que en Tablero.calcularDaño). */
	private boolean esColumnaPropia(int col) {
		return (id == JUGADOR_1) ? col <= 1 : col >= 2;
	}

	public boolean puedeJugar(Carta carta) {
		return carta != null && hand.contains(carta) && carta.getCost() <= energy
				&& (haRobado || sinCartasQueRobar());
	}

	/**
	 * Coloca una carta de la mano en la columna de atrás del jugador (la fila la elige él).
	 * Se valida TODO antes de modificar nada, así un intento fallido no deja estado a medias.
	 */
	public void jugarCarta(Carta carta, int fila, Tablero tablero) {
		comprobarHaRobado();
		if (!hand.contains(carta))
			throw new IllegalArgumentException("Esa carta no está en tu mano");
		if (carta.getCost() > energy)
			throw new IllegalStateException("Energía insuficiente: coste " + carta.getCost()
					+ ", tienes " + energy);
		if (fila < 0 || fila >= Tablero.ROWS)
			throw new IllegalArgumentException("Fila fuera del tablero");
		if (!tablero.getSlot(fila, getColumnaInicial()).isEmpty())
			throw new IllegalStateException("Esa casilla ya está ocupada");

		int energiaAntes = energy;
		int manoAntes = hand.size();
		tablero.placeCard(fila, getColumnaInicial(), carta);
		hand.remove(carta);
		energy -= carta.getCost();
		assert energy == energiaAntes - carta.getCost()
		        && hand.size() == manoAntes - 1
		        && tablero.getSlot(fila, getColumnaInicial()).getCard() == carta
		        && invariante();
	}

	// ---------- Turno ----------

	/** Al terminar el turno la energía sobrante se pierde y se puede volver a robar. */
	public void terminarTurno() {
		energy = 0;                   
		haRobado = false;
		assert energy == 0 && !haRobado && invariante();
	}
}
