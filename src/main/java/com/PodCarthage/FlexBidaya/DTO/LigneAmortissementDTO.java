package com.PodCarthage.FlexBidaya.DTO;

import lombok.*;
import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LigneAmortissementDTO {

    private int        mois;
    private BigDecimal annuite;
    private BigDecimal principal;
    private BigDecimal interets;
    private BigDecimal capitalRestant;
}