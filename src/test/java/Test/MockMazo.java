package Test;

import codi.*;
import java.util.List;

public class MockMazo extends Mazo {
    public int barajados, robosNormales, robosSacrificios;
    public MockMazo(List<Carta> cartas, int sacrificios) {
        super(1, "Prueba", cartas, sacrificios);
    }
    @Override public void barajarCartas() { barajados++; }
    @Override public Carta robarCarta() { robosNormales++; return super.robarCarta(); }
    @Override public Carta robarSacrificio() { robosSacrificios++; return super.robarSacrificio(); }
}
