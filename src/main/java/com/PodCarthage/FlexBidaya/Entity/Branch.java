package com.PodCarthage.FlexBidaya.Entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.LinkedHashMap;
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

    @Column(name = "startup_id")
    private Long startupId;      // ✅ String → Long

    @Column(name = "membre_id")
    private String membreId;

    @Transient
    private Map<String, List<String>> bmcSnapshot;

    public Map<String, List<String>> getBmcSnapshot() {
        if (bmcSnapshot != null) return bmcSnapshot;
        bmcSnapshot = SnapshotJsonMapper.toSnapshotMap(bmcSnapshotJson);
        return bmcSnapshot;
    }

    public void setBmcSnapshot(Map<String, List<String>> bmcSnapshot) {
        this.bmcSnapshot = bmcSnapshot == null ? new LinkedHashMap<>() : bmcSnapshot;
        this.bmcSnapshotJson = SnapshotJsonMapper.toJson(this.bmcSnapshot);
    }

    public List<String> getBloc(String blocName) {
        Map<String, List<String>> snapshot = getBmcSnapshot();
        if (snapshot == null || !snapshot.containsKey(blocName)) return List.of();
        return snapshot.get(blocName);
    }
}