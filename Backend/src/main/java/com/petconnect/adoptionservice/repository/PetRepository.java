package com.petconnect.adoptionservice.repository;

import com.petconnect.adoptionservice.entity.Pet;
import com.petconnect.adoptionservice.entity.enums.PetStatus;
import com.petconnect.adoptionservice.entity.enums.PetType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface PetRepository extends JpaRepository<Pet, Long>,
        JpaSpecificationExecutor<Pet> {

    /** All pets listed by a specific shelter. */
    List<Pet> findAllByShelterIdOrderByCreatedAtDesc(Long shelterId);

    /** Paginated browse — optional status filter. */
    Page<Pet> findByStatus(PetStatus status, Pageable pageable);

    /** Paginated browse — status and type filter. */
    Page<Pet> findByStatusAndType(PetStatus status, PetType type, Pageable pageable);

    /** Check ownership before allowing shelter edits. */
    boolean existsByIdAndShelterId(Long id, Long shelterId);
}
