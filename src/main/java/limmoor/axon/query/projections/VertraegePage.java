package limmoor.axon.query.projections;

import java.util.List;

/**
 * Paginated Response für Vertrags-Queries.
 * <p>
 * QUERY RESPONSE OBJECT:
 * ======================
 * Query-Objekte kommen rein, Response-Objekte kommen raus!
 * <p>
 * Dieses Objekt wraps die eigentlichen Daten mit Pagination-Metadaten.
 * <p>
 * WARUM NICHT Spring's Page<T>?
 * -----------------------------
 * - Page<T> ist Spring-spezifisch
 * - In Microservices würde Page nicht serialisierbar sein
 * - Eigenes DTO = Framework-unabhängig
 * - Axon-Queries sollten framework-agnostisch sein
 * <p>
 * VERWENDUNG:
 * -----------
 * {@code @QueryHandler}
 * public VertraegePage handle(FindeVertraegeMitFilterQuery query) {
 *     // Spring Data Pagination nutzen
 *     Pageable pageable = PageRequest.of(query.page(), query.size());
 *     Page<VertragsProjektion> page = repo.findAll(spec, pageable);
 * <p>
 *     // In Axon-Response konvertieren
 *     return new VertraegePage(
 *         page.getContent(),
 *         page.getNumber(),
 *         page.getSize(),
 *         page.getTotalElements(),
 *         page.getTotalPages()
 *     );
 * }
 */
public record VertraegePage(
    List<VertragsProjektion> vertraege,    // Die eigentlichen Daten
    int aktuelleSeite,                     // Aktuelle Seite (0-basiert)
    int eintraegeProSeite,                 // Anzahl Einträge pro Seite
    long gesamtAnzahl,                     // Gesamtanzahl aller Verträge
    int gesamtSeiten                       // Gesamtanzahl Seiten
) {

    /**
     * Convenience: Ist dies die erste Seite?
     */
    public boolean istErsteSeite() {
        return aktuelleSeite == 0;
    }

    /**
     * Convenience: Ist dies die letzte Seite?
     */
    public boolean istLetzteSeite() {
        return aktuelleSeite >= gesamtSeiten - 1;
    }

    /**
     * Convenience: Hat eine nächste Seite?
     */
    public boolean hatNaechsteSeite() {
        return !istLetzteSeite();
    }

    /**
     * Convenience: Hat eine vorherige Seite?
     */
    public boolean hatVorherigeSeite() {
        return !istErsteSeite();
    }

    /**
     * Leere Page für "keine Ergebnisse".
     */
    public static VertraegePage leer() {
        return new VertraegePage(List.of(), 0, 0, 0, 0);
    }
}
