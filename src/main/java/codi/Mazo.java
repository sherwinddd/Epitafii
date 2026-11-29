package codi;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Mazo {
    private static final int DEFAULT_SACRIFICES = 24;

    private final int id;
    private final String nombre;
    private final Deque<Carta> cardDeck;
    private final Deque<Carta> sacrificeCards;
    
    private boolean invariante() {
        return cardDeck != null && sacrificeCards != null
                && sacrificeCards.stream().allMatch(c -> c instanceof Sacrificio);
    }

    public Mazo(int id, String nombre, List<Carta> cartasNormales, int cantidadSacrificios) {
        this.id = id;
        this.nombre = nombre;
        this.cardDeck = new ArrayDeque<>(cartasNormales);
        this.sacrificeCards = new ArrayDeque<>();

        for (int i = 0; i < cantidadSacrificios; i++) {
            this.sacrificeCards.add(new Sacrificio());
        }
        
        assert invariante();
    }
    
    public static List<Carta> parsearCartas(String campoCartas, CardFactory factory) {
    	List<Carta> cartas = new ArrayList<>();
    	for (String entry : campoCartas.trim().split(";")) {          // bucle externo
    		String trimmed = entry.trim();
    		if (trimmed.isEmpty()) continue;

    		String[] qtyParts = trimmed.split(":");
    		String cardName = qtyParts[0].trim();
    		int count = qtyParts.length > 1 ? Integer.parseInt(qtyParts[1].trim()) : 1;

    		for (int i = 0; i < count; i++)                            // bucle interno
    			cartas.add(factory.createCard(cardName));
    	}
    	return cartas;
    }
    
    public static Mazo cargarDesdeCsv(String decksCsvPath, int targetDeckId, CardFactory factory) throws IOException {
        try (BufferedReader br = new BufferedReader(new FileReader(decksCsvPath))) {
            String line = br.readLine(); // deck_id,deck_name,sacrifices,cards
            while ((line = br.readLine()) != null) {
                if (line.isBlank()) continue;
                String[] parts = line.trim().split(",", 4);
                if (parts.length < 4) continue;

                int deckId = Integer.parseInt(parts[0].trim());
                if (deckId == targetDeckId) {
                    String deckName = parts[1].trim();
                    int sacrifices = parts[2].trim().isEmpty()
                            ? DEFAULT_SACRIFICES
                            : Integer.parseInt(parts[2].trim());

                    List<Carta> cartas = parsearCartas(parts[3], factory);   // CAMBIO

                    return new Mazo(deckId, deckName, cartas, sacrifices);
                }
            }
        }
        throw new IllegalArgumentException("No existe un mazo con ID " + targetDeckId + " en " + decksCsvPath);
    }

    public void barajarCartas() {
    	int tamañoAntes = cardDeck.size();
        List<Carta> temp = new ArrayList<>(cardDeck);
        Collections.shuffle(temp);
        cardDeck.clear();
        cardDeck.addAll(temp);
        assert cardDeck.size() == tamañoAntes && invariante();
    }


 
    public Carta robarCarta() {
        int antes = cardDeck.size();
        Carta robada = cardDeck.pollFirst();
        assert cardDeck.size() == Math.max(0, antes - 1) && (robada != null) == (antes > 0);
        return robada;
    }

    public Carta robarSacrificio() {
    	int antes = sacrificeCards.size();
        Carta robada = sacrificeCards.pollFirst();
        assert sacrificeCards.size() == Math.max(0, antes - 1) && (robada != null) == (antes > 0);
        return robada;
    }
    
    public static Map<Integer, String> listarMazos(String decksCsvPath) throws IOException {
        Map<Integer, String> mazos = new LinkedHashMap<>();
        try (BufferedReader br = new BufferedReader(new FileReader(decksCsvPath))) {
            String line = br.readLine(); // cabecera
            while ((line = br.readLine()) != null) {
                if (line.isBlank()) continue;
                String[] parts = line.trim().split(",", 4);
                if (parts.length < 4) continue;
                mazos.put(Integer.parseInt(parts[0].trim()), parts[1].trim());
            }
        }
        return mazos;
    }

    public int getId() { return id; }
    public String getNombre() { return nombre; }
    public Deque<Carta> getCardDeck() { return cardDeck; }
    public Deque<Carta> getSacrificeCards() { return sacrificeCards; }
}