package com.PodCarthage.FlexBidaya.DTO;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProjectionParamsDTO {

    @Min(value = 1, message = "La durée minimum est 1 mois")
    @Max(value = 60, message = "La durée maximum est 60 mois")
    private Integer moisProjection;

    @DecimalMin(value = "0.00", message = "Les charges ne peuvent pas être négatives")
    private BigDecimal chargesFixesMensuelles;

    @DecimalMin(value = "0.00", message = "L'investissement ne peut pas être négatif")
    private BigDecimal investissementMensuel;

    // ← Crédits envoyés depuis le localStorage du frontend
    @Valid
    private List<CreditSimulationDTO> credits;
}