package com.PodCarthage.FlexBidaya.DTO;

import com.PodCarthage.FlexBidaya.Entity.Source;
import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StartupCreditDTO {

    @NotNull(message = "L'ID de la startup est obligatoire")
    @Min(value = 1)
    private Integer startupId;

    @NotNull(message = "Le montant est obligatoire")
    @DecimalMin(value = "0.01", message = "Le montant doit être positif")
    private BigDecimal montant;

    @NotNull(message = "Le taux d'intérêt est obligatoire")
    @DecimalMin(value = "0.00", message = "Le taux ne peut pas être négatif")
    @DecimalMax(value = "100.00", message = "Le taux ne peut pas dépasser 100%")
    private BigDecimal tauxInteret;

    @NotNull(message = "La durée est obligatoire")
    @Min(value = 1, message = "La durée minimum est 1 mois")
    @Max(value = 360, message = "La durée maximum est 360 mois")
    private Integer dureeMois;

    @NotNull(message = "La source est obligatoire")
    private Source source;
}