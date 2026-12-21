package com.petconnect.lostandfound.service;

import com.petconnect.lostandfound.dto.SignalementFilterRequest;
import com.petconnect.lostandfound.entity.Signalement;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

/**
 * Builds a JPA {@link Specification} from a {@link SignalementFilterRequest}.
 *
 * <p>Each non-null filter field generates one predicate.  All predicates are
 * combined with AND so callers can stack any combination of filters.
 */
public final class SignalementSpecification {

    private SignalementSpecification() {}

    public static Specification<Signalement> from(SignalementFilterRequest filter) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (filter.getType() != null) {
                predicates.add(cb.equal(root.get("type"), filter.getType()));
            }

            if (filter.getStatut() != null) {
                predicates.add(cb.equal(root.get("statut"), filter.getStatut()));
            }

            if (filter.getEspece() != null && !filter.getEspece().isBlank()) {
                predicates.add(cb.like(
                        cb.lower(root.get("espece")),
                        "%" + filter.getEspece().toLowerCase() + "%"));
            }

            if (filter.getKeyword() != null && !filter.getKeyword().isBlank()) {
                String pattern = "%" + filter.getKeyword().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("nomAnimal")),   pattern),
                        cb.like(cb.lower(root.get("description")), pattern)
                ));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
