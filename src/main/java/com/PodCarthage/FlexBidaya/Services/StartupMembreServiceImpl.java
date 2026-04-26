package com.PodCarthage.FlexBidaya.Services;

import com.PodCarthage.FlexBidaya.Entity.Startup;
import com.PodCarthage.FlexBidaya.Entity.StartupMembre;
import com.PodCarthage.FlexBidaya.Interfaces.IStartupMembreService;
import com.PodCarthage.FlexBidaya.Interfaces.IStartupService;
import com.PodCarthage.FlexBidaya.Repository.StartupMembreRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.util.List;


@Service
@RequiredArgsConstructor
@Slf4j
public class StartupMembreServiceImpl implements IStartupMembreService {

    private final StartupMembreRepository membreRepository;
    private final IStartupService startupService;

    // ── CREATE ──
    @Override
    public StartupMembre createMembre(Integer startupId, StartupMembre membre) {
        log.info("Ajout d'un membre à la startup id : {}", startupId);
        Startup startup = startupService.getStartupById(startupId);
        membre.setStartup(startup);
        return membreRepository.save(membre);
    }

    // ── READ ALL BY STARTUP ──
    @Override
    public List<StartupMembre> getAllMembresByStartup(Integer startupId) {
        log.info("Récupération des membres de la startup id : {}", startupId);
        return membreRepository.findByStartupId(startupId);
    }

    // ── READ BY ID ──
    @Override
    public StartupMembre getMembreById(Integer id) {
        log.info("Récupération du membre id : {}", id);
        return membreRepository.findById(id)
                .orElseThrow(() -> new RuntimeException(
                        "Membre non trouvé avec l'id : " + id));
    }

    // ── UPDATE ──
    @Override
    public StartupMembre updateMembre(Integer id, StartupMembre membre) {
        log.info("Mise à jour du membre id : {}", id);
        StartupMembre existing = getMembreById(id);
        existing.setNomPrenom(membre.getNomPrenom());
        existing.setRole(membre.getRole());
        existing.setEmail(membre.getEmail());
        existing.setStatutMembre(membre.getStatutMembre());
        return membreRepository.save(existing);
    }

    // ── DELETE ──
    @Override
    public void deleteMembre(Integer id) {
        log.info("Suppression du membre id : {}", id);
        StartupMembre existing = getMembreById(id);
        membreRepository.delete(existing);
    }
}
