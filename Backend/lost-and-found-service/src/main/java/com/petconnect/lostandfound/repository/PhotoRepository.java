package com.petconnect.lostandfound.repository;

import com.petconnect.lostandfound.entity.Photo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Persistence layer for {@link Photo}.
 */
public interface PhotoRepository extends JpaRepository<Photo, Long> {

    /** All photos belonging to a specific report. */
    List<Photo> findBySignalementId(Long signalementId);

    /** Count photos attached to a report (used to enforce a per-report limit). */
    long countBySignalementId(Long signalementId);
}
