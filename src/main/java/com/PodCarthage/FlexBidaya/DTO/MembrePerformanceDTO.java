package com.PodCarthage.FlexBidaya.DTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MembrePerformanceDTO {
    private Integer membreId;
    private String nomPrenom;
    private String role;
    private Integer totalPropositions;
    private Integer totalApproved;
    private Integer totalRejected;
    private Double tauxApprobation;
    private Double tempsAvantPremiereAction;
    private Double fenetreTotaleHeures;
    private Double pctFenetreUtilisee;
    private Double scoreGlobal;
    private String niveauEngagement;
}
