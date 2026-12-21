package com.petconnect.adoptionservice.entity;

import com.petconnect.adoptionservice.entity.enums.PetGender;
import com.petconnect.adoptionservice.entity.enums.PetStatus;
import com.petconnect.adoptionservice.entity.enums.PetType;
import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * A pet listed for adoption by a shelter.
 *
 * <p>{@code shelterId} references the User Service's user ID of the shelter
 * that owns this listing — stored as a plain field, no JPA foreign key to
 * the User Service database.
 */
@Entity
@Table(name = "pets")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Pet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false, length = 100)
    private String name;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PetType type;

    @Column(length = 100)
    private String breed;

    @Min(0)
    @Column
    private Integer ageMonths;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private PetGender gender;

    @Size(max = 1000)
    @Column(length = 1000)
    private String description;

    /**
     * Relative path under the uploads directory, e.g. "uploads/abc123.jpg".
     * Served via /api/pets/images/{filename}.
     */
    @Column(name = "image_path")
    private String imagePath;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private PetStatus status = PetStatus.AVAILABLE;

    /**
     * User ID of the shelter that created this listing.
     * Sourced from the JWT — not a foreign key to the User Service.
     */
    @NotNull
    @Column(name = "shelter_id", nullable = false)
    private Long shelterId;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "pet", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<AdoptionRequest> adoptionRequests = new ArrayList<>();
}
