package com.petconnect.lostandfound.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * Represents one uploaded image attached to a {@link Signalement}.
 *
 * <p>The actual file lives on disk; this entity stores only the relative path
 * (or public URL) so the file can be served without hitting the database for
 * content delivery.  The relationship is {@code @ManyToOne} to
 * {@link Signalement}, meaning many photos can belong to one report.
 */
@Entity
@Table(name = "photos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Photo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Publicly accessible URL or relative path to the stored image file. */
    @Column(nullable = false, length = 500)
    private String url;

    @CreationTimestamp
    @Column(name = "date_ajout", nullable = false, updatable = false)
    private LocalDateTime dateAjout;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "signalement_id", nullable = false)
    private Signalement signalement;
}
