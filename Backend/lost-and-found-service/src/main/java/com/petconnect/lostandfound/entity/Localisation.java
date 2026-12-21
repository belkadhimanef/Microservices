package com.petconnect.lostandfound.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

/**
 * Embeds geographic information for a {@link Signalement}.
 *
 * <p>Stored as a separate table so it can be replaced or extended independently
 * of the report itself (e.g. adding a city/country column later).  The
 * relationship is {@code @OneToOne} owned by {@link Signalement} via a
 * {@code localisation_id} FK column.
 */
@Entity
@Table(name = "localisations")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Localisation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false, length = 255)
    private String adresse;

    @Column
    private Double latitude;

    @Column
    private Double longitude;
}
