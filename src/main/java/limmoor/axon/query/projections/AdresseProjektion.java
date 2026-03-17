package limmoor.axon.query.projections;

import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Embeddable für Adress-Daten in Projektionen.
 */
@Embeddable
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AdresseProjektion {

    private String strasse;
    private String hausnummer;
    private String postleitzahl;
    private String ort;
}
