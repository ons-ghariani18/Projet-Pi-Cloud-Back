package com.PodCarthage.FlexBidaya.Interfaces;

import com.PodCarthage.FlexBidaya.Entity.Organisateur;
import java.util.List;

public interface IOrganisateurService {
    Organisateur saveOrganisateur(Organisateur organisateur);
    List<Organisateur> getAllOrganisateurs();
    Organisateur getOrganisateurById(Long id);
    void deleteOrganisateur(Long id);
}