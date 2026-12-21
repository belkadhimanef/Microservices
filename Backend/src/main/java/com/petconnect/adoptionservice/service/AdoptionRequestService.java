package com.petconnect.adoptionservice.service;

import com.petconnect.adoptionservice.dto.request.CreateAdoptionRequest;
import com.petconnect.adoptionservice.dto.response.AdoptionRequestResponse;
import com.petconnect.adoptionservice.entity.AdoptionRequest;
import com.petconnect.adoptionservice.entity.Pet;
import com.petconnect.adoptionservice.entity.enums.AdoptionStatus;
import com.petconnect.adoptionservice.entity.enums.PetStatus;
import com.petconnect.adoptionservice.exception.AccessDeniedException;
import com.petconnect.adoptionservice.exception.BusinessRuleException;
import com.petconnect.adoptionservice.exception.ResourceNotFoundException;
import com.petconnect.adoptionservice.mapper.AdoptionRequestMapper;
import com.petconnect.adoptionservice.repository.AdoptionRequestRepository;
import com.petconnect.adoptionservice.security.AuthenticatedUser;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdoptionRequestService {

    private final AdoptionRequestRepository requestRepository;
    private final AdoptionRequestMapper     requestMapper;
    private final PetService                petService;

    // ── Submit ─────────────────────────────────────────────────────────────

    @Transactional
    public AdoptionRequestResponse submitRequest(CreateAdoptionRequest dto,
                                                 AuthenticatedUser applicant) {

        Pet pet = petService.findPetById(dto.getPetId());

        // Business rule: pet must be AVAILABLE
        if (pet.getStatus() != PetStatus.AVAILABLE) {
            throw new BusinessRuleException(
                    "This pet is not available for adoption. Current status: " + pet.getStatus());
        }

        // Business rule: no duplicate active requests from the same user
        boolean hasActiveRequest = requestRepository.existsByPetIdAndApplicantIdAndStatusIn(
                pet.getId(),
                applicant.getUserId(),
                List.of(AdoptionStatus.PENDING, AdoptionStatus.APPROVED)
        );
        if (hasActiveRequest) {
            throw new BusinessRuleException(
                    "You already have an active adoption request for this pet");
        }

        // Business rule: a shelter cannot adopt its own pet
        if (pet.getShelterId().equals(applicant.getUserId())) {
            throw new BusinessRuleException("A shelter cannot adopt its own pet");
        }

        AdoptionRequest request = AdoptionRequest.builder()
                .pet(pet)
                .applicantId(applicant.getUserId())
                .message(dto.getMessage())
                .status(AdoptionStatus.PENDING)
                .build();

        requestRepository.save(request);

        // Pet transitions to PENDING once the first request is submitted
        pet.setStatus(PetStatus.PENDING);

        log.info("User {} submitted adoption request {} for pet {}",
                applicant.getUserId(), request.getId(), pet.getId());

        return requestMapper.toResponse(request);
    }

    // ── Read ───────────────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public List<AdoptionRequestResponse> getMyRequests(AuthenticatedUser applicant) {
        return requestRepository
                .findAllByApplicantIdOrderByCreatedAtDesc(applicant.getUserId())
                .stream()
                .map(requestMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AdoptionRequestResponse> getRequestsForPet(Long petId,
                                                            AuthenticatedUser caller) {
        Pet pet = petService.findPetById(petId);

        boolean isAdmin   = "ADMIN".equals(caller.getRole());
        boolean isShelter = pet.getShelterId().equals(caller.getUserId());

        if (!isAdmin && !isShelter) {
            throw new AccessDeniedException(
                    "Only the shelter that listed this pet can view its adoption requests");
        }

        return requestRepository
                .findAllByPetIdOrderByCreatedAtDesc(petId)
                .stream()
                .map(requestMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public AdoptionRequestResponse getRequestById(Long id, AuthenticatedUser caller) {
        AdoptionRequest request = findRequestById(id);
        assertCanView(request, caller);
        return requestMapper.toResponse(request);
    }

    // ── Approve ────────────────────────────────────────────────────────────

    @Transactional
    public AdoptionRequestResponse approveRequest(Long id, AuthenticatedUser shelter) {
        AdoptionRequest request = findRequestById(id);
        Pet pet = request.getPet();

        assertShelterOwns(pet, shelter.getUserId());

        if (request.getStatus() != AdoptionStatus.PENDING) {
            throw new BusinessRuleException(
                    "Only PENDING requests can be approved. Current status: " + request.getStatus());
        }

        // Approve this request
        request.setStatus(AdoptionStatus.APPROVED);

        // Reject all other pending requests for this pet in one query
        requestRepository.rejectAllPendingExcept(pet.getId(), request.getId());

        // Pet is now adopted
        pet.setStatus(PetStatus.ADOPTED);

        log.info("Shelter {} approved request {} — pet {} is now ADOPTED",
                shelter.getUserId(), id, pet.getId());

        return requestMapper.toResponse(request);
    }

    // ── Reject ─────────────────────────────────────────────────────────────

    @Transactional
    public AdoptionRequestResponse rejectRequest(Long id, AuthenticatedUser shelter) {
        AdoptionRequest request = findRequestById(id);
        Pet pet = request.getPet();

        assertShelterOwns(pet, shelter.getUserId());

        if (request.getStatus() != AdoptionStatus.PENDING) {
            throw new BusinessRuleException(
                    "Only PENDING requests can be rejected. Current status: " + request.getStatus());
        }

        request.setStatus(AdoptionStatus.REJECTED);

        // If no more PENDING requests exist, the pet becomes AVAILABLE again
        boolean hasOtherPending = !requestRepository
                .findAllByPetIdAndStatus(pet.getId(), AdoptionStatus.PENDING)
                .isEmpty();

        pet.setStatus(hasOtherPending ? PetStatus.PENDING : PetStatus.AVAILABLE);

        log.info("Shelter {} rejected request {} — pet {} status now {}",
                shelter.getUserId(), id, pet.getId(), pet.getStatus());

        return requestMapper.toResponse(request);
    }

    // ── Delete / Cancel ────────────────────────────────────────────────────

    @Transactional
    public void deleteRequest(Long id, AuthenticatedUser caller) {
        AdoptionRequest request = findRequestById(id);
        boolean isAdmin = "ADMIN".equals(caller.getRole());

        if (!isAdmin) {
            // Applicants can only cancel their own PENDING requests
            if (!request.getApplicantId().equals(caller.getUserId())) {
                throw new AccessDeniedException(
                        "You can only cancel your own adoption requests");
            }
            if (request.getStatus() != AdoptionStatus.PENDING) {
                throw new BusinessRuleException(
                        "Only PENDING requests can be cancelled. Current status: "
                        + request.getStatus());
            }
        }

        Pet pet = request.getPet();
        requestRepository.delete(request);

        // Re-evaluate pet status after deletion
        boolean hasOtherPending = !requestRepository
                .findAllByPetIdAndStatus(pet.getId(), AdoptionStatus.PENDING)
                .isEmpty();

        if (pet.getStatus() == PetStatus.PENDING && !hasOtherPending) {
            pet.setStatus(PetStatus.AVAILABLE);
        }

        log.info("Adoption request {} deleted by userId={}", id, caller.getUserId());
    }

    // ── Helpers ────────────────────────────────────────────────────────────

    private AdoptionRequest findRequestById(Long id) {
        return requestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("AdoptionRequest", id));
    }

    private void assertShelterOwns(Pet pet, Long userId) {
        if (!pet.getShelterId().equals(userId)) {
            throw new AccessDeniedException(
                    "Only the shelter that listed this pet can manage its adoption requests");
        }
    }

    private void assertCanView(AdoptionRequest request, AuthenticatedUser caller) {
        boolean isAdmin     = "ADMIN".equals(caller.getRole());
        boolean isApplicant = request.getApplicantId().equals(caller.getUserId());
        boolean isShelter   = request.getPet().getShelterId().equals(caller.getUserId());

        if (!isAdmin && !isApplicant && !isShelter) {
            throw new AccessDeniedException(
                    "You do not have permission to view this adoption request");
        }
    }
}
