package com.PodCarthage.FlexBidaya.Services;


import com.PodCarthage.FlexBidaya.Entity.Organisateur;
import com.PodCarthage.FlexBidaya.Interfaces.IOrganisateurService;
import com.PodCarthage.FlexBidaya.Repository.OrganisateurRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class OrganisateurServiceImpl implements IOrganisateurService {

    private final OrganisateurRepository organisateurRepository;

    @Override
    public Organisateur saveOrganisateur(Organisateur organisateur) {
        return organisateurRepository.save(organisateur);
    }

    @Override
    public List<Organisateur> getAllOrganisateurs() {
        return organisateurRepository.findAll();
    }

    @Override
    public Organisateur getOrganisateurById(Long id) {
        return organisateurRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Organisateur not found"));
    }

    @Override
    public void deleteOrganisateur(Long id) {
        organisateurRepository.deleteById(id);
    }
}