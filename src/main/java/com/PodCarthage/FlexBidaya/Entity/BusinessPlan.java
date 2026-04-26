package com.PodCarthage.FlexBidaya.Entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Entity
@Table(name = "business_plan")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BusinessPlan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "startup_id", nullable = false)
    private Long startupId;

    // ── Bloc gauche : Infrastructure ───────────────────────────────────────────

    @Column(name = "partenaires_cles", columnDefinition = "TEXT")
    private String partenairesCles;

    @Column(name = "activites_cles", columnDefinition = "TEXT")
    private String activitesCles;

    @Column(name = "ressources_cles", columnDefinition = "TEXT")
    private String ressourcesCles;

    // ── Bloc centre : Valeur ───────────────────────────────────────────────────

    @NotBlank(message = "La proposition de valeurs est obligatoire")
    @Column(name = "proposition_valeurs", columnDefinition = "TEXT", nullable = false)
    private String propositionValeurs;

    // ── Bloc droit : Clients ───────────────────────────────────────────────────

    @Column(name = "relations_clients", columnDefinition = "TEXT")
    private String relationsClients;

    @Column(name = "canaux_distribution", columnDefinition = "TEXT")
    private String canauxDistribution;

    @Column(name = "segments_clients", columnDefinition = "TEXT")
    private String segmentsClients;

    // ── Bloc bas ───────────────────────────────────────────────────────────────

    @Column(name = "structures_couts", columnDefinition = "TEXT")
    private String structuresCouts;

    @Column(name = "flux_revenus", columnDefinition = "TEXT")
    private String fluxRevenus;
}