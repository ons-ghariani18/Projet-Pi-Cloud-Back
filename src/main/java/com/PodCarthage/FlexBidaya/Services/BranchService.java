package com.PodCarthage.FlexBidaya.Services;

import com.PodCarthage.FlexBidaya.Entity.Branch;
import com.PodCarthage.FlexBidaya.Entity.BusinessPlan;
import com.PodCarthage.FlexBidaya.Entity.Commit;
import com.PodCarthage.FlexBidaya.Interfaces.IBusinessPlanService;
import com.PodCarthage.FlexBidaya.Repository.BranchRepository;
import com.PodCarthage.FlexBidaya.Repository.BusinessPlanRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
@Slf4j
public class BranchService {

    private final BranchRepository       branchRepository;
    private final MergeService           mergeService;
    private final BusinessPlanRepository businessPlanRepository;
    private final IBusinessPlanService   businessPlanService;
    private final ObjectMapper           objectMapper = new ObjectMapper();

    public BranchService(
            BranchRepository branchRepository,
            MergeService mergeService,
            BusinessPlanRepository businessPlanRepository,
            @Lazy IBusinessPlanService businessPlanService) {
        this.branchRepository       = branchRepository;
        this.mergeService           = mergeService;
        this.businessPlanRepository = businessPlanRepository;
        this.businessPlanService    = businessPlanService;
    }

    // ── CREATE ─────────────────────────────────────────────────────────────────
    public Branch createBranch(String nom, Long startupId, String parentBranchId) {

        Map<String, List<String>> snapshot;

        if (parentBranchId != null && !parentBranchId.isEmpty()) {
            // ✅ Cas 1 : fork depuis une branche parente explicite
            Branch parent = mergeService.getBranch(parentBranchId);
            snapshot = mergeService.cloneSnapshot(parent.getBmcSnapshot());
            log.info("[BRANCH] Fork depuis parentBranch='{}'", parentBranchId);

        } else if (startupId != null) {
            // ✅ Cas 2 : fork depuis main de la startup
            Branch main = branchRepository
                    .findByStartupIdAndNom(startupId, "main")
                    .orElse(null);

            if (main != null && !isSnapshotEmpty(main.getBmcSnapshot())) {
                // ✅ main existe et a du contenu → cloner son snapshot
                snapshot = mergeService.cloneSnapshot(main.getBmcSnapshot());
                log.info("[BRANCH] Fork depuis main (snapshot non vide) startupId={}", startupId);

            } else {
                // ✅ main vide ou inexistante → charger depuis BusinessPlan
                snapshot = buildSnapshotFromBusinessPlan(startupId);
                log.info("[BRANCH] Fork depuis BusinessPlan startupId={} snapshotEmpty={}",
                        startupId, isSnapshotEmpty(snapshot));

                // ✅ FIX : mettre à jour main SEULEMENT si le snapshot BP
                //    est non vide — ne jamais écraser main avec un snapshot vide
                if (main != null && !isSnapshotEmpty(snapshot)) {
                    main.setBmcSnapshot(mergeService.cloneSnapshot(snapshot));

                    // ✅ Créer un commit pour main aussi
                    Commit mainCommit = mergeService.createCommit(snapshot);
                    main.setParentCommitId(mainCommit.getId());

                    branchRepository.save(main);
                    log.info("[BRANCH] main mise à jour depuis BP, commit={}", mainCommit.getId());

                } else if (main != null && isSnapshotEmpty(snapshot)) {
                    // ✅ FIX : BP vide → NE PAS toucher main
                    //    Utiliser le snapshot actuel de main tel quel (même si vide)
                    snapshot = mergeService.cloneSnapshot(
                            main.getBmcSnapshot() != null
                                    ? main.getBmcSnapshot()
                                    : mergeService.emptySnapshot()
                    );
                    log.warn("[BRANCH] BP vide pour startupId={} → snapshot de main utilisé tel quel", startupId);
                }
            }
        } else {
            snapshot = mergeService.emptySnapshot();
        }

        // ✅ Fork commit = ancêtre commun garanti non-null
        Commit forkCommit = mergeService.createCommit(snapshot);
        log.info("[BRANCH] Fork commit créé id={} pour branche '{}'",
                forkCommit.getId(), nom);

        Branch branch = Branch.builder()
                .id(UUID.randomUUID().toString())
                .nom(nom)
                .startupId(startupId)
                .parentCommitId(forkCommit.getId()) // ✅ jamais null
                .build();

        branch.setBmcSnapshot(snapshot);
        return branchRepository.save(branch);
    }

