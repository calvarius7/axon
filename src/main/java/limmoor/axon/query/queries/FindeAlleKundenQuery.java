package limmoor.axon.query.queries;

/**
 * Query zum Finden aller Kunden.
 *
 * WARUM EIN LEERES QUERY-OBJEKT?
 * ================================
 *
 * Diese Query hat KEINE Parameter - warum dann überhaupt ein Objekt?
 *
 * Noch extremeres Beispiel als FindeKundeQuery!
 *
 * GRÜNDE:
 *
 * 1. EINDEUTIGES ROUTING:
 * ----------------------
 * Axon braucht einen Typ zum Routen:
 *
 * @QueryHandler
 * public List<KundenProjektion> handle(FindeAlleKundenQuery q) { ... }
 *
 * Ohne Query-Objekt: Wie würde Axon wissen, welchen Handler aufrufen?
 *
 * 2. ERWEITERBAR FÜR PAGINATION & FILTER:
 * ---------------------------------------
 * Heute: Alle Kunden
 * Morgen: Mit Pagination und Filterung
 *
 * record FindeAlleKundenQuery(
 *     int page,
 *     int size,
 *     String filter,
 *     SortOrder sortOrder
 * )
 *
 * Durch das separate Objekt ist die Erweiterung einfach!
 *
 * 3. EXPLIZITE INTENTION IM CODE:
 * -------------------------------
 * queryGateway.query(new FindeAlleKundenQuery(), ...)
 *
 * vs.
 *
 * queryGateway.queryAll(...)  // Nicht so klar
 *
 * 4. TESTBARKEIT:
 * ---------------
 * In Tests kannst du Query-Objekte mocken/verifizieren:
 *
 * verify(gateway).query(any(FindeAlleKundenQuery.class), ...);
 *
 * 5. CONSISTENCY:
 * --------------
 * ALLE Queries sind Objekte - keine Ausnahmen!
 * Macht die Architektur konsistent und vorhersehbar.
 *
 * BEST PRACTICE:
 * -------------
 * Selbst leere Query-Objekte sind in CQRS üblich.
 * Sie sind "Type Marker" für das Query-Routing-System.
 *
 * Denk daran: Records in Java sind super lightweight!
 * Der "Overhead" ist minimal, der Architektur-Gewinn groß. ✅
 */
public record FindeAlleKundenQuery() {
}
