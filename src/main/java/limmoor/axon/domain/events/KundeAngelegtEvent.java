package limmoor.axon.domain.events;

import limmoor.axon.domain.valueobjects.Adresse;
import limmoor.axon.domain.valueobjects.KundenId;

/**
 * Event: Ein neuer Kunde wurde angelegt.
 * <p>
 * AXON: Events repräsentieren etwas, das in der Vergangenheit passiert ist.
 * Sie sind unveränderlich (immutable) und werden im Event Store gespeichert.
 * <p>
 * Events sollten:
 * - Immer in der Vergangenheitsform benannt sein (z.B. "Angelegt", nicht "Anlegen")
 * - Alle relevanten Informationen enthalten (Event Sourcing Grundprinzip)
 * - Serializable sein für die Persistierung
 * <p>
 * WICHTIG: Events dürfen nach der Veröffentlichung nie geändert werden,
 * da sie die Historie des Systems darstellen!
 */
public record KundeAngelegtEvent(
    KundenId kundenId,
    String vorname,
    String nachname,
    String email,
    Adresse adresse
) {
}
