package limmoor.axon.query.queries;

import limmoor.axon.domain.valueobjects.KundenId;

/**
 * Query zum Finden eines Kunden anhand seiner ID.
 *
 * WARUM EIN EIGENES QUERY-OBJEKT?
 * =================================
 *
 * Gute Frage! Warum nicht einfach direkt KundenId übergeben?
 *
 * queryGateway.query(kundenId, ...)  // ❌ Warum nicht so?
 *
 * Antwort: Mehrere wichtige Gründe!
 *
 * 1. TYPE SAFETY & ROUTING:
 * -------------------------
 * Axon routet Queries anhand des QUERY-TYPS zum richtigen Handler:
 *
 * @QueryHandler
 * public KundenProjektion handle(FindeKundeQuery query) { ... }
 *
 * @QueryHandler
 * public VertragsProjektion handle(FindeVertragQuery query) { ... }
 *
 * Beide nutzen möglicherweise die gleiche ID-Klasse, aber UNTERSCHIEDLICHE
 * Query-Objekte sorgen für eindeutiges Routing!
 *
 * 2. ERWEITERBARKEIT:
 * ------------------
 * Heute: Nur KundenId
 * Morgen: Vielleicht auch Filterkriterien?
 *
 * record FindeKundeQuery(
 *     KundenId kundenId,
 *     boolean mitInaktivenVertraegen,  // Neue Felder später
 *     LocalDate stichtag
 * )
 *
 * Mit separaten Query-Objekten kannst du Parameter erweitern,
 * ohne den QueryHandler zu ändern!
 *
 * 3. EXPLIZITE INTENTION:
 * -----------------------
 * Der Code wird selbst-dokumentierend:
 *
 * queryGateway.query(new FindeKundeQuery(id), ...)
 *     → "Ich will einen Kunden finden"
 *
 * vs.
 *
 * queryGateway.query(id, ...)
 *     → "Ich will... was? Kunde? Vertrag? User?"
 *
 * 4. CONSISTENCY MIT COMMANDS:
 * ---------------------------
 * Commands haben auch eigene Objekte (KundeAnlegenCommand).
 * Queries folgen dem gleichen Pattern → konsistente Architektur!
 *
 * 5. MULTIPLE HANDLER:
 * -------------------
 * Du kannst mehrere Handler für die gleiche Query haben:
 *
 * @QueryHandler
 * public KundenDto handle(FindeKundeQuery q) { ... }  // Service 1
 *
 * @QueryHandler
 * public KundenDto handle(FindeKundeQuery q) { ... }  // Service 2
 *
 * Axon kann dann Scatter-Gather machen (alle Handler aufrufen).
 *
 * FAZIT:
 * ------
 * Ja, für einfache Queries wie diese sieht es nach "Overhead" aus.
 * Aber es ist ein architektonisches Pattern, das Vorteile bringt:
 * - Typ-Sicherheit
 * - Eindeutiges Routing
 * - Erweiterbarkeit
 * - Selbst-dokumentierender Code
 *
 * In CQRS/Axon ist dies Best Practice! ✅
 */
public record FindeKundeQuery(
    KundenId kundenId
) {
}
