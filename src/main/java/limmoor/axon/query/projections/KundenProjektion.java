package limmoor.axon.query.projections;

import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * JPA Entity für die Kunden-Projektion (Read Model).
 * <p>
 * AXON CQRS - READ MODEL:
 * Diese Entity repräsentiert das Read Model für Kunden.
 * Sie wird durch Event Handlers aktualisiert, wenn Events auftreten.
 * <p>
 * WICHTIGER UNTERSCHIED:
 * - Aggregates (Write Model): Event Sourcing, kein direktes DB-Mapping
 * - Projektionen (Read Model): Normale JPA Entities, in relationaler DB gespeichert
 * <p>
 * Das Read Model ist optimiert für Queries und kann denormalisiert sein.
 */
@Entity
@Table(name = "kunden_view")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class KundenProjektion {

    @Id
    private String kundenId;

    private String vorname;
    private String nachname;
    private String email;

    @Embedded
    private AdresseProjektion adresse;
}
