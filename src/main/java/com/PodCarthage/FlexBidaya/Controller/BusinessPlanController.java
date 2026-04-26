package com.PodCarthage.FlexBidaya.Controller;

import com.PodCarthage.FlexBidaya.DTO.BusinessPlanDTO;
import com.PodCarthage.FlexBidaya.Interfaces.IBusinessPlanService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/business-plans")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class BusinessPlanController {

    private final IBusinessPlanService businessPlanService;

    // ── POST /api/business-plans ───────────────────────────────────────────────
    @PostMapping
    public ResponseEntity<BusinessPlanDTO> create(@Valid @RequestBody BusinessPlanDTO dto) {
        BusinessPlanDTO created = businessPlanService.createBusinessPlan(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // ── GET /api/business-plans ────────────────────────────────────────────────
    @GetMapping
    public ResponseEntity<List<BusinessPlanDTO>> getAll() {
        return ResponseEntity.ok(businessPlanService.getAllBusinessPlans());
    }

    // ── GET /api/business-plans/{id} ──────────────────────────────────────────
    @GetMapping("/{id}")
    public ResponseEntity<BusinessPlanDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(businessPlanService.getBusinessPlanById(id));
    }

    // ── GET /api/business-plans/startup/{startupId} ───────────────────────────
    @GetMapping("/startup/{startupId}")
    public ResponseEntity<List<BusinessPlanDTO>> getByStartup(@PathVariable Long startupId) {
        return ResponseEntity.ok(businessPlanService.getBusinessPlansByStartupId(startupId));
    }

    // ── PUT /api/business-plans/{id} ──────────────────────────────────────────
    @PutMapping("/{id}")
    public ResponseEntity<BusinessPlanDTO> update(
            @PathVariable Long id,
            @Valid @RequestBody BusinessPlanDTO dto) {
        return ResponseEntity.ok(businessPlanService.updateBusinessPlan(id, dto));
    }

    // ── DELETE /api/business-plans/{id} ───────────────────────────────────────
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        businessPlanService.deleteBusinessPlan(id);
        return ResponseEntity.noContent().build();
    }

    // ── DELETE /api/business-plans/startup/{startupId} ────────────────────────
    @DeleteMapping("/startup/{startupId}")
    public ResponseEntity<Void> deleteByStartup(@PathVariable Long startupId) {
        businessPlanService.deleteBusinessPlansByStartupId(startupId);
        return ResponseEntity.noContent().build();
    }
}
