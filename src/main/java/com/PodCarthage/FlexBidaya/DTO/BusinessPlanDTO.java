package com.PodCarthage.FlexBidaya.DTO;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BusinessPlanDTO {

    private Long id;
    private Long startupId;

    // ── Infrastructure ────────────────────────────────────────────────────────
    private String partenairesCles;
    private String activitesCles;
    private String ressourcesCles;

    // ── Valeur ────────────────────────────────────────────────────────────────
    private String propositionValeurs;

    // ── Clients ───────────────────────────────────────────────────────────────
    private String relationsClients;
    private String canauxDistribution;
    private String segmentsClients;

    // ── Finances ──────────────────────────────────────────────────────────────
    private String structuresCouts;
    private String fluxRevenus;
}