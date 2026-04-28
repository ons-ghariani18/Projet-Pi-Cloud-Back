package com.PodCarthage.FlexBidaya.Services;

import com.PodCarthage.FlexBidaya.DTO.BlocConflict;
import com.PodCarthage.FlexBidaya.Entity.Branch;
import com.PodCarthage.FlexBidaya.Entity.Commit;
import com.PodCarthage.FlexBidaya.Entity.MergeSession;
import com.PodCarthage.FlexBidaya.Entity.VersionEntry;
import com.PodCarthage.FlexBidaya.Repository.BranchRepository;
import com.PodCarthage.FlexBidaya.Repository.MergeSessionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class ConflictResolutionService {

    private final MergeService           mergeService;
    private final MergeSessionRepository mergeSessionRepository;
    private final BranchRepository       branchRepository;

    // ─────────────────────────────────────────────
    // CRÉER SESSION
    // ─────────────────────────────────────────────

    public MergeSession createSession(
            String sourceBranchId,
            String targetBranchId,
            Map<String, List<String>> autoResolved,
            Map<String, BlocConflict> conflicts) {

        MergeSession session = new MergeSession();
        session.setId(UUID.randomUUID().toString());
        session.setSourceBranchId(sourceBranchId);
        session.setTargetBranchId(targetBranchId);
        session.setFinalized(false);
        session.setResolvedBlocs(new LinkedHashMap<>(autoResolved));
        session.setPendingConflicts(new LinkedHashMap<>(conflicts));

        return mergeSessionRepository.save(session);
    }

    // ─────────────────────────────────────────────
    // MARQUER FINALISÉ (merge sans conflit)
    // ─────────────────────────────────────────────

    public void markFinalized(String sessionId) {
        MergeSession session = getSession(sessionId);
        session.setFinalized(true);
        mergeSessionRepository.save(session);
    }

    // ─────────────────────────────────────────────
    // RÉSOUDRE UN CONFLIT (un bloc à la fois)
    // ─────────────────────────────────────────────

    public Branch resolveConflict(
            String sessionId,
            String blocName,
            ResolutionChoice choice,
            List<String> customTags) {

        MergeSession session = getSession(sessionId);

        if (session.isFinalized()) {
            throw new RuntimeException("Cette session de merge est déjà finalisée.");
        }

        BlocConflict conflict = session.getPendingConflicts().get(blocName);
        if (conflict == null) {
            throw new RuntimeException("Aucun conflit en attente pour le bloc: " + blocName);
        }

        List<String> resolved = switch (choice) {
            case KEEP_MAIN   -> mergeService.deduplicate(conflict.getMainTags());
            case KEEP_SOURCE -> mergeService.deduplicate(conflict.getSourceTags());
            case COMBINE     -> combine(conflict.getMainTags(), conflict.getSourceTags());
            case CUSTOM      -> mergeService.deduplicate(
                    customTags == null ? List.of() : customTags);
        };

        Map<String, List<String>> resolvedBlocs = session.getResolvedBlocs();
        resolvedBlocs.put(blocName, resolved);
        session.setResolvedBlocs(resolvedBlocs);

        Map<String, BlocConflict> pending = session.getPendingConflicts();
        pending.remove(blocName);
        session.setPendingConflicts(pending);

        mergeSessionRepository.save(session);

        log.info("[RESOLVE] bloc='{}' choice={} resolved={}", blocName, choice, resolved);

        Branch target = mergeService.getBranch(session.getTargetBranchId());
        Branch preview = new Branch();
        preview.setId(target.getId());
        preview.setNom(target.getNom());
        preview.setParentCommitId(target.getParentCommitId());
        preview.setBmcSnapshot(mergeService.cloneSnapshot(session.getResolvedBlocs()));
        return preview;
    }

    // ─────────────────────────────────────────────
    // FINALISER
    // ─────────────────────────────────────────────

    public Branch finalizeMerge(String sessionId) {
        MergeSession session = getSession(sessionId);

        if (session.isFinalized()) {
            throw new RuntimeException("Cette session de merge est déjà finalisée.");
        }
        if (!session.getPendingConflicts().isEmpty()) {
            throw new RuntimeException(
                    "Impossible de finaliser — conflits restants sur : "
                            + session.getPendingConflicts().keySet());
        }

        log.info("[FINALIZE] sessionId={}", sessionId);
        log.info("[FINALIZE] resolvedBlocs keys  : {}", session.getResolvedBlocs().keySet());
        log.info("[FINALIZE] resolvedBlocs values: {}", session.getResolvedBlocs());

        Branch target = mergeService.getBranch(session.getTargetBranchId());
        Commit commit = mergeService.createCommit(session.getResolvedBlocs());

        target.setBmcSnapshot(mergeService.cloneSnapshot(session.getResolvedBlocs()));
        target.setParentCommitId(commit.getId());

        // ✅ Sauvegarder la version dans main après chaque merge
        if ("main".equals(target.getNom())) {
            Branch source   = mergeService.getBranch(session.getSourceBranchId());
            int    nextNum  = target.getVersionHistory().size() + 1;

            target.addVersion(VersionEntry.builder()
                    .versionNumber(nextNum)
                    .mergedFromBranch(source.getNom())
                    .owner(source.getMembreId() != null ? source.getMembreId() : "—")
                    .commitId(commit.getId())
                    .mergedAt(LocalDateTime.now())
                    .build());

            log.info("[VERSION] v{} ajoutée à main ← branche='{}'",
                    nextNum, source.getNom());
        }

        branchRepository.save(target);

        log.info("[FINALIZE] ✅ target='{}' mis à jour, commit={}",
                target.getNom(), commit.getId());

        session.setFinalized(true);
        mergeSessionRepository.save(session);

        return target;
    }

    // ─────────────────────────────────────────────
    // HELPERS
    // ─────────────────────────────────────────────

    public MergeSession getSession(String sessionId) {
        return mergeSessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException(
                        "Merge session introuvable: " + sessionId));
    }

    private List<String> combine(List<String> mainTags, List<String> sourceTags) {
        List<String> merged = new ArrayList<>();
        if (mainTags   != null) merged.addAll(mainTags);
        if (sourceTags != null) merged.addAll(sourceTags);
        return mergeService.deduplicate(merged);
    }
}