package codi;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;

public class Mazo {
    private static final int DEFAULT_SACRIFICES = 24;

    private final int id;
    private final String nombre;
    private final Deque<Carta> cardDeck;
    private final Deque<Carta> sacrificeCards;

    public Mazo(int id, String nombre, List<Carta> cartasNormales, int cantidadSacrificios) {
        this.id = id;
        this.nombre = nombre;
        this.cardDeck = new ArrayDeque<>(cartasNormales);
        this.sacrificeCards = new ArrayDeque<>();

        for (int i = 0; i < cantidadSacrificios; i++) {
            this.sacrificeCards.add(new Sacrificio());
        }
    }

 
    public Carta robarCarta() {
        return cardDeck.pollFirst();
    }

    public Carta robarSacrificio() {
        return sacrificeCards.pollFirst();
    }

    public int getId() { return id; }
    public String getNombre() { return nombre; }
    public Deque<Carta> getCardDeck() { return cardDeck; }
    public Deque<Carta> getSacrificeCards() { return sacrificeCards; }
}