package limmoor.axon.query.projections;

import jakarta.persistence.*;
import limmoor.axon.domain.valueobjects.Produkttyp;
import limmoor.axon.domain.valueobjects.Vertragsstatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * JPA Entity für die Vertrags-Projektion (Read Model).
 * <p>
 * DENORMALISIERUNG:
 * Diese Projektion enthält auch Kunden-Informationen (kundenName),
 * um Joins bei Abfragen zu vermeiden. Das ist ein typisches Pattern
 * im CQRS Read Model.
 */
@Entity
@Table(name = "vertraege_view")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class VertragsProjektion {

    @Id
    private String vertragsId;

    private String kundenId;
    private String kundenName; // Denormalisiert für schnellere Queries

    @Enumerated(EnumType.STRING)
    private Produkttyp produkttyp;

    @Enumerated(EnumType.STRING)
    private Vertragsstatus status;

    private BigDecimal downloadMbits;
    private BigDecimal uploadMbits;

    private BigDecimal monatlicheGebuehr;
    private String waehrung;

    private LocalDate aktivierungsdatum;
    private LocalDate kuendigungsdatum;
    private String kuendigungsgrund;
}
