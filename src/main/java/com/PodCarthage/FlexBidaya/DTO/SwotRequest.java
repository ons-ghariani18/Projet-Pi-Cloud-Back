package com.PodCarthage.FlexBidaya.DTO;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class SwotRequest {

    @JsonProperty("startup_nom")
    private String startupNom;

    private String secteur;
    private String stade;

    @JsonProperty("type_client")
    private String typeClient;

    @JsonProperty("budget_initial")
    private Double budgetInitial;

    private Double mrr;

    @JsonProperty("proposition_valeurs")
    private String propositionValeurs;

    @JsonProperty("partenaires_cles")
    private String partenairesCles;

    @JsonProperty("activites_cles")
    private String activitesCles;

    @JsonProperty("ressources_cles")
    private String ressourcesCles;

    @JsonProperty("segments_clients")
    private String segmentsClients;

    @JsonProperty("canaux_distribution")
    private String canauxDistribution;

    @JsonProperty("relations_clients")
    private String relationsClients;

    @JsonProperty("flux_revenus")
    private String fluxRevenus;

    @JsonProperty("structures_couts")
    private String structuresCouts;
}