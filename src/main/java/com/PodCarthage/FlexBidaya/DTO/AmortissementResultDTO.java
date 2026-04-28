package com.PodCarthage.FlexBidaya.DTO;

import lombok.*;
import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AmortissementResultDTO {

    private Integer                     creditId;
    private String                      source;
    private BigDecimal                  montant;
    private BigDecimal                  tauxAnnuel;
    private int                         dureeMois;
    private BigDecimal                  annuiteMensuelle;
    private BigDecimal                  coutTotalInterets;
    private BigDecimal                  coutTotalCredit;
    private List<LigneAmortissementDTO> tableau;
}
