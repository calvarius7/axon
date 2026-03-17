package limmoor.axon.domain.events;

import limmoor.axon.domain.valueobjects.VertragsId;

import java.time.LocalDate;

/**
 * Event: Ein Vertrag wurde gekündigt.
 */
public record VertragGekuendigtEvent(
    VertragsId vertragsId,
    LocalDate kuendigungsdatum,
    String kuendigungsgrund
) {
}
