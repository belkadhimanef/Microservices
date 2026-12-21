package com.petconnect.lostandfound.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Core aggregate of the Lost &amp; Found domain.
 *
 * <p>Relationships:
 * <ul>
 *   <li>One Signalement → one {@link Localisation} (cascade all, orphan removal).</li>
 *   <li>One Signalement → many {@link Photo}s (mapped by the Photo side).</li>
 * </ul>
 *
 * <p>{@code utilisateurId} is a plain Long reference to the User Service's
 * user ID – no JPA join, no duplicate User table.
 */
@Entity
@Table(name = "signalements")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Signalement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** ID of the user who created this report – sourced from the JWT, never from the request body. */
    @NotNull
    @Column(name = "utilisateur_id", nullable = false)
    private Long utilisateurId;

    @NotBlank
    @Column(name = "nom_animal", nullable = false, length = 100)
    private String nomAnimal;

    @NotBlank
    @Column(nullable = false, length = 100)
    private String espece;

    @Column(columnDefinition = "TEXT")
    private String description;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private TypeSignalement type;

    @CreationTimestamp
    @Column(name = "date_signalement", nullable = false, updatable = false)
    private LocalDateTime dateSignalement;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    @Builder.Default
    private StatutSignalement statut = StatutSignalement.OPEN;

    @Column(length = 255)
    private String contact;

    /**
     * Geographic location of the sighting or last-known location.
     * Cascade ensures the Localisation row is created/updated/deleted
     * alongside its parent Signalement.
     */
    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @JoinColumn(name = "localisation_id")
    private Localisation localisation;

    /**
     * Photos attached to this report.  Mapped by the Photo entity so that
     * adding/removing photos does not require touching this collection directly
     * via cascade – we manage it through PhotoService.
     */
    @OneToMany(mappedBy = "signalement", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    private List<Photo> photos = new ArrayList<>();
}
