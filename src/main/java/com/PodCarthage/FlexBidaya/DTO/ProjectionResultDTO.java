package com.PodCarthage.FlexBidaya.DTO;

import lombok.*;
import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProjectionResultDTO {

    private Integer    startupId;
    private String     startupNom;
    private BigDecimal mrrInitial;
    private BigDecimal budgetInitial;
    private int        moisProjection;

    private ScenarioResultDTO pessimiste;
    private ScenarioResultDTO base;
    private ScenarioResultDTO optimiste;

    private BigDecimal burnRate;
    private int        runwayMois;
    private int        scoreSante;
}