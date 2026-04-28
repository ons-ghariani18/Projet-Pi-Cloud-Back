package com.PodCarthage.FlexBidaya.DTO;

import lombok.*;
import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SimulationAnalyseDTO {

    private String     startupNom;
    private BigDecimal mrrInitial;
    private BigDecimal budgetInitial;
    private Integer    moisProjection;
    private BigDecimal burnRate;
    private Integer    runwayMois;
    private Integer    scoreSante;

    // Résultats des 3 scénarios
    private BigDecimal tresorerieFinaleBase;
    private BigDecimal tresorerieFinaleOptimiste;
    private BigDecimal tresorerieFinalesPessimiste;
    private BigDecimal fluxNetTotalBase;
    private BigDecimal variationPourcentageBase;
    private Integer    runwayDetectePessimiste;

    // Crédits
    private Integer    nbCredits;
    private BigDecimal totalFinancement;
    private BigDecimal tauxEndettement;
    private BigDecimal totalInterets;

    // Type d'analyse demandée
    private String     typeAnalyse; // "projection" | "amortissement" | "kpis"
}