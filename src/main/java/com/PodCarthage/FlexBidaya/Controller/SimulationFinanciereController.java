package com.PodCarthage.FlexBidaya.Controller;

import com.PodCarthage.FlexBidaya.DTO.*;
import com.PodCarthage.FlexBidaya.Services.SimulationAiServiceImpl;
import com.PodCarthage.FlexBidaya.Services.SimulationFinanciereService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/simulation")
@RequiredArgsConstructor
@Tag(name = "Simulation Financière", description = "Projection de trésorerie et amortissement — crédits depuis localStorage")
public class SimulationFinanciereController {

    private final SimulationFinanciereService simulationService;
    private final SimulationAiServiceImpl     simulationAiService;

    // ───────────────────────────────────────────────────────────
    //  1. KPIs GLOBAUX
    //  POST /api/simulation/kpis/{startupId}
    // ───────────────────────────────────────────────────────────
    @PostMapping("/kpis/{startupId}")
    @PreAuthorize("hasRole('ROLE_ENTREPRENEUR') or hasRole('ROLE_ADMIN')")
    @Operation(
            summary = "KPIs financiers d'une startup",
            description = "Les crédits sont envoyés depuis le localStorage du frontend dans le body."
    )
    public ResponseEntity<KpiStartupDTO> getKpisStartup(
            @PathVariable @NotNull @Min(1) Integer startupId,
            @RequestBody(required = false) List<@Valid CreditSimulationDTO> credits) {
        return ResponseEntity.ok(simulationService.getKpisStartup(startupId, credits));
    }

    // ───────────────────────────────────────────────────────────
    //  2. AMORTISSEMENTS DE TOUS LES CRÉDITS D'UNE STARTUP
    //  POST /api/simulation/amortissement/{startupId}
    // ───────────────────────────────────────────────────────────
    @PostMapping("/amortissement/{startupId}")
    @PreAuthorize("hasRole('ROLE_ENTREPRENEUR') or hasRole('ROLE_ADMIN')")
    @Operation(
            summary = "Tableaux d'amortissement des crédits depuis localStorage",
            description = "Les crédits sont envoyés depuis le localStorage du frontend dans le body."
    )
    public ResponseEntity<List<AmortissementResultDTO>> getAmortissements(
            @PathVariable @NotNull @Min(1) Integer startupId,
            @RequestBody(required = false) List<@Valid CreditSimulationDTO> credits) {
        return ResponseEntity.ok(simulationService.calculerAmortissements(startupId, credits));
    }

    // ───────────────────────────────────────────────────────────
    //  3. PROJECTION DE TRÉSORERIE (3 scénarios)
    //  POST /api/simulation/projection/{startupId}
    // ───────────────────────────────────────────────────────────
    @PostMapping("/projection/{startupId}")
    @PreAuthorize("hasRole('ROLE_ENTREPRENEUR') or hasRole('ROLE_ADMIN')")
    @Operation(
            summary = "Simulation de projection de trésorerie",
            description = "Les crédits sont inclus dans le body (champ 'credits') depuis le localStorage."
    )
    public ResponseEntity<ProjectionResultDTO> projeterTresorerie(
            @PathVariable @NotNull @Min(1) Integer startupId,
            @Valid @RequestBody ProjectionParamsDTO params) {
        return ResponseEntity.ok(simulationService.projeterTresorerie(startupId, params));
    }

    // ───────────────────────────────────────────────────────────
    //  4. ANALYSE IA — Explication simple des résultats
    //  POST /api/simulation/analyser-ia
    // ───────────────────────────────────────────────────────────
    @PostMapping("/analyser-ia")
    @PreAuthorize("hasRole('ROLE_ENTREPRENEUR') or hasRole('ROLE_ADMIN')")
    @Operation(
            summary = "Analyse IA des résultats de simulation",
            description = "Ollama analyse les résultats et explique en langage simple pour l'entrepreneur."
    )
    public ResponseEntity<SimulationAnalyseResponseDTO> analyserAvecIA(
            @Valid @RequestBody SimulationAnalyseDTO data) {
        return ResponseEntity.ok(simulationAiService.analyserSimulation(data));
    }
}
