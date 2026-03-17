package limmoor.axon.domain.valueobjects;

import java.io.Serializable;

/**
 * Value Object für Adressen.
 * <p>
 * DDD: Value Objects haben keine Identität und sind durch ihre Attribute definiert.
 * Sie sind immutable und können frei ausgetauscht werden.
 */
public record Adresse(
    String strasse,
    String hausnummer,
    String postleitzahl,
    String ort
) implements Serializable {

    public Adresse {
        if (strasse == null || strasse.isBlank()) {
            throw new IllegalArgumentException("Straße darf nicht leer sein");
        }
        if (postleitzahl == null || postleitzahl.isBlank()) {
            throw new IllegalArgumentException("Postleitzahl darf nicht leer sein");
        }
        if (ort == null || ort.isBlank()) {
            throw new IllegalArgumentException("Ort darf nicht leer sein");
        }
    }
}
