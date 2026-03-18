# Axon Framework 5 - Telekommunikations-Demo

Ein umfassendes Beispielprojekt zum Erlernen von **Axon Framework 5**, **CQRS** und **Event Sourcing** anhand einer Telekommunikations-Domäne (Internet-Anbieter).

## 🎯 Lernziele

Dieses Projekt demonstriert alle wichtigen Axon Framework Konzepte:

- ✅ **Event Sourcing** - Events als Single Source of Truth
- ✅ **CQRS** - Trennung von Commands (Write) und Queries (Read)
- ✅ **Aggregates** - Domain-Driven Design Entities
- ✅ **Events** - Unveränderliche Fakten aus der Vergangenheit
- ✅ **Commands** - Absichten, etwas zu ändern
- ✅ **Queries** - Abfragen auf das Read Model
- ✅ **Projektionen** - Denormalisiertes Read Model
- ✅ **Sagas** - Orchestrierung langlebiger Geschäftsprozesse
- ✅ **Event Handlers** - Reaktion auf Events
- ✅ **Command Handlers** - Verarbeitung von Commands
- ✅ **Query Handlers** - Beantwortung von Queries

## 🏗️ Architektur

### Domain-Driven Design Struktur

```
src/main/java/limmoor/axon/
├── domain/                          # Domain Layer (Write Model)
│   ├── aggregates/                 # Aggregates - Konsistenzgrenzen
│   │   ├── KundeAggregate.java    # Kunden-Aggregate
│   │   └── VertragsAggregate.java # Vertrags-Aggregate
│   ├── commands/                   # Commands - Write-Operationen
│   │   ├── KundeAnlegenCommand.java
│   │   ├── VertragBeantragenCommand.java
│   │   └── ...
│   ├── events/                     # Events - Was ist passiert
│   │   ├── KundeAngelegtEvent.java
│   │   ├── VertragBeantragtEvent.java
│   │   └── ...
│   └── valueobjects/              # Value Objects - unveränderlich
│       ├── KundenId.java
│       ├── Adresse.java
│       └── ...
├── query/                          # Query Layer (Read Model)
│   ├── projections/               # Projektionen - denormalisiert
│   │   ├── KundenProjektion.java
│   │   └── VertragsProjektion.java
│   ├── queries/                   # Queries - Lese-Anfragen
│   │   ├── FindeKundeQuery.java
│   │   └── ...
│   ├── queryhandlers/            # Query Handlers
│   ├── eventhandlers/            # Event Handlers für Projektionen
│   └── repositories/             # JPA Repositories
├── sagas/                         # Sagas - Prozess-Orchestrierung
│   └── VertragsBestellSaga.java
├── application/                   # Application Layer
│   ├── KundenVerwaltungsService.java
│   └── VertragsVerwaltungsService.java
├── api/                           # Presentation Layer
│   ├── KundenController.java
│   └── VertragsController.java
└── config/                        # Konfiguration
    └── AxonConfiguration.java
```

## 🔄 CQRS & Event Sourcing Flow

### Command Side (Write Model)

```
REST API → Application Service → CommandGateway → Aggregate
                                                      ↓
                                                Command Handler
                                                      ↓
                                                Business Logic
                                                      ↓
                                                apply(Event)
                                                      ↓
                                                Event Store
                                                      ↓
                                                Event Bus
```

### Query Side (Read Model)

```
Event Bus → Event Handler → Update Projektion → JPA Repository
                                                       ↓
REST API → Application Service → QueryGateway → Query Handler → Read from DB
```

### Saga Orchestrierung

```
Event → Saga Handler → Saga State Update → CommandGateway → New Command
                          ↓
                    Weitere Events
                          ↓
                    Saga beenden (@EndSaga)
```

## 📋 Domänen-Modell

### Aggregates

#### 1. **KundeAggregate**
- Verwaltet Kundendaten
- Commands: `KundeAnlegenCommand`, `KundeAdresseAendernCommand`
- Events: `KundeAngelegtEvent`, `KundeAdresseGeaendertEvent`

