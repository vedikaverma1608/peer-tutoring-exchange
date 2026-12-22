package edu.sst.peertutoringexchange.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.Set;

/** Body of PUT: the complete editable state, so every field is required. */
public record TutorProfileReplaceRequest(

        @NotBlank(message = "Name is required")
        @Size(max = 100, message = "Name can have at most 100 characters")
        String name,

        @NotBlank(message = "Email is required")
        @Size(max = 254, message = "Email can have at most 254 characters")
        @Email(regexp = ValidationRules.EMAIL, message = "Email must be a valid address")
        String email,

        @NotBlank(message = "Bio is required")
        @Size(max = 1000, message = "Bio can have at most 1000 characters")
        String bio,

        @NotEmpty(message = "At least one subject tag is required")
        Set<
                @NotBlank(message = "A tag cannot be blank")
                @Size(max = 50, message = "A tag can have at most 50 characters")
                @Pattern(regexp = ValidationRules.TAG, message = ValidationRules.TAG_MESSAGE)
                String> subjectTags) {
}
