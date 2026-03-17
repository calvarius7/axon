package limmoor.axon.domain.events;

import limmoor.axon.domain.valueobjects.VertragsId;

/**
 * Event: Ein Vertrag wurde abgelehnt (z.B. bei negativer Bonitätsprüfung).
 */
public record VertragAbgelehntEvent(
    VertragsId vertragsId,
    String ablehnungsgrund
) {
}
