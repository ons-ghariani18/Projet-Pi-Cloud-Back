package com.PodCarthage.FlexBidaya.Controller;


import com.PodCarthage.FlexBidaya.Entity.Organisateur;
import com.PodCarthage.FlexBidaya.Interfaces.IOrganisateurService;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/organisateurs")
@RequiredArgsConstructor
public class OrganisateurController {

    private final IOrganisateurService organisateurService;

    @PostMapping
    public Organisateur createOrganisateur(@RequestBody Organisateur organisateur) {
        return organisateurService.saveOrganisateur(organisateur);
    }

    @GetMapping
    public List<Organisateur> getAllOrganisateurs() {
        return organisateurService.getAllOrganisateurs();
    }

    @GetMapping("/{id}")
    public Organisateur getOrganisateurById(@PathVariable Long id) {
        return organisateurService.getOrganisateurById(id);
    }

    @DeleteMapping("/{id}")
    public void deleteOrganisateur(@PathVariable Long id) {
        organisateurService.deleteOrganisateur(id);
    }
}