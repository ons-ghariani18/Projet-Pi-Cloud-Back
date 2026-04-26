// com.PodCarthage.FlexBidaya.DTO.CanvasSuggestionResponseDTO.java
package com.PodCarthage.FlexBidaya.DTO;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class CanvasSuggestionResponseDTO {

    // Ces clés correspondent EXACTEMENT à ce que retourne Ollama en JSON
    @JsonProperty("partenaires_cles")
    private List<String> partenairesCles;

    @JsonProperty("activites_cles")
    private List<String> activitesCles;

    @JsonProperty("ressources_cles")
    private List<String> ressourcesCles;

    @JsonProperty("proposition_valeurs")
    private List<String> propositionValeurs;

    @JsonProperty("relations_clients")
    private List<String> relationsClients;

    @JsonProperty("canaux_distribution")
    private List<String> canauxDistribution;

    @JsonProperty("segments_clients")
    private List<String> segmentsClients;

    @JsonProperty("structures_couts")
    private List<String> structuresCouts;

    @JsonProperty("flux_revenus")
    private List<String> fluxRevenus;

    // Méta-infos ajoutées par le service (pas par l'IA)
    private String secteur;
    private String stade;
    private String typeClient;
}