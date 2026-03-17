package limmoor.axon.domain.valueobjects;

/**
 * Enum für den Status eines Vertrags.
 * <p>
 * DDD: Enums sind eine Form von Value Objects und machen
 * den gültigen Zustandsraum explizit.
 */
public enum Vertragsstatus {
    BEANTRAGT,      // Vertrag wurde beantragt
    GEPRUEFT,       // Vertrag wurde geprüft
    AKTIVIERT,      // Vertrag ist aktiv
    SUSPENDIERT,    // Vertrag ist vorübergehend ausgesetzt
    GEKUENDIGT      // Vertrag wurde gekündigt
}
