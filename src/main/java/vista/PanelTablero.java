package vista;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.JPanel;

import codi.Carta;
import codi.Jugador;
import codi.BoardSlot;
import codi.Partida;
import codi.Tablero;
import controlador.Controlador;
import controlador.EstadoVista;

/** Dibuja el tablero 4x4 y avisa al controlador de la casilla pulsada. */
class PanelTablero extends JPanel {

	private static final int CABECERA = 26;
	private static final String[] TITULOS = { "Retaguardia J1", "Combate", "Combate", "Retaguardia J2" };
	private static final Color AZUL = new Color(70, 120, 255);
	private static final Color ROJO = new Color(235, 80, 80);

	private final ImagenesCartas imagenes;
	private Controlador controlador;
	private EstadoVista estado;
	private boolean mostrandoPaso;   // true mientras se enseña un paso de la resolución del tablero

	PanelTablero(ImagenesCartas imagenes) {
		this.imagenes = imagenes;
		setBackground(new Color(28, 28, 38));
		setPreferredSize(new Dimension(640, 520));
		addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				if (controlador == null || estado == null || !estado.manoVisible()) return;
				for (int fila = 0; fila < Tablero.ROWS; fila++)
					for (int col = 0; col < Tablero.COLS; col++)
						if (celda(fila, col).contains(e.getPoint()))
							controlador.alPulsarCasilla(fila, col);
			}
		});
	}

	void setControlador(Controlador controlador) {
		this.controlador = controlador;
	}

	void actualizar(EstadoVista estado, boolean mostrandoPaso) {
		this.estado = estado;
		this.mostrandoPaso = mostrandoPaso;
		repaint();
	}

	private Rectangle celda(int fila, int col) {
		int w = getWidth() / Tablero.COLS;
		int h = (getHeight() - CABECERA) / Tablero.ROWS;
		return new Rectangle(col * w, CABECERA + fila * h, w, h);
	}

	@Override
	protected void paintComponent(Graphics g0) {
		super.paintComponent(g0);
		Graphics2D g = (Graphics2D) g0;
		if (estado == null) return;
		Partida partida = estado.partida();
		Jugador actual = partida.getJugadorActual();
		boolean activa = partida.getGanador() == 0;

		// cabeceras de columna
		g.setColor(new Color(190, 190, 205));
		for (int col = 0; col < Tablero.COLS; col++) {
			Rectangle c = celda(0, col);
			DibujoCarta.textoCentrado(g, TITULOS[col], c.x, 0, c.width, CABECERA, 12f);
		}

		for (int fila = 0; fila < Tablero.ROWS; fila++) {
			for (int col = 0; col < Tablero.COLS; col++) {
				Rectangle c = celda(fila, col);
				Rectangle interior = new Rectangle(c.x + 6, c.y + 6, c.width - 12, c.height - 12);

				// fondo de la casilla: las retaguardias llevan el color de su jugador
				Color fondo = new Color(45, 45, 60);
				if (col == 0) fondo = new Color(40, 55, 100);
				if (col == Tablero.COLS - 1) fondo = new Color(100, 45, 50);
				g.setColor(fondo);
				g.fillRoundRect(interior.x, interior.y, interior.width, interior.height, 14, 14);

				Carta carta = partida.getTablero().getSlot(fila, col).getCard();
				if (carta != null) {
					// las cartas del jugador 1 se giran a la derecha y las del jugador 2 a la izquierda
					boolean deJugador1 = partida.getJugador(Jugador.JUGADOR_1).esColumnaPropia(col);
					DibujoCarta.dibujarEnTablero(g, carta, imagenes.get(carta.getName()), interior, deJugador1);
				}

				if (!activa || !estado.manoVisible()) continue;

				// casillas donde se puede colocar la carta seleccionada
				boolean destino = estado.seleccion() != null && carta == null
						&& col == actual.getColumnaInicial();
				// cartas propias que se pueden sacrificar
				boolean sacrificable = estado.modoSacrificio() && carta != null
						&& actual.esColumnaPropia(col);
				// casillas válidas como objetivo de Sniper
				boolean objetivoValido = estado.seleccionandoObjetivo()
						&& estado.seleccion() instanceof codi.Sniper sniper
						&& sniper.esObjetivoValido(fila, col, actual.getId());

				if (destino || sacrificable || objetivoValido) {
					g.setStroke(new BasicStroke(3f));
					if (objetivoValido) {
						g.setColor(new Color(255, 90, 90));
					} else {
						g.setColor(destino ? new Color(80, 220, 120) : new Color(255, 160, 40));
					}
					g.drawRoundRect(interior.x, interior.y, interior.width, interior.height, 14, 14);
				}
			}
		}
		dibujarPaso(g);
	}

	/** Resalta la carta que ataca (amarillo) y las casillas atacadas (rojo) con el daño que reciben. */
	private void dibujarPaso(Graphics2D g) {
		if (!mostrandoPaso) return;
		Tablero tablero = estado.partida().getTablero();
		BoardSlot atacante = tablero.getUltimoAtacante();
		if (tablero.getUltimoPaso() != Tablero.PASO_ATAQUE || atacante == null) return;
		int danio = atacante.getCard().getDamage();

		for (BoardSlot objetivo : tablero.getUltimosObjetivos()) {
			Rectangle c = celda(objetivo.getRow(), objetivo.getCol());
			Rectangle interior = new Rectangle(c.x + 6, c.y + 6, c.width - 12, c.height - 12);
			g.setStroke(new BasicStroke(4f));
			g.setColor(new Color(235, 70, 70));
			g.drawRoundRect(interior.x, interior.y, interior.width, interior.height, 14, 14);
			if (danio > 0)
				DibujoCarta.textoDestacado(g, "-" + danio, interior, new Color(255, 90, 90));
		}

		Rectangle c = celda(atacante.getRow(), atacante.getCol());
		g.setStroke(new BasicStroke(5f));
		g.setColor(new Color(255, 225, 70));
		g.drawRoundRect(c.x + 3, c.y + 3, c.width - 6, c.height - 6, 16, 16);
	}
}
