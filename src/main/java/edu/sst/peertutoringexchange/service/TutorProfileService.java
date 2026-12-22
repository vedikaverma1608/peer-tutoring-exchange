package edu.sst.peertutoringexchange.service;

import edu.sst.peertutoringexchange.dto.TutorProfileCreateRequest;
import edu.sst.peertutoringexchange.dto.TutorProfilePatchRequest;
import edu.sst.peertutoringexchange.dto.TutorProfileReplaceRequest;
import edu.sst.peertutoringexchange.dto.TutorProfileResponse;
import edu.sst.peertutoringexchange.entity.TutorProfile;
import edu.sst.peertutoringexchange.repository.TutorProfileRepository;
import java.util.List;
import java.util.Locale;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class TutorProfileService {

    private static final String DUPLICATE_EMAIL = "A tutor with this email already exists";

    private final TutorProfileRepository profileRepository;

    public TutorProfileService(TutorProfileRepository profileRepository) {
        this.profileRepository = profileRepository;
    }

    public TutorProfileResponse create(TutorProfileCreateRequest request) {
        String email = normalizeEmail(request.email());
        requireEmailAvailable(email, null);

        TutorProfile profile = new TutorProfile();
        profile.setName(request.name().trim());
        profile.setEmail(email);
        profile.setBio(request.bio().trim());
        profile.setSubjectTags(TagNormalizer.normalize(request.subjectTags()));
        return save(profile);
    }

    @Transactional(readOnly = true)
    public List<TutorProfileResponse> findAll() {
        return profileRepository.findAll(Sort.by("id")).stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public TutorProfileResponse findById(Long id) {
        return toResponse(getProfile(id));
    }

    public TutorProfileResponse replace(Long id, TutorProfileReplaceRequest request) {
        TutorProfile profile = getProfile(id);
        String email = normalizeEmail(request.email());
        requireEmailAvailable(email, id);

        profile.setName(request.name().trim());
        profile.setEmail(email);
        profile.setBio(request.bio().trim());
        profile.setSubjectTags(TagNormalizer.normalize(request.subjectTags()));
        return save(profile);
    }

    public TutorProfileResponse patch(Long id, TutorProfilePatchRequest request) {
        TutorProfile profile = getProfile(id);

        // A null field was not supplied, so the stored value is kept.
        if (request.email() != null) {
            String email = normalizeEmail(request.email());
            requireEmailAvailable(email, id);
            profile.setEmail(email);
        }
        if (request.name() != null) {
            profile.setName(request.name().trim());
        }
        if (request.bio() != null) {
            profile.setBio(request.bio().trim());
        }
        if (request.subjectTags() != null) {
            profile.setSubjectTags(TagNormalizer.normalize(request.subjectTags()));
        }
        return save(profile);
    }

    @Transactional(readOnly = true)
    public List<TutorProfileResponse> searchByTag(String tag) {
        return TagNormalizer.searchTerm(tag)
                .map(profileRepository::findDistinctByTag)
                .orElseGet(List::of)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private TutorProfile getProfile(Long id) {
        return profileRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Tutor profile " + id + " was not found"));
    }

    private static String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    /** currentId is the profile being updated, which may keep its own email. */
    private void requireEmailAvailable(String email, Long currentId) {
        profileRepository.findByEmailIgnoreCase(email)
                .filter(other -> !other.getId().equals(currentId))
                .ifPresent(other -> {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, DUPLICATE_EMAIL);
                });
    }

    private TutorProfileResponse save(TutorProfile profile) {
        try {
            TutorProfile saved = profileRepository.save(profile);
            profileRepository.flush();
            return toResponse(saved);
        } catch (DataIntegrityViolationException exception) {
            // Two requests can pass the check together; the unique column stops the second one.
            throw new ResponseStatusException(HttpStatus.CONFLICT, DUPLICATE_EMAIL, exception);
        }
    }

    private TutorProfileResponse toResponse(TutorProfile profile) {
        return new TutorProfileResponse(
                profile.getId(),
                profile.getName(),
                profile.getEmail(),
                profile.getBio(),
                profile.getSubjectTags().stream().sorted().toList());
    }
}
