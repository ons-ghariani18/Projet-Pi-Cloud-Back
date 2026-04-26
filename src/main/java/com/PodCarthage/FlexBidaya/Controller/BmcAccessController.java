package com.PodCarthage.FlexBidaya.Controller;

import com.PodCarthage.FlexBidaya.DTO.BusinessPlanDTO;
import com.PodCarthage.FlexBidaya.Entity.StartupMembre;
import com.PodCarthage.FlexBidaya.Interfaces.IBusinessPlanService;
import com.PodCarthage.FlexBidaya.Interfaces.IInvitationService;
import com.PodCarthage.FlexBidaya.Repository.StartupMembreRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/bmc")
@RequiredArgsConstructor   // ← génère le constructeur avec TOUS les champs final
@CrossOrigin(origins = "*")
public class BmcAccessController {

    // ✅ Injection par constructeur (via @RequiredArgsConstructor)
    private final IInvitationService invitationService;
    private final IBusinessPlanService businessPlanService;
    private final StartupMembreRepository startupMembreRepository;
    private final com.PodCarthage.FlexBidaya.Interfaces.IBmcProposalService bmcProposalService;

    // ── GET /api/bmc/join?token=XXX ────────────────────────────────────────────
    @GetMapping("/join")
    public ResponseEntity<?> joinByToken(@RequestParam String token) {
        StartupMembre membre = invitationService.validateAndConsumeToken(token);
        return ResponseEntity.ok(Map.of(
                "membreId",   membre.getId(),
                "nomPrenom",  membre.getNomPrenom(),
                "role",       membre.getRole(),
                "statut",     membre.getStatutMembre(),
                "startupId",  membre.getStartup().getId(),
                "startupNom", membre.getStartup().getNom()
        ));
    }

    // ── GET /api/bmc/view?token=XXX ────────────────────────────────────────────
    @GetMapping("/view")
    public ResponseEntity<?> viewBmcByToken(@RequestParam String token) {

        // 1. Retrouver le membre via son token (instance.méthode)
        StartupMembre membre = startupMembreRepository.findByMagicToken(token)
                .orElseThrow(() -> new RuntimeException("Token invalide ou introuvable"));

        // 2. Vérifier expiration
        if (!membre.isTokenValid()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "Ce lien est expiré"));
        }

        // 3. Récupérer le BMC (instance.méthode)
        Long startupId = membre.getStartup().getId().longValue();
        List<BusinessPlanDTO> plans = businessPlanService.getBusinessPlansByStartupId(startupId);

        if (plans.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Aucun BMC trouvé pour cette startup"));
        }

        return ResponseEntity.ok(plans.get(0));
    }

    @GetMapping("/proposals")
    public ResponseEntity<?> viewProposalsByToken(@RequestParam String token) {
        StartupMembre membre = startupMembreRepository.findByMagicToken(token)
                .orElseThrow(() -> new RuntimeException("Token invalide"));
        
        if (!membre.isTokenValid()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "Lien expiré"));
        }

        return ResponseEntity.ok(bmcProposalService.getAllProposals(membre.getStartup().getId()));
    }
}