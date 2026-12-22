package edu.sst.peertutoringexchange.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.util.Set;

/** Body of PATCH: every field is optional; null or omitted means unchanged. */
public record TutoringOfferPatchRequest(

        @Pattern(regexp = ValidationRules.NOT_BLANK, message = "Title cannot be blank")
        @Size(max = 150, message = "Title can have at most 150 characters")
        String title,

        @Pattern(regexp = ValidationRules.NOT_BLANK, message = "Description cannot be blank")
        @Size(max = 1000, message = "Description can have at most 1000 characters")
        String description,

        @Size(min = 1, message = "Topic tags cannot be empty")
        Set<
                @NotBlank(message = "A tag cannot be blank")
                @Size(max = 50, message = "A tag can have at most 50 characters")
                @Pattern(regexp = ValidationRules.TAG, message = ValidationRules.TAG_MESSAGE)
                String> topicTags,

        @Positive(message = "Owner ID must be a positive number")
        Long ownerId) {
}
