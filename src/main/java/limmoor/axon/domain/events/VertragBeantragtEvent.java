package limmoor.axon.domain.events;

import limmoor.axon.domain.valueobjects.Geldwert;
import limmoor.axon.domain.valueobjects.Internetgeschwindigkeit;
import limmoor.axon.domain.valueobjects.KundenId;
import limmoor.axon.domain.valueobjects.Produkttyp;
import limmoor.axon.domain.valueobjects.VertragsId;

/**
 * Event: Ein Vertrag wurde beantragt.
 */
public record VertragBeantragtEvent(
    VertragsId vertragsId,
    KundenId kundenId,
    Produkttyp produkttyp,
    Internetgeschwindigkeit geschwindigkeit,
    Geldwert monatlicheGebuehr
) {
}