#### 2. **VertragsAggregate**
- Verwaltet Verträge mit Statusübergängen
- Status-Flow: `BEANTRAGT → GEPRUEFT → AKTIVIERT → GEKUENDIGT`
- Commands: `VertragBeantragenCommand`, `VertragPruefenCommand`, etc.
- Business Rules:
  - Nur geprüfte Verträge können aktiviert werden
  - Nur aktive Verträge können gekündigt werden

### Saga: VertragsBestellSaga

Orchestriert den kompletten Bestellprozess:

1. `VertragBeantragtEvent` → Saga startet
2. Saga sendet `VertragPruefenCommand` (simulierte Bonitätsprüfung)
3. Bei `VertragGeprueftEvent` (erfolgreich) → `VertragAktivierenCommand`
4. Bei `VertragAktiviertEvent` → Saga endet
5. Bei `VertragAbgelehntEvent` → Saga endet mit Kompensation

## 🚀 Anwendung starten

### Voraussetzungen

- Java 25
- Maven

### Build & Run

```bash
# Dependencies installieren
mvn clean install

# Anwendung starten
mvn spring-boot:run
```

Die Anwendung läuft auf: `http://localhost:8080`

## 📡 REST API Beispiele

### Kunden anlegen

```bash
POST http://localhost:8080/api/kunden
Content-Type: application/json

{
  "vorname": "Max",
  "nachname": "Mustermann",
  "email": "max@example.com",
  "strasse": "Hauptstraße",
  "hausnummer": "42",
  "postleitzahl": "12345",
  "ort": "Berlin"
}
```

### Vertrag beantragen (startet Saga!)

```bash
POST http://localhost:8080/api/vertraege
Content-Type: application/json

{
  "kundenId": "<kundendId>",
  "produkttyp": "GLASFASER_500"
}
```

Verfügbare Produkttypen:
- `DSL_BASIC` (16 Mbit/s)
- `DSL_PREMIUM` (50 Mbit/s)
- `GLASFASER_100` (100 Mbit/s)
- `GLASFASER_500` (500 Mbit/s)
- `GLASFASER_1000` (1000 Mbit/s)

### Kunde abfragen

```bash
GET http://localhost:8080/api/kunden/{kundenId}
```

### Verträge eines Kunden abfragen

```bash
GET http://localhost:8080/api/vertraege/kunde/{kundenId}
```

### 🎯 Alle Verträge mit Pagination (Query-Objekt Beispiel!)

```bash
# Erste Seite, 20 Einträge
GET http://localhost:8080/api/vertraege/alle?page=0&size=20

# Zweite Seite, 10 Einträge
GET http://localhost:8080/api/vertraege/alle?page=1&size=10

# Default: Seite 0, 20 Einträge
GET http://localhost:8080/api/vertraege/alle
```

**Response:**
```json
{
  "vertraege": [ /* Liste von VertragsProjektion */ ],
  "aktuelleSeite": 0,
  "eintraegeProSeite": 20,
  "gesamtAnzahl": 45,
  "gesamtSeiten": 3
}
```

**Warum Query-Objekt?** 🤔
Dieser Endpoint demonstriert den Wert von Query-Objekten in Axon:
- Nur 2 Parameter (page, size) - trotzdem eigenes Query-Objekt
- Validierung eingebaut (page >= 0, size 1-100)
- Leicht erweiterbar (morgen Sortierung hinzufügen)
- Siehe `FindeAlleVertraegePaginiertQuery` für Details!

## 🧪 Tests ausführen

```bash
# Alle Tests
mvn test

# Nur Integrationstests
mvn test -Dtest=TelekommunikationIntegrationTest

# Nur Unit-Tests
mvn test -Dtest=VertragsAggregateTest
```

### Test-Typen

