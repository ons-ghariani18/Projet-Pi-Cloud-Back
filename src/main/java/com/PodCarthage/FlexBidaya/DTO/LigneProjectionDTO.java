package com.PodCarthage.FlexBidaya.DTO;

import lombok.*;
import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LigneProjectionDTO {

    private int        mois;
    private BigDecimal mrr;
    private BigDecimal revenus;
    private BigDecimal remboursements;
    private BigDecimal charges;
    private BigDecimal fluxNet;
    private BigDecimal tresorerie;
}