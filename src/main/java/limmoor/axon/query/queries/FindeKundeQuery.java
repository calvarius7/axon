package limmoor.axon.query.queries;

import limmoor.axon.domain.valueobjects.KundenId;

public record FindeKundeQuery(
    KundenId kundenId
) {
}
