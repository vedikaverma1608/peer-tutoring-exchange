package edu.sst.peertutoringexchange.dto;

import java.util.List;

/** What the API returns for an offer. The owner appears only as its ID. */
public record TutoringOfferResponse(
        Long id,
        String title,
        String description,
        List<String> topicTags,
        Long ownerId) {
}
