package com.PodCarthage.FlexBidaya.Controller;

import com.PodCarthage.FlexBidaya.DTO.MergeConflictResolveRequest;
import com.PodCarthage.FlexBidaya.Entity.Branch;
import com.PodCarthage.FlexBidaya.Entity.Commit;
import com.PodCarthage.FlexBidaya.Entity.MergeSession;
import com.PodCarthage.FlexBidaya.Entity.VersionEntry;
import com.PodCarthage.FlexBidaya.Repository.BranchRepository;
import com.PodCarthage.FlexBidaya.Services.ConflictResolutionService;
import com.PodCarthage.FlexBidaya.Services.MergeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Slf4j
public class MergeController {

    private final MergeService              mergeService;
    private final ConflictResolutionService conflictResolutionService;
    private final BranchRepository          branchRepository;

    @PostMapping("/branches/{sourceId}/merge-into/{targetId}")
    public ResponseEntity<?> mergeInto(
            @PathVariable String sourceId,
            @PathVariable String targetId) {

        Branch source = mergeService.getBranch(sourceId);
        Branch target = mergeService.getBranch(targetId);

        Branch origin;

        if (source.getParentCommitId() != null) {
            Commit originCommit = mergeService
                    .findCommit(source.getParentCommitId())
                    .orElse(null);
            origin = mergeService.toOriginBranchOrEmpty(originCommit);

            log.info("[MERGE] MODE NORMAL source={} target={} ancestorCommit={}",
                    sourceId, targetId, source.getParentCommitId());

        } else {
            log.warn("[MERGE] MODE LEGACY parentCommitId null pour source={}", sourceId);

            Map<String, List<String>> originSnapshot = new LinkedHashMap<>();
            Map<String, List<String>> sourceSnap     = source.getBmcSnapshot();
            Map<String, List<String>> targetSnap     = target.getBmcSnapshot();

            for (String bloc : MergeService.FIXED_BLOCS) {
                List<String> s = mergeService.deduplicate(
                        sourceSnap.getOrDefault(bloc, List.of()));
                List<String> t = mergeService.deduplicate(
                        targetSnap.getOrDefault(bloc, List.of()));

                if (s.equals(t)) {
                    originSnapshot.put(bloc, new ArrayList<>(s));
                } else if (s.isEmpty()) {
                    originSnapshot.put(bloc, new ArrayList<>(t));
                } else if (t.isEmpty()) {
                    originSnapshot.put(bloc, new ArrayList<>(s));
                } else {
                    originSnapshot.put(bloc, List.of());
                }
            }

            origin = Branch.builder()
                    .id("origin-legacy")
                    .nom("origin")
                    .build();
            origin.setBmcSnapshot(originSnapshot);
        }

        var result = mergeService.merge(source, target, origin);

        log.info("[MERGE] hasConflicts={} conflictsCount={} conflictKeys={}",
                result.isHasConflicts(),
                result.getConflicts().size(),
                result.getConflicts().keySet());

        if (!result.isHasConflicts()) {
            Commit newCommit = mergeService.createCommit(result.getAutoMergedBlocs());
            target.setBmcSnapshot(mergeService.cloneSnapshot(result.getAutoMergedBlocs()));
            target.setParentCommitId(newCommit.getId());

            // ✅ Sauvegarder la version dans main après auto-merge
            if ("main".equals(target.getNom())) {
                int nextNum = target.getVersionHistory().size() + 1;

                target.addVersion(VersionEntry.builder()
                        .versionNumber(nextNum)
                        .mergedFromBranch(source.getNom())
                        .owner(source.getMembreId() != null ? source.getMembreId() : "—")
                        .commitId(newCommit.getId())
                        .mergedAt(LocalDateTime.now())
                        .build());

                log.info("[VERSION] v{} ajoutée à main ← branche='{}' (auto-merge)",
                        nextNum, source.getNom());
            }

            branchRepository.save(target);
            log.info("[MERGE] ✅ Auto-merge réussi commit={}", newCommit.getId());

            MergeSession session = conflictResolutionService.createSession(
                    source.getId(),
                    target.getId(),
                    result.getAutoMergedBlocs(),
                    result.getConflicts()
            );
            conflictResolutionService.markFinalized(session.getId());

            Map<String, Object> response = new LinkedHashMap<>();
            response.put("sessionId",         session.getId());
            response.put("hasConflicts",      false);
            response.put("autoResolvedBlocs", result.getAutoResolvedBlocNames());
            response.put("conflicts",         new LinkedHashMap<>());
            return ResponseEntity.ok(response);
        }

        log.info("[MERGE] ⚡ {} conflit(s) détecté(s) : {}",
                result.getConflicts().size(), result.getConflicts().keySet());

        MergeSession session = conflictResolutionService.createSession(
                source.getId(),
                target.getId(),
                result.getAutoMergedBlocs(),
                result.getConflicts()
        );

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("sessionId",         session.getId());
        response.put("hasConflicts",      true);
        response.put("autoResolvedBlocs", result.getAutoResolvedBlocNames());
        response.put("conflicts",         result.getConflicts());

        return ResponseEntity.ok(response);
    }

    @PostMapping("/merge/{sessionId}/resolve")
    public ResponseEntity<Branch> resolveConflict(
            @PathVariable String sessionId,
            @RequestBody MergeConflictResolveRequest request) {

        log.info("[RESOLVE] sessionId={} blocName={} choice={}",
                sessionId, request.getBlocName(), request.getChoice());

        Branch preview = conflictResolutionService.resolveConflict(
                sessionId,
                request.getBlocName(),
                request.getChoice(),
                request.getCustomTags()
        );
        return ResponseEntity.ok(preview);
    }

    @PostMapping("/merge/{sessionId}/finalize")
    public ResponseEntity<Branch> finalizeMerge(@PathVariable String sessionId) {
        log.info("[FINALIZE] sessionId={}", sessionId);
        Branch updated = conflictResolutionService.finalizeMerge(sessionId);
        return ResponseEntity.ok(updated);
    }
}