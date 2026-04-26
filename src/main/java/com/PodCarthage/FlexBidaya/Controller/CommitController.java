package com.PodCarthage.FlexBidaya.Controller;

import com.PodCarthage.FlexBidaya.Entity.Commit;
import com.PodCarthage.FlexBidaya.Repository.CommitRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/commits")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class CommitController {

    private final CommitRepository commitRepository;

    // Lister tous les commits
    @GetMapping
    public ResponseEntity<List<Commit>> getAll() {
        return ResponseEntity.ok(commitRepository.findAll());
    }

    // Récupérer un commit par ID
    @GetMapping("/{id}")
    public ResponseEntity<Commit> getById(@PathVariable String id) {
        return ResponseEntity.ok(
                commitRepository.findById(id)
                        .orElseThrow(() -> new RuntimeException("Commit introuvable: " + id))
        );
    }
}