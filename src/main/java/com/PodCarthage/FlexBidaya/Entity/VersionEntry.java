package com.PodCarthage.FlexBidaya.Entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VersionEntry {
    private int           versionNumber;
    private String        mergedFromBranch;
    private String        owner;
    private String        commitId;
    private LocalDateTime mergedAt;
}