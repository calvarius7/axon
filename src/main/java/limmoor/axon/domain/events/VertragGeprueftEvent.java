package limmoor.axon.domain.events;

import limmoor.axon.domain.valueobjects.VertragsId;

/**
 * Event: Ein Vertrag wurde geprüft.
 */
public record VertragGeprueftEvent(
    VertragsId vertragsId,
    boolean pruefungErfolgreich,
    String pruefungskommentar
) {
}
