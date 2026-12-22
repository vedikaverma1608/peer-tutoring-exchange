package edu.sst.peertutoringexchange.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.util.Set;

/** Body of PUT: the complete editable state, so every field is required. */
public record TutoringOfferReplaceRequest(

        @NotBlank(message = "Title is required")
        @Size(max = 150, message = "Title can have at most 150 characters")
        String title,

        @NotBlank(message = "Description is required")
        @Size(max = 1000, message = "Description can have at most 1000 characters")
        String description,

        @NotEmpty(message = "At least one topic tag is required")
        Set<
                @NotBlank(message = "A tag cannot be blank")
                @Size(max = 50, message = "A tag can have at most 50 characters")
                @Pattern(regexp = ValidationRules.TAG, message = ValidationRules.TAG_MESSAGE)
                String> topicTags,

        @NotNull(message = "Owner ID is required")
        @Positive(message = "Owner ID must be a positive number")
        Long ownerId) {
}
