package com.PodCarthage.FlexBidaya.Entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Entity
@Table(name = "branches")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Branch {

    @Id
    private String id;

    @Column(nullable = false)
    private String nom;

    @Column(name = "parent_commit_id")
    private String parentCommitId;

    @Lob
    @Column(name = "bmc_snapshot", columnDefinition = "LONGTEXT")
    private String bmcSnapshotJson;

    @Lob
    @Column(name = "version_history", columnDefinition = "LONGTEXT")
    private String versionHistoryJson;

    @Column(name = "startup_id")
    private Long startupId;

    @Column(name = "membre_id")
    private String membreId;

    @Transient
    private Map<String, List<String>> bmcSnapshot;

    @Transient
    private List<VersionEntry> versionHistory;

    // ── BMC Snapshot ──────────────────────────────────────────────────────────

    public Map<String, List<String>> getBmcSnapshot() {
        if (bmcSnapshot != null) return bmcSnapshot;
        bmcSnapshot = SnapshotJsonMapper.toSnapshotMap(bmcSnapshotJson);
        return bmcSnapshot;
    }

    public void setBmcSnapshot(Map<String, List<String>> bmcSnapshot) {
        this.bmcSnapshot     = bmcSnapshot == null ? new LinkedHashMap<>() : bmcSnapshot;
        this.bmcSnapshotJson = SnapshotJsonMapper.toJson(this.bmcSnapshot);
    }

    public List<String> getBloc(String blocName) {
        Map<String, List<String>> snapshot = getBmcSnapshot();
        if (snapshot == null || !snapshot.containsKey(blocName)) return List.of();
        return snapshot.get(blocName);
    }

    // ── Version history ───────────────────────────────────────────────────────

    public List<VersionEntry> getVersionHistory() {
        if (versionHistory != null) return versionHistory;
        versionHistory = SnapshotJsonMapper.toVersionList(versionHistoryJson);
        return versionHistory;
    }

    public void addVersion(VersionEntry entry) {
        List<VersionEntry> history = getVersionHistory();
        if (history == null) history = new ArrayList<>();
        history.add(entry);
        this.versionHistory     = history;
        this.versionHistoryJson = SnapshotJsonMapper.toVersionListJson(history);
    }
}