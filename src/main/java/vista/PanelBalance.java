package vista;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;

import javax.swing.JPanel;

/** Barra del balance: de -6 (gana J2) a +6 (gana J1). */
class PanelBalance extends JPanel {

	static final int LIMITE = 6;   // mismo valor con el que Tablero declara al ganador

	private int balance;

	PanelBalance() {
		setPreferredSize(new Dimension(320, 34));
		setOpaque(false);
	}

	void setBalance(int balance) {
		this.balance = Math.max(-LIMITE, Math.min(LIMITE, balance));
		repaint();
	}

	@Override
	protected void paintComponent(Graphics g0) {
		super.paintComponent(g0);
		Graphics2D g = (Graphics2D) g0;
		int ancho = getWidth() - 4;
		int centro = 2 + ancho / 2;
		int y = 6;
		int alto = getHeight() - 14;
		int unidad = ancho / (2 * LIMITE);

		g.setColor(new Color(55, 55, 70));
		g.fillRect(2, y, ancho, alto);
		// J1 queda a la izquierda y J2 a la derecha, igual que sus retaguardias en el tablero
		if (balance > 0) {
			g.setColor(new Color(70, 120, 255));
			g.fillRect(centro - balance * unidad, y, balance * unidad, alto);
		} else if (balance < 0) {
			g.setColor(new Color(235, 80, 80));
			g.fillRect(centro, y, -balance * unidad, alto);
		}
		g.setColor(Color.WHITE);
		g.drawRect(2, y, ancho, alto);
		g.drawLine(centro, y - 3, centro, y + alto + 3);
		DibujoCarta.textoCentrado(g, "J1  <  Balance " + (balance > 0 ? "+" : "") + balance + "  >  J2",
				2, y, ancho, alto, 12f);
	}
}
