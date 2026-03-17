package limmoor.axon.domain.events;

import limmoor.axon.domain.valueobjects.Adresse;
import limmoor.axon.domain.valueobjects.KundenId;

/**
 * Event: Die Adresse eines Kunden wurde geändert.
 */
public record KundeAdresseGeaendertEvent(
    KundenId kundenId,
    Adresse alteAdresse,
    Adresse neueAdresse
) {
}
