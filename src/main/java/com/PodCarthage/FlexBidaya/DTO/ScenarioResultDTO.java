package com.PodCarthage.FlexBidaya.DTO;

import lombok.*;
import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ScenarioResultDTO {

    private BigDecimal               tresorerieFinale;
    private BigDecimal               mrrFinal;
    private BigDecimal               fluxNetTotal;
    private BigDecimal               variationPourcentage;
    private Integer                  runwayDetecteMois;
    private List<LigneProjectionDTO> lignes;
}
