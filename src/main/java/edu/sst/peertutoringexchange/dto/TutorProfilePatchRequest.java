package edu.sst.peertutoringexchange.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.Set;

/** Body of PATCH: every field is optional; null or omitted means unchanged. */
public record TutorProfilePatchRequest(

        @Pattern(regexp = ValidationRules.NOT_BLANK, message = "Name cannot be blank")
        @Size(max = 100, message = "Name can have at most 100 characters")
        String name,

        @Pattern(regexp = ValidationRules.NOT_BLANK, message = "Email cannot be blank")
        @Size(max = 254, message = "Email can have at most 254 characters")
        @Email(regexp = ValidationRules.EMAIL, message = "Email must be a valid address")
        String email,

        @Pattern(regexp = ValidationRules.NOT_BLANK, message = "Bio cannot be blank")
        @Size(max = 1000, message = "Bio can have at most 1000 characters")
        String bio,

        @Size(min = 1, message = "Subject tags cannot be empty")
        Set<
                @NotBlank(message = "A tag cannot be blank")
                @Size(max = 50, message = "A tag can have at most 50 characters")
                @Pattern(regexp = ValidationRules.TAG, message = ValidationRules.TAG_MESSAGE)
                String> subjectTags) {
}
