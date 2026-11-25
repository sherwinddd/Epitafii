package codi;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class CardFactory {

    public record CardTemplate(String type, int health, int damage, int cost, String name) {}

    private final Map<String, CardTemplate> templates = new HashMap<>();

    public void loadCatalog(String csvPath) throws IOException {
        templates.clear();
        try (BufferedReader br = new BufferedReader(new FileReader(csvPath))) {
            String line = br.readLine(); // type,health,damage,cost,name
            while ((line = br.readLine()) != null) {
                if (line.isBlank()) continue;
                String[] parts = line.trim().split(",");
                if (parts.length < 5) continue;

                String type = parts[0].trim();
                int health = Integer.parseInt(parts[1].trim());
                int damage = Integer.parseInt(parts[2].trim());
                int cost = Integer.parseInt(parts[3].trim());
                String name = parts[4].trim();

                templates.put(name, new CardTemplate(type, health, damage, cost, name));
            }
        }
    }

    public Carta createCard(String cardName) {
        CardTemplate t = templates.get(cardName.trim());
        if (t == null) {
            throw new IllegalArgumentException("Carta no encontrada en el glosario: " + cardName);
        }

        return switch (t.type()) {
            case "DE" -> new Carta(t.health(), t.damage(), t.cost(), t.name());
            case "SH" -> new Shielded(t.health(), t.damage(), t.cost(), t.name());
            case "DS" -> new DualStrike(t.health(), t.damage(), t.cost(), t.name());
            case "TS" -> new TrippleStrike(t.health(), t.damage(), t.cost(), t.name());
            case "TH" -> new Thorns(t.health(), t.damage(), t.cost(), t.name());
            case "EV" -> new Evolving(t.health(), t.damage(), t.cost(), t.name());
            case "SN" -> new Sniper(t.health(), t.damage(), t.cost(), t.name());
            default -> throw new IllegalArgumentException("Tipo de carta no soportado: " + t.type());
        };
    }
}