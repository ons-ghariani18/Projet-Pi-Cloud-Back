package com.PodCarthage.FlexBidaya.Controller;

import com.PodCarthage.FlexBidaya.Entity.Branch;
import com.PodCarthage.FlexBidaya.Entity.VersionEntry;
import com.PodCarthage.FlexBidaya.Repository.BranchRepository;
import com.PodCarthage.FlexBidaya.Services.BranchService;
import com.PodCarthage.FlexBidaya.Services.MergeService;
import com.PodCarthage.FlexBidaya.Entity.Commit;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/branches")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Slf4j
public class BranchController {

    private final BranchService    branchService;
    private final BranchRepository branchRepository;
    private final MergeService     mergeService;

    // ── Créer une nouvelle branche ────────────────────────────────────────────
    @PostMapping
    public ResponseEntity<Branch> createBranch(@RequestBody Map<String, String> body) {
        String startupIdStr = body.get("startup_id");
        Long startupId = (startupIdStr != null) ? Long.parseLong(startupIdStr) : null;

        return ResponseEntity.ok(branchService.createBranch(
                body.get("nom"),
                startupId,
                body.get("parent_branch_id")
        ));
    }

    // ── Lister toutes les branches ────────────────────────────────────────────
    @GetMapping
    public ResponseEntity<List<Branch>> getAllBranches() {
        return ResponseEntity.ok(branchService.getAllBranches());
    }

    // ── Lister les branches par startup ───────────────────────────────────────
    @GetMapping("/startup/{startupId}")
    public ResponseEntity<List<Branch>> getBranchesByStartup(@PathVariable Long startupId) {
        return ResponseEntity.ok(branchService.getBranchesByStartup(startupId));
    }

    // ── Récupérer une branche par ID ──────────────────────────────────────────
    @GetMapping("/{id}")
    public ResponseEntity<Branch> getBranch(@PathVariable String id) {
        return ResponseEntity.ok(branchService.getBranch(id));
    }

    // ── Historique des versions de main (par startupId) ───────────────────────
    @GetMapping("/startup/{startupId}/versions")
    public ResponseEntity<List<VersionEntry>> getVersionHistory(
            @PathVariable Long startupId) {

        Branch main = branchRepository
                .findByStartupIdAndNom(startupId, "main")
                .orElseThrow(() -> new RuntimeException(
                        "Branche main introuvable pour startupId=" + startupId));

        List<VersionEntry> history = main.getVersionHistory();
        // retourner du plus récent au plus ancien
        List<VersionEntry> reversed = new java.util.ArrayList<>(history);
        java.util.Collections.reverse(reversed);
        return ResponseEntity.ok(reversed);
    }

    // ── Modifier un bloc dans une branche ─────────────────────────────────────
    @PutMapping("/{id}/blocs/{blocName}")
    public ResponseEntity<Branch> updateBloc(
            @PathVariable String id,
            @PathVariable String blocName,
            @RequestBody Map<String, List<String>> body) {
        Branch updated = branchService.updateBloc(id, blocName, body.get("tags"));
        return ResponseEntity.ok(updated);
    }

    // ── Mettre à jour tout le snapshot ────────────────────────────────────────
    @PutMapping("/{id}/snapshot")
    public ResponseEntity<Branch> updateSnapshot(
            @PathVariable String id,
            @RequestBody Map<String, List<String>> snapshot) {

        Branch branch = branchService.getBranch(id);

        boolean allEmpty = snapshot == null ||
                snapshot.values().stream().allMatch(List::isEmpty);

        if (allEmpty) {
            log.warn("[SNAPSHOT] Snapshot vide reçu pour branche='{}' → ignoré",
                    branch.getNom());
            return ResponseEntity.ok(branch);
        }

        Map<String, List<String>> cleanSnapshot = mergeService.cloneSnapshot(snapshot);
        branch.setBmcSnapshot(cleanSnapshot);

        if ("main".equals(branch.getNom()) && branch.getStartupId() != null) {
            Commit commit = mergeService.createCommit(cleanSnapshot);
            branch.setParentCommitId(commit.getId());
            log.info("[SNAPSHOT] main mise à jour via snapshot, commit={}", commit.getId());
        }

        Branch saved = branchRepository.save(branch);
        log.info("[SNAPSHOT] branche='{}' snapshot mis à jour", branch.getNom());
        return ResponseEntity.ok(saved);
    }

    // ── Restaurer un commit ───────────────────────────────────────────────────
    @PostMapping("/{id}/restore/{commitId}")
    public ResponseEntity<Branch> restoreCommit(
            @PathVariable String id,
            @PathVariable String commitId) {

        Branch branch = branchService.getBranch(id);

        mergeService.findCommit(commitId).ifPresent(commit -> {
            branch.setBmcSnapshot(mergeService.cloneSnapshot(commit.getBmcSnapshot()));
            branch.setParentCommitId(commit.getId());
            branchRepository.save(branch);
            log.info("[RESTORE] branche='{}' restaurée sur commit={}", branch.getNom(), commitId);
        });

        return ResponseEntity.ok(branchService.getBranch(id));
    }

    // ── Migration one-shot ────────────────────────────────────────────────────
    @PostMapping("/sync-all-main")
    public ResponseEntity<String> syncAllMain() {
        branchRepository.findAll().stream()
                .filter(b -> "main".equals(b.getNom()) && b.getStartupId() != null)
                .forEach(b -> branchService.syncMainBranchWithBusinessPlan(b.getStartupId()));
        return ResponseEntity.ok("Toutes les branches 'main' synchronisées ✅");
    }
}