1. **Aggregate Unit-Tests** (`VertragsAggregateTest`)
   - Verwendet Axon Test Framework
   - Testet Aggregate-Logik isoliert
   - Sehr schnell, kein Spring Context

2. **Integrationstests** (`TelekommunikationIntegrationTest`)
   - Ende-zu-Ende Tests
   - Kompletter Spring Boot Context
   - Testet gesamten Flow: Command → Event → Saga → Projektion → Query

## 🔍 H2 Console

Die H2 In-Memory Datenbank kann inspiziert werden:

```
URL: http://localhost:8080/h2-console
JDBC URL: jdbc:h2:mem:telekom-read-model
User: sa
Password: (leer)
```

Tabellen:
- `KUNDEN_VIEW` - Kunden-Projektionen
- `VERTRAEGE_VIEW` - Vertrags-Projektionen

## 📚 Axon Framework Konzepte (im Code dokumentiert)

### 1. Commands
**Wo:** `domain/commands/`

Commands repräsentieren die **Absicht**, etwas zu ändern:
- Immer imperativ benannt (z.B. `KundeAnlegenCommand`)
- Enthalten `@TargetAggregateIdentifier` für Routing
- Werden über `CommandGateway` gesendet
- Validierung erfolgt im Aggregate

### 2. Events
**Wo:** `domain/events/`

Events sind **unveränderliche Fakten** aus der Vergangenheit:
- Immer Vergangenheitsform (z.B. `KundeAngelegtEvent`)
- Werden im Event Store gespeichert
- Können NIEMALS geändert werden (Single Source of Truth)
- Werden über Event Bus an alle Event Handlers verteilt

### 3. Aggregates
**Wo:** `domain/aggregates/`

Aggregates sind die **Konsistenzgrenze** in DDD:
- `@Aggregate` markiert die Klasse
- `@AggregateIdentifier` markiert die ID
- `@CommandHandler` verarbeitet Commands
- `@EventSourcingHandler` baut State aus Events auf
- State wird NICHT in DB gespeichert, sondern aus Events rekonstruiert!

### 4. Event Handlers
**Wo:** `query/eventhandlers/`

Event Handlers aktualisieren das **Read Model**:
- `@EventHandler` reagiert auf Events
- Asynchrone Verarbeitung (eventual consistency)
- Aktualisieren JPA-Projektionen
- Können in Processing Groups organisiert werden

### 5. Queries
**Wo:** `query/queries/`

Queries sind **Anfragen zum Lesen von Daten**:
- Eigene Query-Objekte (z.B. `FindeKundeQuery`, `FindeAlleVertraegePaginiertQuery`)
- Werden über `QueryGateway` gesendet
- Type-basiertes Routing zu QueryHandlern
- **Warum Query-Objekte?** Siehe Beispiel mit Pagination!

**Wichtiges Lernbeispiel:**
- `FindeAlleVertraegePaginiertQuery` - Nur 2 Parameter, aber zeigt den Wert!
- Selbst einfache Queries nutzen Query-Objekte für:
  - Type-Safety & Routing
  - Validierung
  - Erweiterbarkeit
  - Konsistente Architektur

### 6. Query Handlers
**Wo:** `query/queryhandlers/`

Query Handlers liefern **Daten aus dem Read Model**:
- `@QueryHandler` beantwortet Queries
- Zugriff nur auf Projektionen (nie auf Aggregates!)
- Optimiert für schnelle Lesezugriffe
- Unterstützt Pagination mit Spring Data

### 7. Sagas
**Wo:** `sagas/`

Sagas orchestrieren **langlebige Geschäftsprozesse**:
- `@Saga` markiert die Klasse
- `@StartSaga` startet eine neue Saga-Instanz
- `@EndSaga` beendet die Saga
- `@SagaEventHandler` reagiert auf Events
- Zustand wird automatisch persistiert
- Können Commands an Aggregates senden

## 🎓 Wichtige Axon-Muster im Code

