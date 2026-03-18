package limmoor.axon.query.queries;

/**
 * Einfache Query mit Pagination - OHNE komplexe Filter!
 * <p>
 * WARUM QUERY-OBJEKTE? - SIMPLES BEISPIEL
 * ========================================
 * <p>
 * Diese Query hat nur 2 Parameter: page und size
 * Trotzdem nutzen wir ein Query-Objekt. Warum?
 * <p>
 * VERGLEICH:
 * ----------
 * OHNE Query-Objekt:
 *   queryGateway.query(0, 20, ...)  // Was bedeutet 0 und 20? 🤔
 * <p>
 * MIT Query-Objekt:
 *   queryGateway.query(new FindeAlleVertraegePaginiertQuery(0, 20), ...)
 *   → Klar: Seite 0, Größe 20! ✅
 * <p>
 * ERWEITERBARKEIT:
 * ---------------
 * Morgen willst du vielleicht Sortierung hinzufügen:
 * <p>
 * record FindeAlleVertraegePaginiertQuery(
 *     int page,
 *     int size,
 *     String sortBy  // ← NEU! Aber QueryHandler bleibt gleich
 * )
 * <p>
 * Mit Methoden-Parametern müsstest du ALLE Aufrufer ändern! 💥
 * <p>
 * FAZIT:
 * ------
 * Selbst bei 2 Parametern bringen Query-Objekte:
 * - Selbst-dokumentierenden Code
 * - Einfache Erweiterbarkeit
 * - Type-Safety durch Routing
 * - Konsistenz mit anderen Queries
 */
public record FindeAlleVertraegePaginiertQuery(
    int page,    // Seite (0-basiert)
    int size     // Anzahl Einträge pro Seite
) {
    /**
     * Validierung - auch bei simplen Queries wichtig!
     */
    public FindeAlleVertraegePaginiertQuery {
        if (page < 0) {
            throw new IllegalArgumentException("Page muss >= 0 sein");
        }
        if (size <= 0 || size > 100) {
            throw new IllegalArgumentException("Size muss zwischen 1 und 100 liegen");
        }
    }

    /**
     * Convenience: Standard-Seite mit 20 Einträgen.
     */
    public static FindeAlleVertraegePaginiertQuery ersteSeite() {
        return new FindeAlleVertraegePaginiertQuery(0, 20);
    }
}
