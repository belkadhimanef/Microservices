package com.petconnect.adoptionservice.repository;

import com.petconnect.adoptionservice.entity.AdoptionRequest;
import com.petconnect.adoptionservice.entity.enums.AdoptionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface AdoptionRequestRepository extends JpaRepository<AdoptionRequest, Long> {

    /** All requests submitted by a specific user. */
    List<AdoptionRequest> findAllByApplicantIdOrderByCreatedAtDesc(Long applicantId);

    /** All requests for a specific pet (shelter view). */
    List<AdoptionRequest> findAllByPetIdOrderByCreatedAtDesc(Long petId);

    /** All requests for a pet with a given status. */
    List<AdoptionRequest> findAllByPetIdAndStatus(Long petId, AdoptionStatus status);

    /** Check whether a user already has an active request for a pet. */
    boolean existsByPetIdAndApplicantIdAndStatusIn(
            Long petId, Long applicantId, List<AdoptionStatus> statuses);

    /** Reject all PENDING requests for a pet in one query (used after approval). */
    @Modifying
    @Query("UPDATE AdoptionRequest r SET r.status = com.petconnect.adoptionservice.entity.enums.AdoptionStatus.REJECTED " +
           "WHERE r.pet.id = :petId AND r.status = com.petconnect.adoptionservice.entity.enums.AdoptionStatus.PENDING " +
           "AND r.id <> :excludeId")
    void rejectAllPendingExcept(@Param("petId") Long petId,
                                @Param("excludeId") Long excludeId);

    /** Find a specific request ensuring the applicant owns it. */
    Optional<AdoptionRequest> findByIdAndApplicantId(Long id, Long applicantId);
}
