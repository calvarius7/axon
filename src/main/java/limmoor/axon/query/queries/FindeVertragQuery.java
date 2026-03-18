package limmoor.axon.query.queries;

import limmoor.axon.domain.valueobjects.VertragsId;

public record FindeVertragQuery(
    VertragsId vertragsId
) {
}
