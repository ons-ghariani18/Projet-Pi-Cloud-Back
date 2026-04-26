package com.PodCarthage.FlexBidaya.Services;

import com.PodCarthage.FlexBidaya.DTO.BlocConflict;
import com.PodCarthage.FlexBidaya.DTO.MergeResult;
import com.PodCarthage.FlexBidaya.Entity.Branch;
import com.PodCarthage.FlexBidaya.Entity.Commit;
import com.PodCarthage.FlexBidaya.Repository.BranchRepository;
import com.PodCarthage.FlexBidaya.Repository.CommitRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class MergeService {

    public static final List<String> FIXED_BLOCS = List.of(
            "Segments clients",
            "Proposition de valeur",
            "Canaux",
            "Relations clients",
            "Flux de revenus",
            "Ressources clés",
            "Activités clés",
            "Partenaires clés",
            "Structure de coûts"
    );

    private final BranchRepository branchRepository;
    private final CommitRepository commitRepository;

    // ─────────────────────────────────────────────
    // MERGE THREE-WAY
    // ─────────────────────────────────────────────

    public MergeResult merge(Branch source, Branch target, Branch origin) {
        Map<String, List<String>> autoMerged = new LinkedHashMap<>();
        Map<String, BlocConflict> conflicts  = new LinkedHashMap<>();

        for (String bloc : FIXED_BLOCS) {
            List<String> originTags = deduplicate(safe(origin.getBloc(bloc)));
            List<String> mainTags   = deduplicate(safe(target.getBloc(bloc)));
            List<String> sourceTags = deduplicate(safe(source.getBloc(bloc)));

            boolean mainChanged   = !sameTags(mainTags,   originTags);
            boolean sourceChanged = !sameTags(sourceTags, originTags);

            log.debug("[THREE-WAY] bloc='{}' originTags={} mainTags={} sourceTags={} " +
                            "mainChanged={} sourceChanged={}",
                    bloc, originTags, mainTags, sourceTags, mainChanged, sourceChanged);

            if (!mainChanged && !sourceChanged) {
                // Aucun changement → garder origin
                autoMerged.put(bloc, originTags);

            } else if (mainChanged && !sourceChanged) {
                // Seul main a changé → garder main
                autoMerged.put(bloc, mainTags);

            } else if (!mainChanged) {
                // Seul source a changé → prendre source
                autoMerged.put(bloc, sourceTags);

            } else if (sameTags(mainTags, sourceTags)) {
                // Les deux ont fait le même changement → pas de conflit
                autoMerged.put(bloc, mainTags);

            } else {
                // Divergence réelle → conflit
                log.info("[THREE-WAY] CONFLIT détecté sur bloc='{}'", bloc);
                conflicts.put(bloc, BlocConflict.builder()
                        .blocName(bloc)
                        .mainTags(new ArrayList<>(mainTags))
                        .sourceTags(new ArrayList<>(sourceTags))
                        .originTags(new ArrayList<>(originTags))
                        .build());
            }
        }

        log.info("[MERGE] Résultat: autoMerged={} conflicts={}",
                autoMerged.keySet(), conflicts.keySet());

        return MergeResult.builder()
                .hasConflicts(!conflicts.isEmpty())
                .autoMergedBlocs(autoMerged)
                .conflicts(conflicts)
                .build();
    }

    // ─────────────────────────────────────────────
    // UTILITAIRES BRANCHES & COMMITS
    // ─────────────────────────────────────────────

    public Branch getBranch(String branchId) {
        return branchRepository.findById(branchId)
                .orElseThrow(() -> new RuntimeException("Branch introuvable: " + branchId));
    }

    public Optional<Commit> findCommit(String commitId) {
        if (commitId == null || commitId.isBlank()) return Optional.empty();
        return commitRepository.findById(commitId);
    }

    // ✅ saveBranch() conservé pour compatibilité mais NE PAS utiliser
    //    pour main après merge — utiliser branchRepository.save() directement
    public void saveBranch(Branch branch) {
        branchRepository.save(branch); // ✅ FIX : direct, sans cloneBranch()
    }

    // ✅ Nouveau : save direct explicite
    public void saveBranchDirect(Branch branch) {
        branchRepository.save(branch);
    }

    public Commit createCommit(Map<String, List<String>> snapshot) {
        Commit commit = Commit.builder()
                .id(UUID.randomUUID().toString())
                .bmcSnapshot(cloneSnapshot(snapshot))
                .build();
        return commitRepository.save(commit);
    }

    public Branch toOriginBranchOrEmpty(Commit commit) {
        return Branch.builder()
                .id(commit != null ? commit.getId() : "origin-empty")
                .nom("origin")
                .parentCommitId(null)
                .bmcSnapshot(commit != null
                        ? cloneSnapshot(commit.getBmcSnapshot())
                        : emptySnapshot())
                .build();
    }

    // ─────────────────────────────────────────────
    // SNAPSHOT HELPERS
    // ─────────────────────────────────────────────

    public Map<String, List<String>> cloneSnapshot(Map<String, List<String>> snapshot) {
        Map<String, List<String>> copy = new LinkedHashMap<>();
        for (String bloc : FIXED_BLOCS) {
            List<String> val = snapshot != null ? snapshot.get(bloc) : null;
            copy.put(bloc, deduplicate(val != null ? val : List.of()));
        }
        return copy;
    }

    public Map<String, List<String>> emptySnapshot() {
        Map<String, List<String>> empty = new LinkedHashMap<>();
        for (String bloc : FIXED_BLOCS) empty.put(bloc, new ArrayList<>());
        return empty;
    }

    // ─────────────────────────────────────────────
    // TAG HELPERS
    // ─────────────────────────────────────────────

    public List<String> deduplicate(List<String> tags) {
        if (tags == null) return new ArrayList<>();
        List<String> deduped = new ArrayList<>();
        Set<String> seen = new HashSet<>();

        for (String tag : tags) {
            if (tag == null) continue;
            String trimmedTag = tag.trim();

            List<String> parts;
            if (trimmedTag.contains(";")) {
                parts = Arrays.stream(trimmedTag.split(";"))
                        .map(String::trim)
                        .filter(s -> !s.isEmpty())
                        .collect(Collectors.toList());
            } else if (trimmedTag.contains(",")) {
                parts = Arrays.stream(trimmedTag.split(","))
                        .map(String::trim)
                        .filter(s -> !s.isEmpty())
                        .collect(Collectors.toList());
            } else {
                parts = trimmedTag.isEmpty() ? List.of() : List.of(trimmedTag);
            }

            for (String part : parts) {
                String value = part.trim();
                if (!value.isEmpty() && seen.add(normalize(value))) {
                    deduped.add(value);
                }
            }
        }
        return deduped;
    }

    private boolean sameTags(List<String> a, List<String> b) {
        return normalizeSet(a).equals(normalizeSet(b));
    }

    private Set<String> normalizeSet(List<String> tags) {
        Set<String> set = new HashSet<>();
        if (tags == null) return set;
        for (String tag : tags) {
            if (tag == null) continue;
            for (String part : deduplicate(List.of(tag))) {
                set.add(normalize(part));
            }
        }
        return set;
    }

    private String normalize(String v) {
        return v.trim().toLowerCase(Locale.ROOT);
    }

    private List<String> safe(List<String> tags) {
        return tags == null ? List.of() : tags;
    }
}