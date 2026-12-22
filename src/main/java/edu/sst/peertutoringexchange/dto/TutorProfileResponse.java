package edu.sst.peertutoringexchange.dto;

import java.util.List;

/** What the API returns for a tutor profile. Tags are sorted alphabetically. */
public record TutorProfileResponse(
        Long id,
        String name,
        String email,
        String bio,
        List<String> subjectTags) {
}
