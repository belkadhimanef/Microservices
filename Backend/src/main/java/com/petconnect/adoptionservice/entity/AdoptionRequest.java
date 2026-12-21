package com.petconnect.adoptionservice.entity;

import com.petconnect.adoptionservice.entity.enums.AdoptionStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * An adoption request submitted by a USER for a specific Pet.
 *
 * <p>{@code applicantId} is the userId from the JWT claim.
 * No JPA relationship is created to the User Service database.
 */
@Entity
@Table(
    name = "adoption_requests",
    uniqueConstraints = @UniqueConstraint(
        name = "uk_request_pet_applicant",
        columnNames = {"pet_id", "applicant_id"}
    )
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AdoptionRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pet_id", nullable = false)
    private Pet pet;

    /**
     * User ID of the applicant — sourced from the JWT, not a FK to User Service.
     */
    @NotNull
    @Column(name = "applicant_id", nullable = false)
    private Long applicantId;

    @Size(max = 500)
    @Column(length = 500)
    private String message;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private AdoptionStatus status = AdoptionStatus.PENDING;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
