package com.PodCarthage.FlexBidaya.DTO;

import lombok.*;
import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KpiStartupDTO {

    private Integer    startupId;
    private String     nom;
    private String     secteur;
    private String     stade;
    private String     statut;

    private BigDecimal mrr;
    private BigDecimal budgetInitial;

    private BigDecimal totalFinancement;
    private BigDecimal totalInterets;
    private BigDecimal tauxEndettement;
    private int        nbCredits;
}