package com.PodCarthage.FlexBidaya.Controller;

import com.PodCarthage.FlexBidaya.DTO.MembrePerformanceDTO;
import com.PodCarthage.FlexBidaya.Entity.StartupMembre;
import com.PodCarthage.FlexBidaya.Services.MembrePerformanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/membres")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class MembrePerformanceController {

    private final MembrePerformanceService membrePerformanceService;

    @GetMapping("/performance/{startupId}")
    public ResponseEntity<List<MembrePerformanceDTO>> getPerformanceByStartup(@PathVariable Integer startupId) {
        return ResponseEntity.ok(membrePerformanceService.getPerformanceByStartup(startupId));
    }

    @PutMapping("/{id}/suspendre")
    public ResponseEntity<StartupMembre> suspendre(@PathVariable Integer id) {
        return ResponseEntity.ok(membrePerformanceService.suspendreMembre(id));
    }

    @PutMapping("/{id}/revoquer")
    public ResponseEntity<StartupMembre> revoquer(@PathVariable Integer id) {
        return ResponseEntity.ok(membrePerformanceService.revoquerMembre(id));
    }

    @PostMapping("/{id}/relancer")
    public ResponseEntity<StartupMembre> relancer(@PathVariable Integer id) {
        return ResponseEntity.ok(membrePerformanceService.relancerMembre(id));
    }
}
