package com.petconnect.lostandfound.repository;

import com.petconnect.lostandfound.entity.Signalement;
import com.petconnect.lostandfound.entity.StatutSignalement;
import com.petconnect.lostandfound.entity.TypeSignalement;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

/**
 * Persistence layer for {@link Signalement}.
 *
 * <p>Extends {@link JpaSpecificationExecutor} so that the service layer can
 * compose dynamic filter queries (type, espece, statut, keyword) using the
 * Specification API without hardcoding individual query methods.
 */
public interface SignalementRepository
        extends JpaRepository<Signalement, Long>,
                JpaSpecificationExecutor<Signalement> {

    /** All reports for a given user, paginated. */
    Page<Signalement> findByUtilisateurId(Long utilisateurId, Pageable pageable);

    /** Count open reports of a given type (useful for dashboard stats). */
    long countByTypeAndStatut(TypeSignalement type, StatutSignalement statut);
}
