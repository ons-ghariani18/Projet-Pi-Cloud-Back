package com.PodCarthage.FlexBidaya.Entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Entity
@Table(name = "commits")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Commit {
    @Id
    private String id;

    @Lob
    @Column(name = "bmc_snapshot", columnDefinition = "LONGTEXT")
    private String bmcSnapshotJson;

    @Transient
    private Map<String, List<String>> bmcSnapshot;

    public Map<String, List<String>> getBmcSnapshot() {
        if (bmcSnapshot != null) {
            return bmcSnapshot;
        }
        bmcSnapshot = SnapshotJsonMapper.toSnapshotMap(bmcSnapshotJson);
        return bmcSnapshot;
    }

    public void setBmcSnapshot(Map<String, List<String>> bmcSnapshot) {
        this.bmcSnapshot = bmcSnapshot == null ? new LinkedHashMap<>() : bmcSnapshot;
        this.bmcSnapshotJson = SnapshotJsonMapper.toJson(this.bmcSnapshot);
    }
}
