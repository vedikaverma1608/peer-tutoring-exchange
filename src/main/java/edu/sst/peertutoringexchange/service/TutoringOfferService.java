package edu.sst.peertutoringexchange.service;

import edu.sst.peertutoringexchange.dto.TutoringOfferCreateRequest;
import edu.sst.peertutoringexchange.dto.TutoringOfferPatchRequest;
import edu.sst.peertutoringexchange.dto.TutoringOfferReplaceRequest;
import edu.sst.peertutoringexchange.dto.TutoringOfferResponse;
import edu.sst.peertutoringexchange.entity.TutorProfile;
import edu.sst.peertutoringexchange.entity.TutoringOffer;
import edu.sst.peertutoringexchange.repository.TutorProfileRepository;
import edu.sst.peertutoringexchange.repository.TutoringOfferRepository;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class TutoringOfferService {

    private final TutoringOfferRepository offerRepository;
    private final TutorProfileRepository profileRepository;

    public TutoringOfferService(TutoringOfferRepository offerRepository,
                                TutorProfileRepository profileRepository) {
        this.offerRepository = offerRepository;
        this.profileRepository = profileRepository;
    }

    public TutoringOfferResponse create(TutoringOfferCreateRequest request) {
        TutoringOffer offer = new TutoringOffer();
        offer.setOwner(getOwner(request.ownerId()));
        offer.setTitle(request.title().trim());
        offer.setDescription(request.description().trim());
        offer.setTopicTags(TagNormalizer.normalize(request.topicTags()));
        return toResponse(offerRepository.save(offer));
    }

    @Transactional(readOnly = true)
    public List<TutoringOfferResponse> findAll() {
        return toResponses(offerRepository.findAll(Sort.by("id")));
    }

    @Transactional(readOnly = true)
    public TutoringOfferResponse findById(Long id) {
        return toResponse(getOffer(id));
    }

    public TutoringOfferResponse replace(Long id, TutoringOfferReplaceRequest request) {
        TutoringOffer offer = getOffer(id);
        offer.setOwner(getOwner(request.ownerId()));
        offer.setTitle(request.title().trim());
        offer.setDescription(request.description().trim());
        offer.setTopicTags(TagNormalizer.normalize(request.topicTags()));
        return toResponse(offerRepository.save(offer));
    }

    public TutoringOfferResponse patch(Long id, TutoringOfferPatchRequest request) {
        TutoringOffer offer = getOffer(id);

        // A null field was not supplied, so the stored value is kept.
        if (request.ownerId() != null) {
            offer.setOwner(getOwner(request.ownerId()));
        }
        if (request.title() != null) {
            offer.setTitle(request.title().trim());
        }
        if (request.description() != null) {
            offer.setDescription(request.description().trim());
        }
        if (request.topicTags() != null) {
            offer.setTopicTags(TagNormalizer.normalize(request.topicTags()));
        }
        return toResponse(offerRepository.save(offer));
    }

    @Transactional(readOnly = true)
    public List<TutoringOfferResponse> searchByTag(String tag) {
        return TagNormalizer.searchTerm(tag)
                .map(offerRepository::findDistinctByTag)
                .map(this::toResponses)
                .orElseGet(List::of);
    }

    @Transactional(readOnly = true)
    public List<TutoringOfferResponse> findByOwnerId(Long ownerId) {
        // An unknown owner is a 404; a known owner without offers is an empty list.
        if (!profileRepository.existsById(ownerId)) {
            throw ownerNotFound(ownerId);
        }
        return toResponses(offerRepository.findByOwner_Id(ownerId));
    }

    private TutoringOffer getOffer(Long id) {
        return offerRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Tutoring offer " + id + " was not found"));
    }

    private TutorProfile getOwner(Long ownerId) {
        return profileRepository.findById(ownerId).orElseThrow(() -> ownerNotFound(ownerId));
    }

    private static ResponseStatusException ownerNotFound(Long ownerId) {
        return new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Tutor profile " + ownerId + " was not found");
    }

    private List<TutoringOfferResponse> toResponses(List<TutoringOffer> offers) {
        return offers.stream().map(this::toResponse).toList();
    }

    private TutoringOfferResponse toResponse(TutoringOffer offer) {
        return new TutoringOfferResponse(
                offer.getId(),
                offer.getTitle(),
                offer.getDescription(),
                offer.getTopicTags().stream().sorted().toList(),
                offer.getOwner().getId());
    }
}
