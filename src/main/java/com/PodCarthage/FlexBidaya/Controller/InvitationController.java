package com.PodCarthage.FlexBidaya.Controller;


import com.PodCarthage.FlexBidaya.DTO.InviteMembreRequest;
import com.PodCarthage.FlexBidaya.Entity.StartupMembre;
import com.PodCarthage.FlexBidaya.Interfaces.IInvitationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/startups")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")

public class InvitationController {

    private final IInvitationService invitationService;

    // ── Étape 2 — Inviter un membre ──
    @PostMapping("/{startupId}/membres")
    public ResponseEntity<StartupMembre> inviteMembre(
            @PathVariable Integer startupId,
            @RequestBody InviteMembreRequest request) {
        StartupMembre membre = invitationService.inviteMembre(startupId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(membre);
    }

    // ── Lister les membres d'une startup ──
    @GetMapping("/{startupId}/membres")
    public ResponseEntity<List<StartupMembre>> getMembres(
            @PathVariable Integer startupId) {
        return ResponseEntity.ok(invitationService.getMembresByStartup(startupId));
    }
}
