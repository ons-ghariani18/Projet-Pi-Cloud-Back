package com.PodCarthage.FlexBidaya.Entity;

import com.PodCarthage.FlexBidaya.DTO.BlocConflict;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class SnapshotJsonMapper {

    private static final ObjectMapper MAPPER = new ObjectMapper()
            .registerModule(new JavaTimeModule());

    private SnapshotJsonMapper() {}

    // ── Snapshot ──────────────────────────────────────────────────────────────

    public static String toJson(Map<String, List<String>> snapshot) {
        try {
            return MAPPER.writeValueAsString(
                    snapshot == null ? new LinkedHashMap<>() : snapshot);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Impossible de sérialiser le snapshot BMC.", e);
        }
    }

    public static Map<String, List<String>> toSnapshotMap(String json) {
        if (json == null || json.trim().isEmpty()) return new LinkedHashMap<>();
        try {
            return MAPPER.readValue(json,
                    new TypeReference<Map<String, List<String>>>() {});
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Impossible de désérialiser le snapshot BMC.", e);
        }
    }

    // ── Conflits ──────────────────────────────────────────────────────────────

    public static String toConflictJson(Map<String, BlocConflict> conflicts) {
        try {
            return MAPPER.writeValueAsString(
                    conflicts == null ? new LinkedHashMap<>() : conflicts);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Impossible de sérialiser les conflits.", e);
        }
    }

    public static Map<String, BlocConflict> toConflictMap(String json) {
        if (json == null || json.trim().isEmpty()) return new LinkedHashMap<>();
        try {
            return MAPPER.readValue(json,
                    new TypeReference<Map<String, BlocConflict>>() {});
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Impossible de désérialiser les conflits.", e);
        }
    }

    // ── Version history ───────────────────────────────────────────────────────

    public static String toVersionListJson(List<VersionEntry> list) {
        try {
            return MAPPER.writeValueAsString(list == null ? new ArrayList<>() : list);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Impossible de sérialiser l'historique de versions.", e);
        }
    }

    public static List<VersionEntry> toVersionList(String json) {
        if (json == null || json.trim().isEmpty()) return new ArrayList<>();
        try {
            return MAPPER.readValue(json,
                    new TypeReference<List<VersionEntry>>() {});
        } catch (JsonProcessingException e) {
            return new ArrayList<>();
        }
    }
}