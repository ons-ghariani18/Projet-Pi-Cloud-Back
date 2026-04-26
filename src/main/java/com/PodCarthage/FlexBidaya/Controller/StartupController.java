package com.PodCarthage.FlexBidaya.Controller;

import com.PodCarthage.FlexBidaya.Entity.Entrepreneur;
import com.PodCarthage.FlexBidaya.Entity.Startup;
import com.PodCarthage.FlexBidaya.Entity.User;
import com.PodCarthage.FlexBidaya.Interfaces.IStartupService;
import com.PodCarthage.FlexBidaya.Repository.UserRepository;
import com.PodCarthage.FlexBidaya.Repository.EntrepreneurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/startups")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class StartupController {

    private final IStartupService startupService;
    private final UserRepository userRepository;
    private final EntrepreneurRepository entrepreneurRepository;

    @PostMapping
    public ResponseEntity<?> create(@RequestBody Startup startup) {

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();

        System.out.println(">>> Username from JWT: " + username);

        // ✅ Chercher via UserRepository d'abord
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User introuvable : " + username));

        System.out.println(">>> User found: " + user.getId() + " - type: " + user.getClass().getSimpleName());

        // ✅ Vérifier que c'est bien un Entrepreneur
        if (!(user instanceof Entrepreneur)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Seul un entrepreneur peut créer une startup");
        }

        Entrepreneur entrepreneur = (Entrepreneur) user;
        startup.setEntrepreneur(entrepreneur);

        Startup created = startupService.createStartup(startup);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping
    public ResponseEntity<List<Startup>> getAll() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();

        boolean isEntrepreneur = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ENTREPRENEUR"));
        boolean isOrganisateur = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ORGANISATEUR"));
        boolean isAdmin = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User introuvable : " + username));

        // Priorité aux profils de supervision : accès global.
        if (isAdmin || isOrganisateur) {
            return ResponseEntity.ok(startupService.getAllStartups());
        }

        if (isEntrepreneur) {
            return ResponseEntity.ok(startupService.getMyStartups(user.getId()));
        }

        return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
    }

    @GetMapping("/my")
    public ResponseEntity<List<Startup>> getMyStartups() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();

        boolean isEntrepreneur = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ENTREPRENEUR"));

        if (!isEntrepreneur) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User introuvable"));

        return ResponseEntity.ok(startupService.getMyStartups(user.getId()));
    }

    @GetMapping("/details")
    public ResponseEntity<List<Startup>> getAllWithDetails() {
        return ResponseEntity.ok(startupService.getAllWithDetails());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Startup> getById(@PathVariable Integer id) {
        return ResponseEntity.ok(startupService.getStartupById(id));
    }

    @GetMapping("/{id}/details")
    public ResponseEntity<Startup> getByIdWithDetails(@PathVariable Integer id) {
        return ResponseEntity.ok(startupService.getStartupWithDetails(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Startup> update(@PathVariable Integer id,
                                          @RequestBody Startup startup) {
        return ResponseEntity.ok(startupService.updateStartup(id, startup));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        startupService.deleteStartup(id);
        return ResponseEntity.noContent().build();
    }
}