package com.PodCarthage.FlexBidaya.DTO;

import com.PodCarthage.FlexBidaya.Entity.Source;
import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreditSimulationDTO {

    // Pas de startupId : le crédit appartient au contexte de la simulation uniquement

    @NotNull(message = "Le montant est obligatoire")
    @DecimalMin(value = "0.01", message = "Le montant doit être positif")
    private BigDecimal montant;

    @NotNull(message = "Le taux d'intérêt est obligatoire")
    @DecimalMin(value = "0.00")
    @DecimalMax(value = "100.00")
    private BigDecimal tauxInteret;

    @NotNull(message = "La durée est obligatoire")
    @Min(value = 1)
    @Max(value = 360)
    private Integer dureeMois;

    private Source source; // optionnel pour la simulation
}