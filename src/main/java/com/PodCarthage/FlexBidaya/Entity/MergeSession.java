package com.PodCarthage.FlexBidaya.Entity;

import com.PodCarthage.FlexBidaya.DTO.BlocConflict;
import jakarta.persistence.*;
import lombok.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Entity
@Table(name = "merge_sessions")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MergeSession {

    @Id
    private String id;

    @Column(name = "source_branch_id", nullable = false)
    private String sourceBranchId;

    @Column(name = "target_branch_id", nullable = false)
    private String targetBranchId;

    @Lob
    @Column(name = "resolved_blocs", columnDefinition = "LONGTEXT")
    private String resolvedBlocsJson;

    @Lob
    @Column(name = "pending_conflicts", columnDefinition = "LONGTEXT")
    private String pendingConflictsJson;

    @Column(nullable = false)
    private boolean finalized;

    // ✅ @Transient supprimés — plus de cache en mémoire
    //    Toujours lire/écrire via les champs JSON persistés
    //    Même fix que Branch.java : le cache @Transient causait
    //    la désync entre mémoire et base de données

    // ── resolvedBlocs ──────────────────────────────────────────────────────────

    public Map<String, List<String>> getResolvedBlocs() {
        // ✅ Toujours désérialiser depuis le JSON — pas de cache périmé possible
        return SnapshotJsonMapper.toSnapshotMap(resolvedBlocsJson);
    }

    public void setResolvedBlocs(Map<String, List<String>> resolvedBlocs) {
        Map<String, List<String>> safe =
                resolvedBlocs == null ? new LinkedHashMap<>() : resolvedBlocs;
        // ✅ JSON mis à jour immédiatement → JPA persistera la bonne valeur
        this.resolvedBlocsJson = SnapshotJsonMapper.toJson(safe);
    }

    // ── pendingConflicts ───────────────────────────────────────────────────────

    public Map<String, BlocConflict> getPendingConflicts() {
        // ✅ Toujours désérialiser depuis le JSON — lit les vraies données en base
        return SnapshotJsonMapper.toConflictMap(pendingConflictsJson);
    }

    public void setPendingConflicts(Map<String, BlocConflict> pendingConflicts) {
        Map<String, BlocConflict> safe =
                pendingConflicts == null ? new LinkedHashMap<>() : pendingConflicts;
        // ✅ JSON mis à jour immédiatement → conflits bien persistés en base
        this.pendingConflictsJson = SnapshotJsonMapper.toConflictJson(safe);
    }
}