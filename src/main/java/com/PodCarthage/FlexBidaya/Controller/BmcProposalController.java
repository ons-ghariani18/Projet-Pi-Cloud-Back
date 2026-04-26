package com.PodCarthage.FlexBidaya.Controller;

import com.PodCarthage.FlexBidaya.DTO.ProposeRequest;
import com.PodCarthage.FlexBidaya.Entity.BmcProposal;
import com.PodCarthage.FlexBidaya.Interfaces.IBmcProposalService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bmc")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class BmcProposalController {

    private final IBmcProposalService proposalService;

    // ── Étape 7 — Membre propose une modification ──
    @PostMapping("/propose")
    public ResponseEntity<BmcProposal> propose(@RequestBody ProposeRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(proposalService.createProposal(request));
    }

    // ── Étape 8 — Toutes les propositions PENDING d'une startup ──
    @GetMapping("/proposals/{startupId}/pending")
    public ResponseEntity<List<BmcProposal>> getPending(@PathVariable Integer startupId) {
        return ResponseEntity.ok(proposalService.getPendingProposals(startupId));
    }

    // ── Toutes les propositions d'une startup (tous statuts) ──
    @GetMapping("/proposals/{startupId}/all")
    public ResponseEntity<List<BmcProposal>> getAll(@PathVariable Integer startupId) {
        return ResponseEntity.ok(proposalService.getAllProposals(startupId));
    }

    // ── Étape 9 — Approuver ──
    @PutMapping("/proposals/{id}/approve")
    public ResponseEntity<BmcProposal> approve(@PathVariable Long id) {
        return ResponseEntity.ok(proposalService.approveProposal(id));
    }

    // ── Étape 9 — Rejeter ──
    @PutMapping("/proposals/{id}/reject")
    public ResponseEntity<BmcProposal> reject(@PathVariable Long id) {
        return ResponseEntity.ok(proposalService.rejectProposal(id));
    }
}