    // ── READ ───────────────────────────────────────────────────────────────────
    @Transactional(readOnly = true)
    public List<Branch> getAllBranches() {
        return branchRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Branch> getBranchesByStartup(Long startupId) {
        return branchRepository.findByStartupId(startupId);
    }

    @Transactional(readOnly = true)
    public Branch getBranch(String id) {
        return branchRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Branche introuvable : " + id));
    }

    // ── UPDATE ─────────────────────────────────────────────────────────────────
    public Branch updateBloc(String branchId, String blocName, List<String> tags) {
        Branch branch = getBranch(branchId);
        Map<String, List<String>> snapshot = branch.getBmcSnapshot();

        // ✅ Dédupliquer les tags à l'entrée
        snapshot.put(blocName, mergeService.deduplicate(tags));
        branch.setBmcSnapshot(snapshot);

        // ✅ Si main modifiée → créer un commit pour avancer le pointeur
        //    Sans ça : forkCommit des membres = main actuel → pas de conflit détecté
        if ("main".equals(branch.getNom()) && branch.getStartupId() != null) {
            Commit newCommit = mergeService.createCommit(snapshot);
            branch.setParentCommitId(newCommit.getId());
            log.info("[UPDATE_BLOC] main modifiée bloc='{}' → nouveau commit={}",
                    blocName, newCommit.getId());
        }

        Branch saved = branchRepository.save(branch);

        // ✅ Sync main → BusinessPlan
        if ("main".equals(branch.getNom()) && branch.getStartupId() != null) {
            updateBusinessPlanFromSnapshot(branch.getStartupId(), snapshot);
        }

        return saved;
    }

    // ── SYNC BP → MAIN ─────────────────────────────────────────────────────────
    public void syncMainBranchWithBusinessPlan(Long startupId) {
        branchRepository.findByStartupIdAndNom(startupId, "main")
                .ifPresent(main -> {
                    Map<String, List<String>> snapshot =
                            buildSnapshotFromBusinessPlan(startupId);

                    if (!isSnapshotEmpty(snapshot)) {
                        main.setBmcSnapshot(snapshot);
                        Commit syncCommit = mergeService.createCommit(snapshot);
                        main.setParentCommitId(syncCommit.getId());
                        branchRepository.save(main);
                        log.info("[SYNC] main synchronisée startupId={} commit={}",
                                startupId, syncCommit.getId());
                    } else {
                        log.warn("[SYNC] BP vide pour startupId={} → main non modifiée", startupId);
                    }
                });
    }

    // ── SYNC MAIN → BP ─────────────────────────────────────────────────────────
    private void updateBusinessPlanFromSnapshot(Long startupId,
                                                Map<String, List<String>> snapshot) {
        businessPlanRepository.findFirstByStartupId(startupId).ifPresent(bp -> {
            bp.setSegmentsClients(    toJson(snapshot.get("Segments clients")));
            bp.setPropositionValeurs( toJson(snapshot.get("Proposition de valeur")));
            bp.setCanauxDistribution( toJson(snapshot.get("Canaux")));
            bp.setRelationsClients(   toJson(snapshot.get("Relations clients")));
            bp.setFluxRevenus(        toJson(snapshot.get("Flux de revenus")));
            bp.setRessourcesCles(     toJson(snapshot.get("Ressources clés")));
            bp.setActivitesCles(      toJson(snapshot.get("Activités clés")));
            bp.setPartenairesCles(    toJson(snapshot.get("Partenaires clés")));
            bp.setStructuresCouts(    toJson(snapshot.get("Structure de coûts")));
            businessPlanRepository.save(bp);
            log.info("[SYNC] BusinessPlan mis à jour startupId={}", startupId);
        });
    }

    // ── HELPERS ────────────────────────────────────────────────────────────────
    public Map<String, List<String>> buildSnapshotFromBusinessPlan(Long startupId) {
        BusinessPlan bp = businessPlanRepository
                .findFirstByStartupId(startupId).orElse(null);
        if (bp == null) return mergeService.emptySnapshot();

        Map<String, List<String>> snapshot = new LinkedHashMap<>();
        snapshot.put("Segments clients",      parseField(bp.getSegmentsClients()));
        snapshot.put("Proposition de valeur", parseField(bp.getPropositionValeurs()));
        snapshot.put("Canaux",                parseField(bp.getCanauxDistribution()));
        snapshot.put("Relations clients",     parseField(bp.getRelationsClients()));
        snapshot.put("Flux de revenus",       parseField(bp.getFluxRevenus()));
        snapshot.put("Ressources clés",       parseField(bp.getRessourcesCles()));
        snapshot.put("Activités clés",        parseField(bp.getActivitesCles()));
        snapshot.put("Partenaires clés",      parseField(bp.getPartenairesCles()));
        snapshot.put("Structure de coûts",    parseField(bp.getStructuresCouts()));
        return snapshot;
    }

    private List<String> parseField(String value) {
        if (value == null || value.isBlank()) return new ArrayList<>();
        String trimmed = value.trim();

        if (trimmed.startsWith("[")) {
            try {
                List<String> parsed = objectMapper.readValue(
                        trimmed, new TypeReference<List<String>>() {});
                return parsed.stream()
                        .flatMap(tag -> splitTag(tag).stream())
                        .map(String::trim)
                        .filter(s -> !s.isEmpty())
                        .distinct()
                        .collect(Collectors.toList());
            } catch (Exception e) {
                log.warn("[PARSE] Échec parsing JSON '{}', fallback split", trimmed);
            }
        }

        if (trimmed.contains(";")) {
            return Arrays.stream(trimmed.split(";"))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .collect(Collectors.toList());
        }

        if (trimmed.contains(",")) {
            return Arrays.stream(trimmed.split(","))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .collect(Collectors.toList());
        }

        return new ArrayList<>(List.of(trimmed));
    }

    private List<String> splitTag(String tag) {
        if (tag == null || tag.isBlank()) return List.of();
        String t = tag.trim();
        if (t.contains(";")) {
            return Arrays.stream(t.split(";"))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .collect(Collectors.toList());
        }
        if (t.contains(",")) {
            return Arrays.stream(t.split(","))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .collect(Collectors.toList());
        }
        return List.of(t);
    }

    private String toJson(List<String> list) {
        if (list == null || list.isEmpty()) return "[]";
        try { return objectMapper.writeValueAsString(list); }
        catch (Exception e) { return "[]"; }
    }

    private boolean isSnapshotEmpty(Map<String, List<String>> snapshot) {
        if (snapshot == null || snapshot.isEmpty()) return true;
        return snapshot.values().stream().allMatch(List::isEmpty);
    }
}