package vista;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JToggleButton;

import codi.Jugador;
import codi.BoardSlot;
import codi.Carta;
import codi.Partida;
import codi.Tablero;
import controlador.Controlador;
import controlador.EstadoVista;

/** Pantalla de juego completa: información arriba, tablero en medio y botones y mano abajo. */
public class PanelJuego extends JPanel {

	private final PanelTablero tablero;
	private final PanelMano mano;
	private final PanelBalance balance = new PanelBalance();

	private final JLabel lblTurno = new JLabel(" ");
	private final JLabel lblEnergia = new JLabel(" ");
	private final JLabel lblMazo = new JLabel(" ");
	private final JLabel lblMensaje = new JLabel(" ");

	private final JButton btnRobarCarta = new JButton("Robar carta");
	private final JButton btnRobarSacrificio = new JButton("Robar sacrificio");
	private final JToggleButton btnSacrificio = new JToggleButton("Modo sacrificio");
	private final JButton btnTerminar = new JButton("Terminar turno");
	private final JButton btnSaltar = new JButton("Saltar animación");

	public PanelJuego(ImagenesCartas imagenes) {
		tablero = new PanelTablero(imagenes);
		mano = new PanelMano(imagenes);
		setLayout(new BorderLayout());
		setBackground(new Color(20, 20, 28));

		// arriba: turno, energía, mazo y balance
		JPanel arriba = new JPanel(new FlowLayout(FlowLayout.CENTER, 24, 6));
		arriba.setBackground(new Color(20, 20, 28));
		for (JLabel l : new JLabel[] { lblTurno, lblEnergia, lblMazo }) {
			l.setForeground(Color.WHITE);
			l.setFont(l.getFont().deriveFont(Font.BOLD, 15f));
			arriba.add(l);
		}
		arriba.add(balance);
		add(arriba, BorderLayout.NORTH);

		add(tablero, BorderLayout.CENTER);

		// abajo: botones, mensaje y mano
		JPanel botones = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 6));
		botones.setBackground(new Color(20, 20, 28));
		botones.add(btnRobarCarta);
		botones.add(btnRobarSacrificio);
		botones.add(btnSacrificio);
		botones.add(btnTerminar);
		botones.add(btnSaltar);
		btnSaltar.setEnabled(false);

		lblMensaje.setForeground(new Color(255, 120, 120));
		lblMensaje.setAlignmentX(CENTER_ALIGNMENT);
		lblMensaje.setBorder(BorderFactory.createEmptyBorder(2, 0, 4, 0));

		JPanel abajo = new JPanel();
		abajo.setLayout(new BoxLayout(abajo, BoxLayout.Y_AXIS));
		abajo.setBackground(new Color(20, 20, 28));
		abajo.add(botones);
		abajo.add(lblMensaje);
		abajo.add(mano);
		add(abajo, BorderLayout.SOUTH);
	}

	/** Conecta los botones y los clics de los paneles con el controlador. */
	public void setControlador(Controlador controlador) {
		tablero.setControlador(controlador);
		mano.setControlador(controlador);
		btnRobarCarta.addActionListener(e -> controlador.alRobarCarta());
		btnRobarSacrificio.addActionListener(e -> controlador.alRobarSacrificio());
		btnSacrificio.addActionListener(e -> controlador.alActivarModoSacrificio());
		btnTerminar.addActionListener(e -> controlador.alTerminarTurno());
	}

	public void mostrar(EstadoVista estado) {
		Partida partida = estado.partida();
		Jugador actual = partida.getJugadorActual();
		boolean activa = partida.getGanador() == 0 && estado.manoVisible();
		int numero = (actual.getId() == Jugador.JUGADOR_1) ? 1 : 2;

		lblTurno.setText("Turno: Jugador " + numero);
		lblTurno.setForeground(numero == 1 ? new Color(120, 160, 255) : new Color(255, 120, 120));
		lblEnergia.setText(estado.manoVisible() ? "Energía: " + actual.getEnergy() : " ");
		lblMazo.setText("Mazo: " + actual.getMazo().getCardDeck().size() + " cartas, "
				+ actual.getMazo().getSacrificeCards().size() + " sacrificios");
		balance.setBalance(partida.getTablero().getBalance());

		btnRobarCarta.setEnabled(activa && actual.puedeRobarCarta());
		btnRobarSacrificio.setEnabled(activa && actual.puedeRobarSacrificio());
		btnSacrificio.setEnabled(activa);
		btnSacrificio.setSelected(estado.modoSacrificio());
		btnTerminar.setEnabled(activa);

		tablero.actualizar(estado, false);
		mano.actualizar(estado);
	}

	/** Enseña el paso que acaba de ejecutar el tablero: lo resalta y lo cuenta con una frase. */
	public void mostrarPaso(EstadoVista estado) {
		mostrar(estado);
		tablero.actualizar(estado, true);
		lblMensaje.setForeground(new Color(255, 225, 120));
		lblMensaje.setText(describir(estado.partida().getTablero()));
	}

	static String describir(Tablero t) {
		switch (t.getUltimoPaso()) {
			case Tablero.PASO_MOVER:
				return "Las cartas avanzan hacia el centro.";
			case Tablero.PASO_ATAQUE:
				BoardSlot atacante = t.getUltimoAtacante();
				Carta carta = atacante.getCard();
				String texto = carta.getName().replace('_', ' ') + " (fila " + (atacante.getRow() + 1)
						+ ", columna " + (atacante.getCol() + 1) + ") ataca";
				int objetivos = t.getUltimosObjetivos().size();
				if (objetivos == 0)
					return texto + ": sin objetivos.";
				texto += ": " + carta.getDamage() + " de daño a " + objetivos
						+ (objetivos == 1 ? " casilla." : " casillas.");
				int variacion = t.getUltimaVariacionBalance();
				if (variacion != 0)
					texto += " Balance " + (variacion > 0 ? "+" : "") + variacion
							+ " (ahora " + (t.getBalance() > 0 ? "+" : "") + t.getBalance() + ").";
				return texto;
			default:
				return "Se retiran las cartas derrotadas.";
		}
	}

	/** Activa el botón de saltar solo mientras dura la resolución del tablero. */
	public void setResolviendo(boolean resolviendo) {
		btnSaltar.setEnabled(resolviendo);
	}

	public void setAlSaltar(Runnable accion) {
		btnSaltar.addActionListener(e -> accion.run());
	}

	public void mostrarMensaje(String mensaje) {
		lblMensaje.setForeground(new Color(255, 120, 120));
		lblMensaje.setText(mensaje == null || mensaje.isEmpty() ? " " : mensaje);
	}
}