### 1. Event Sourcing Pattern

```java
@CommandHandler
public void handle(Command cmd) {
    // 1. Business-Validierung
    // 2. Event publizieren (nicht State ändern!)
    AggregateLifecycle.apply(new Event(...));
}

@EventSourcingHandler
public void on(Event event) {
    // State aus Event aufbauen
    this.field = event.value();
}
```

### 2. CQRS Trennung

- **Write Model:** Commands → Aggregates → Events
- **Read Model:** Events → Event Handlers → Projektionen → Queries

### 3. Denormalisierung

Vertrags-Projektion enthält Kundenname (denormalisiert):
```java
private String kundenName; // Von Kunde kopiert für schnelle Queries
```

### 4. Eventual Consistency

Read Model wird **asynchron** aktualisiert:
```java
// Test muss warten auf Event-Verarbeitung
await().untilAsserted(() -> { ... });
```

### 5. Query-Objekte Pattern

**Warum Query-Objekte statt einfache Parameter?**

```java
// ❌ OHNE Query-Objekt
queryGateway.query(0, 20, ...)  // Was bedeutet das? 🤔

// ✅ MIT Query-Objekt
queryGateway.query(new FindeAlleVertraegePaginiertQuery(0, 20), ...)
```

**Vorteile:**
- **Type-Safety:** Axon routet anhand des Query-Typs
- **Validierung:** Im Query-Objekt eingebaut
- **Erweiterbarkeit:** Neue Parameter ohne Handler-Änderung
- **Selbst-dokumentierend:** Code erklärt sich selbst

**Siehe:** `FindeAlleVertraegePaginiertQuery` für ein einfaches, aber aussagekräftiges Beispiel!

## 🏆 Best Practices (im Code demonstriert)

1. ✅ **Value Objects sind immutable** (Records)
2. ✅ **Commands enthalten Validierung**
3. ✅ **Events enthalten alle relevanten Daten**
4. ✅ **Aggregates sind klein und fokussiert**
5. ✅ **Business-Logik in Aggregates, nicht in Services**
6. ✅ **Projektionen sind denormalisiert**
7. ✅ **Sagas für Cross-Aggregate Koordination**
8. ✅ **Event Handlers sind idempotent**
9. ✅ **Query-Objekte für alle Queries** (auch simple!)
10. ✅ **Ausführliches Logging für Debugging**
11. ✅ **Tests mit Axon Test Framework**

## 📖 Weiterführende Ressourcen

- [Axon Framework Dokumentation](https://docs.axoniq.io/)
- [CQRS & Event Sourcing](https://martinfowler.com/bliki/CQRS.html)
- [Domain-Driven Design](https://www.domainlanguage.com/ddd/)

## 🤝 Projekt-Struktur verstehen

Folge diesem Pfad zum Lernen:

1. **Start:** `domain/valueobjects/` - Basis-Bausteine (KundenId, Adresse, etc.)
2. **Commands:** `domain/commands/` - Was soll passieren?
3. **Events:** `domain/events/` - Was ist passiert?
4. **Aggregates:** `domain/aggregates/` - Business-Logik & Event Sourcing ⭐
5. **Queries:** `query/queries/` - **Wichtig!** Lerne warum Query-Objekte sinnvoll sind
   - `FindeKundeQuery` - Simple (1 Parameter)
   - `FindeAlleVertraegePaginiertQuery` - Mit Pagination (zeigt den Wert!) 🎯
6. **Projektionen:** `query/projections/` - Read Model (JPA Entities)
7. **Event Handlers:** `query/eventhandlers/` - Read Model Updates
8. **Query Handlers:** `query/queryhandlers/` - Beantworten Queries
9. **Saga:** `sagas/VertragsBestellSaga.java` - Prozess-Orchestrierung ⭐
10. **Tests:** `test/.../` - Unit & Integration Tests

---

**Viel Erfolg beim Lernen von Axon Framework! 🚀**
