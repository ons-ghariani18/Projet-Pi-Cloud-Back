package com.PodCarthage.FlexBidaya.DTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MergeResult {
    private boolean hasConflicts;
    private Map<String, List<String>> autoMergedBlocs;
    private Map<String, BlocConflict> conflicts;

    public List<String> getAutoResolvedBlocNames() {
        if (autoMergedBlocs == null) {
            return Collections.emptyList();
        }
        return autoMergedBlocs.keySet().stream().toList();
    }
}
