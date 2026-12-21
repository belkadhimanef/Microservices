package com.petconnect.adoptionservice.service;

import com.petconnect.adoptionservice.dto.request.CreatePetRequest;
import com.petconnect.adoptionservice.dto.request.UpdatePetRequest;
import com.petconnect.adoptionservice.dto.response.PetResponse;
import com.petconnect.adoptionservice.entity.Pet;
import com.petconnect.adoptionservice.entity.enums.PetStatus;
import com.petconnect.adoptionservice.entity.enums.PetType;
import com.petconnect.adoptionservice.exception.AccessDeniedException;
import com.petconnect.adoptionservice.exception.BusinessRuleException;
import com.petconnect.adoptionservice.exception.ResourceNotFoundException;
import com.petconnect.adoptionservice.mapper.PetMapper;
import com.petconnect.adoptionservice.repository.PetRepository;
import com.petconnect.adoptionservice.security.AuthenticatedUser;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class PetService {

    private final PetRepository      petRepository;
    private final PetMapper          petMapper;
    private final FileStorageService fileStorageService;

    // ── Create ─────────────────────────────────────────────────────────────

    @Transactional
    public PetResponse createPet(CreatePetRequest request,
                                 MultipartFile image,
                                 AuthenticatedUser shelter,
                                 HttpServletRequest httpRequest) {

        String imagePath = null;
        if (image != null && !image.isEmpty()) {
            imagePath = fileStorageService.store(image);
        }

        Pet pet = Pet.builder()
                .name(request.getName())
                .type(request.getType())
                .breed(request.getBreed())
                .ageMonths(request.getAgeMonths())
                .gender(request.getGender())
                .description(request.getDescription())
                .imagePath(imagePath)
                .status(PetStatus.AVAILABLE)
                .shelterId(shelter.getUserId())
                .build();

        petRepository.save(pet);
        log.info("Shelter {} created pet id={}", shelter.getUserId(), pet.getId());

        return petMapper.toResponse(pet, baseUrl(httpRequest));
    }

    // ── Read ───────────────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public Page<PetResponse> browsePets(PetStatus status,
                                        PetType type,
                                        Pageable pageable,
                                        HttpServletRequest httpRequest) {
        Page<Pet> page;

        if (status != null && type != null) {
            page = petRepository.findByStatusAndType(status, type, pageable);
        } else if (status != null) {
            page = petRepository.findByStatus(status, pageable);
        } else {
            // Default: show AVAILABLE pets
            page = petRepository.findByStatus(PetStatus.AVAILABLE, pageable);
        }

        return page.map(pet -> petMapper.toResponse(pet, baseUrl(httpRequest)));
    }

    @Transactional(readOnly = true)
    public PetResponse getPetById(Long id, HttpServletRequest httpRequest) {
        Pet pet = findPetById(id);
        return petMapper.toResponse(pet, baseUrl(httpRequest));
    }

    @Transactional(readOnly = true)
    public List<PetResponse> getMyPets(AuthenticatedUser shelter,
                                       HttpServletRequest httpRequest) {
        return petRepository
                .findAllByShelterIdOrderByCreatedAtDesc(shelter.getUserId())
                .stream()
                .map(pet -> petMapper.toResponse(pet, baseUrl(httpRequest)))
                .toList();
    }

    // ── Update ─────────────────────────────────────────────────────────────

    @Transactional
    public PetResponse updatePet(Long id,
                                 UpdatePetRequest request,
                                 MultipartFile image,
                                 AuthenticatedUser shelter,
                                 HttpServletRequest httpRequest) {

        Pet pet = findPetById(id);
        assertShelterOwns(pet, shelter.getUserId());

        // Apply only non-null fields (partial update)
        if (request.getName()        != null) pet.setName(request.getName());
        if (request.getType()        != null) pet.setType(request.getType());
        if (request.getBreed()       != null) pet.setBreed(request.getBreed());
        if (request.getAgeMonths()   != null) pet.setAgeMonths(request.getAgeMonths());
        if (request.getGender()      != null) pet.setGender(request.getGender());
        if (request.getDescription() != null) pet.setDescription(request.getDescription());

        if (image != null && !image.isEmpty()) {
            // Delete the old image before storing the new one
            fileStorageService.delete(pet.getImagePath());
            pet.setImagePath(fileStorageService.store(image));
        }

        petRepository.save(pet);
        log.info("Shelter {} updated pet id={}", shelter.getUserId(), id);

        return petMapper.toResponse(pet, baseUrl(httpRequest));
    }

    // ── Delete ─────────────────────────────────────────────────────────────

    @Transactional
    public void deletePet(Long id, AuthenticatedUser caller) {
        Pet pet = findPetById(id);

        boolean isAdmin   = "ADMIN".equals(caller.getRole());
        boolean isOwner   = pet.getShelterId().equals(caller.getUserId());

        if (!isAdmin && !isOwner) {
            throw new AccessDeniedException(
                    "You do not have permission to delete this pet listing");
        }

        // Cannot delete a pet that is currently PENDING — there are open requests
        if (pet.getStatus() == PetStatus.PENDING && !isAdmin) {
            throw new BusinessRuleException(
                    "Cannot delete a pet with pending adoption requests. " +
                    "Reject all requests first or ask an admin.");
        }

        fileStorageService.delete(pet.getImagePath());
        petRepository.delete(pet);
        log.info("Pet id={} deleted by userId={}", id, caller.getUserId());
    }

    // ── Helpers ────────────────────────────────────────────────────────────

    public Pet findPetById(Long id) {
        return petRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pet", id));
    }

    private void assertShelterOwns(Pet pet, Long shelterId) {
        if (!pet.getShelterId().equals(shelterId)) {
            throw new AccessDeniedException(
                    "You do not have permission to modify this pet listing");
        }
    }

    private String baseUrl(HttpServletRequest request) {
        return request.getScheme() + "://" +
               request.getServerName() + ":" +
               request.getServerPort();
    }
}
