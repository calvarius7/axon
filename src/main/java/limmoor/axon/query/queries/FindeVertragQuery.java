package limmoor.axon.query.queries;

import limmoor.axon.domain.valueobjects.VertragsId;

/**
 * Query zum Finden eines Vertrags anhand seiner ID.
 */
public record FindeVertragQuery(
    VertragsId vertragsId
) {
}
