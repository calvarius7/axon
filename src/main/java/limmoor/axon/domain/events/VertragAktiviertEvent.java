package limmoor.axon.domain.events;

import limmoor.axon.domain.valueobjects.VertragsId;

import java.time.LocalDate;

/**
 * Event: Ein Vertrag wurde aktiviert.
 */
public record VertragAktiviertEvent(
    VertragsId vertragsId,
    LocalDate aktivierungsdatum
) {
}
