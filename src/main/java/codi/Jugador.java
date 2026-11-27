package codi;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;


public class Jugador {

	public static final int JUGADOR_1 = 1;
	public static final int JUGADOR_2 = -1;

	public static final int NORMALES_INICIALES = 3;
	public static final int SACRIFICIOS_INICIALES = 1;

	private final int id;                 // JUGADOR_1 o JUGADOR_2 (también es su dirección de ataque)
	private final Mazo mazoJugador;
	private final List<Carta> hand = new ArrayList<>();
	private int energy;
	private boolean haRobado;             
	private boolean manoRepartida;

	public Jugador(int id, Mazo mazo) {
		if (id != JUGADOR_1 && id != JUGADOR_2)
			throw new IllegalArgumentException("El id de jugador debe ser 1 o -1");
		if (mazo == null)
			throw new IllegalArgumentException("El jugador necesita un mazo");
		this.id = id;
		this.mazoJugador = mazo;
		this.energy = 0;
	}

	public int getId() { return id; }
	public int getEnergy() { return energy; }
	public Mazo getMazo() { return mazoJugador; }
	/** Vista de solo lectura: la mano solo se modifica a través de los métodos de Jugador. */
	public List<Carta> getMano() { return Collections.unmodifiableList(hand); }
	public boolean haRobadoEsteTurno() { return haRobado; }          // NUEVO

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

		mazoJugador.barajarCartas();
		for (int i = 0; i < NORMALES_INICIALES; i++)
			hand.add(mazoJugador.robarCarta());
		for (int i = 0; i < SACRIFICIOS_INICIALES; i++)
			hand.add(mazoJugador.robarSacrificio());
		manoRepartida = true;
	}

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

	/** REFACTOR: lo que robarCarta y robarSacrificio repetían al final. */
	private Carta incorporarAMano(Carta carta) {
		hand.add(carta);
		haRobado = true;
		return carta;
	}

	public void terminarTurno() {
		haRobado = false;
	}
}
