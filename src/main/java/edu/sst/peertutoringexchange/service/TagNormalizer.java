package edu.sst.peertutoringexchange.service;

import edu.sst.peertutoringexchange.dto.ValidationRules;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

/** Tag rules used by both services. */
final class TagNormalizer {

    private TagNormalizer() {
    }

    /** Trims and lower-cases tags, so "Java" and " java " are stored once as "java". */
    static Set<String> normalize(Set<String> tags) {
        return tags.stream().map(TagNormalizer::clean).collect(Collectors.toSet());
    }

    /**
     * Prepares a search term. A blank term is a bad request. A term with characters
     * that no stored tag can contain gives an empty result.
     */
    static Optional<String> searchTerm(String tag) {
        if (tag.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tag must not be blank");
        }
        return Optional.of(tag)
                .filter(value -> value.matches(ValidationRules.TAG))
                .map(TagNormalizer::clean);
    }

    private static String clean(String tag) {
        return tag.trim().toLowerCase(Locale.ROOT);
    }
}
