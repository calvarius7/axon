package limmoor.axon.query.queries;

import limmoor.axon.domain.valueobjects.KundenId;

/**
 * Query zum Finden aller Verträge eines Kunden.
 * <p>
 * HIER SIEHT MAN DEN WERT VON QUERY-OBJEKTEN!
 * ============================================
 * <p>
 * Diese Query zeigt, warum separate Query-Objekte sinnvoll sind:
 * <p>
 * AKTUELL:
 * --------
 * Nur KundenId als Parameter - relativ simpel.
 * <p>
 * POTENZIELLE ERWEITERUNG (ohne Code-Änderung im Handler!):
 * ---------------------------------------------------------
 * {@code record FindeVertraegeVonKundeQuery(
 *     KundenId kundenId,
 *     Vertragsstatus nurStatus,           // Nur aktive Verträge?
 *     LocalDate stichtag,                 // Stand zu einem Datum?
 *     boolean mitGekuendigten,            // Gekündigte einschließen?
 *     SortierRichtung sortierung,         // Sortierung?
 *     int page,                           // Pagination
 *     int size
 * )}
 * <p>
 * ROUTING-BEISPIEL:
 * ----------------
 * Du könntest mehrere Handler haben:
 * <p>
 * {@code @QueryHandler // In Kunden-Service
 * public List<VertragsProjektion> handle(FindeVertraegeVonKundeQuery q) {
 *     return repo.findByKundenId(q.kundenId());
 * }
 * @QueryHandler // In Reporting-Service (anderer Microservice!)
 * public List<VertragsReport> handle(FindeVertraegeVonKundeQuery q) {
 *     return reportRepo.generateReport(q.kundenId());
 * }
 * }
 * <p>
 * VERGLEICH MIT DIREKTEM PARAMETER:
 * ---------------------------------
 * ❌ service.findeVertraege(kundenId)
 *    → Schwer erweiterbar, Parameter-Liste wird lang
 * <p>
 * ✅ queryGateway.query(new FindeVertraegeVonKundeQuery(kundenId), ...)
 *    → Leicht erweiterbar, Query-Objekt wächst
 * <p>
 * FAZIT:
 * ------
 * Query-Objekte sind ein architektonisches Pattern in CQRS.
 * Sie ermöglichen:
 * - Flexibles Routing
 * - Einfache Erweiterbarkeit
 * - Klare Intentions-Deklaration
 * - Entkopplung zwischen Aufrufer und Handler
 */
public record FindeVertraegeVonKundeQuery(
    KundenId kundenId
) {
}
