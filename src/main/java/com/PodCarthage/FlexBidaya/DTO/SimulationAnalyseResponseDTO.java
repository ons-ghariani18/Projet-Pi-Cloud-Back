package com.PodCarthage.FlexBidaya.DTO;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SimulationAnalyseResponseDTO {

    private String diagnostic;      // État général en 1 phrase simple
    private String pointsForts;     // Ce qui va bien
    private String pointsFaibles;   // Ce qui est risqué
    private String conseil;         // Conseil concret et actionnable
    private String alertes;         // Alertes critiques si runway court etc.
    private String resumeSimple;    // Résumé en langage très simple (pour non-financiers)
}