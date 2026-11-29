package vista;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.font.GlyphVector;
import java.awt.geom.AffineTransform;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;

import java.awt.Rectangle;

import codi.Carta;

/**
 * Dibuja las cartas. La imagen ya trae el nombre, el coste y los iconos; aquí solo se superponen
 * la vida y el daño ACTUALES (leídos de la carta) sobre los huecos del corazón y de la espada.
 */
final class DibujoCarta {

	/** Proporción ancho/alto de las cartas (400 x 600). */
	static final double ASPECTO = 400.0 / 600.0;

	// Centro de los huecos de vida (izquierda) y daño (derecha), como fracción del ancho/alto de la carta
	private static final double VIDA_X = 70.0 / 400.0;
	private static final double DANO_X = 330.0 / 400.0;
	private static final double STATS_Y = 530.0 / 600.0;
	/** Tamaño de letra de los números respecto al alto de la carta. */
	private static final double TAMANO_NUMERO = 0.15;

	private DibujoCarta() {
	}

	/** Carta en la mano: vertical, ocupando exactamente el rectángulo. Se oscurece si no hay energía para jugarla. */
	static void dibujarEnMano(Graphics2D g, Carta carta, BufferedImage imagen, Rectangle r, boolean asequible) {
		dibujarCarta(g, carta, imagen, r.getCenterX(), r.getCenterY(), r.width, r.height, 0);
		if (!asequible) {
			g.setColor(new Color(0, 0, 0, 120));
			g.fill(new RoundRectangle2D.Double(r.x, r.y, r.width, r.height, r.width / 8.0, r.width / 8.0));
		}
	}

	/**
	 * Carta en el tablero: se gira 90º en el sentido de las agujas del reloj si es del jugador 1
	 * y 90º en sentido contrario si es del jugador 2, para aprovechar las casillas apaisadas.
	 */
	static void dibujarEnTablero(Graphics2D g, Carta carta, BufferedImage imagen, Rectangle celda, boolean deJugador1) {
		double aspecto = aspectoDe(imagen);
		// girada, el alto de la carta ocupa el ancho de la casilla y su ancho ocupa el alto
		double ancho = Math.min(celda.height, celda.width * aspecto);
		double alto = ancho / aspecto;
		double angulo = deJugador1 ? Math.PI / 2 : -Math.PI / 2;
		dibujarCarta(g, carta, imagen, celda.getCenterX(), celda.getCenterY(), ancho, alto, angulo);
	}

	/** Reverso para la mano oculta. */
	static void dibujarReverso(Graphics2D g, Rectangle r) {
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		double arco = r.width / 8.0;
		g.setColor(new Color(70, 60, 110));
		g.fill(new RoundRectangle2D.Double(r.x, r.y, r.width, r.height, arco, arco));
		g.setColor(new Color(230, 230, 240));
		g.draw(new RoundRectangle2D.Double(r.x, r.y, r.width, r.height, arco, arco));
		textoCentrado(g, "?", r.x, r.y, r.width, r.height, r.height / 3f);
	}

	static double aspectoDe(BufferedImage imagen) {
		return imagen == null ? ASPECTO : imagen.getWidth() / (double) imagen.getHeight();
	}

	/** Dibuja la carta centrada en (cx, cy), vertical de w x h y girada 'angulo' radianes. */
	private static void dibujarCarta(Graphics2D g, Carta carta, BufferedImage imagen,
									 double cx, double cy, double w, double h, double angulo) {
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
		g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

		AffineTransform giro = new AffineTransform();
		giro.translate(cx, cy);
		giro.rotate(angulo);

		AffineTransform original = g.getTransform();
		g.transform(giro);
		double arco = w / 8.0;
		RoundRectangle2D forma = new RoundRectangle2D.Double(-w / 2, -h / 2, w, h, arco, arco);
		if (imagen != null) {
			Shape recorte = g.getClip();
			g.clip(forma);
			g.drawImage(imagen, (int) Math.round(-w / 2), (int) Math.round(-h / 2),
					(int) Math.round(w), (int) Math.round(h), null);
			g.setClip(recorte);
		} else {
			// sin imagen: carta de relleno con el nombre, para poder jugar igualmente
			g.setColor(new Color(170, 210, 235));
			g.fill(forma);
			g.setColor(Color.BLACK);
			textoCentrado(g, carta.getName().replace('_', ' '), (int) (-w / 2), (int) (-h / 2),
					(int) w, (int) (h / 4), (float) (h / 12));
		}
		g.setStroke(new BasicStroke(1.2f));
		g.setColor(new Color(20, 20, 30));
		g.draw(forma);
		g.setTransform(original);

		// los números se dibujan DERECHOS aunque la carta esté girada, sobre la posición que sus huecos tienen tras el giro
		Point2D vida = giro.transform(new Point2D.Double((VIDA_X - 0.5) * w, (STATS_Y - 0.5) * h), null);
		Point2D dano = giro.transform(new Point2D.Double((DANO_X - 0.5) * w, (STATS_Y - 0.5) * h), null);
		numero(g, String.valueOf(carta.getHealth()), vida, h * TAMANO_NUMERO, Color.WHITE);
		numero(g, String.valueOf(carta.getDamage()), dano, h * TAMANO_NUMERO, Color.WHITE);
	}

	/** Texto grande con contorno negro centrado en una casilla (para el daño de los ataques). */
	static void textoDestacado(Graphics2D g, String texto, Rectangle r, Color relleno) {
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		numero(g, texto, new Point2D.Double(r.getCenterX(), r.getCenterY()), Math.min(r.width, r.height) * 0.5, relleno);
	}

	/** Número con contorno negro, centrado en el punto. */
	private static void numero(Graphics2D g, String texto, Point2D centro, double tamano, Color relleno) {
		Font fuente = g.getFont().deriveFont(Font.BOLD, (float) Math.max(10, tamano));
		GlyphVector glifos = fuente.createGlyphVector(g.getFontRenderContext(), texto);
		Rectangle2D caja = glifos.getVisualBounds();
		Shape contorno = glifos.getOutline((float) (centro.getX() - caja.getCenterX()),
				(float) (centro.getY() - caja.getCenterY()));
		g.setStroke(new BasicStroke((float) Math.max(2, tamano / 7), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.setColor(Color.BLACK);
		g.draw(contorno);
		g.setColor(relleno);
		g.fill(contorno);
	}

	static void textoCentrado(Graphics2D g, String texto, int x, int y, int w, int h, float tamano) {
		g.setFont(g.getFont().deriveFont(Font.BOLD, Math.max(9f, tamano)));
		FontMetrics fm = g.getFontMetrics();
		g.drawString(texto, x + (w - fm.stringWidth(texto)) / 2, y + (h + fm.getAscent() - fm.getDescent()) / 2);
	}
}
