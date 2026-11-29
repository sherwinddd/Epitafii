package vista;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

import javax.swing.JPanel;

import codi.Carta;
import codi.Jugador;
import controlador.Controlador;
import controlador.EstadoVista;

/** Dibuja la mano del jugador actual (o reversos mientras se cambia de turno). */
class PanelMano extends JPanel {

	private static final int MARGEN = 8;
	private static final int ANCHO_MAX = 130;

	private final ImagenesCartas imagenes;
	private Controlador controlador;
	private EstadoVista estado;

	PanelMano(ImagenesCartas imagenes) {
		this.imagenes = imagenes;
		setBackground(new Color(20, 20, 28));
		setPreferredSize(new Dimension(640, 215));
		addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				if (controlador == null || estado == null || !estado.manoVisible()) return;
				List<Carta> mano = estado.partida().getJugadorActual().getMano();
				for (int i = 0; i < mano.size(); i++)
					if (rectangulo(i, mano.size()).contains(e.getPoint()))
						controlador.alSeleccionarCarta(mano.get(i));
			}
		});
	}

	void setControlador(Controlador controlador) {
		this.controlador = controlador;
	}

	void actualizar(EstadoVista estado) {
		this.estado = estado;
		repaint();
	}

	private Rectangle rectangulo(int indice, int total) {
		// las cartas conservan su proporción: el ancho lo limitan el espacio, el máximo y el alto disponible
		int altoDisponible = getHeight() - 2 * MARGEN - 12;
		int ancho = Math.min(Math.min(ANCHO_MAX, (getWidth() - MARGEN * (total + 1)) / Math.max(1, total)),
				(int) (altoDisponible * DibujoCarta.ASPECTO));
		int alto = (int) (ancho / DibujoCarta.ASPECTO);
		return new Rectangle(MARGEN + indice * (ancho + MARGEN), MARGEN + 12, ancho, alto);
	}

	@Override
	protected void paintComponent(Graphics g0) {
		super.paintComponent(g0);
		Graphics2D g = (Graphics2D) g0;
		if (estado == null) return;
		Jugador actual = estado.partida().getJugadorActual();
		List<Carta> mano = actual.getMano();

		for (int i = 0; i < mano.size(); i++) {
			Rectangle r = rectangulo(i, mano.size());
			if (!estado.manoVisible()) {
				DibujoCarta.dibujarReverso(g, r);
				continue;
			}
			Carta carta = mano.get(i);
			boolean seleccionada = carta == estado.seleccion();
			if (seleccionada) r.y -= 12;   // la carta elegida se levanta
			DibujoCarta.dibujarEnMano(g, carta, imagenes.get(carta.getName()), r,
					carta.getCost() <= actual.getEnergy());
			if (seleccionada) {
				g.setStroke(new BasicStroke(3f));
				g.setColor(new Color(255, 230, 90));
				g.drawRoundRect(r.x, r.y, r.width, r.height, 14, 14);
			}
		}
	}
}
