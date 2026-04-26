package com.PodCarthage.FlexBidaya.Services;

import com.PodCarthage.FlexBidaya.Entity.Startup;
import com.PodCarthage.FlexBidaya.Interfaces.IStartupService;
import com.PodCarthage.FlexBidaya.Repository.StartupRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class StartupServiceImpl implements IStartupService {

    private final StartupRepository startupRepository;

    // ✅ PAS de BranchService ici — main sera créée dans createBusinessPlan()

    // ── CREATE ─────────────────────────────────────────────────────────────────
    @Override
    @Transactional
    public Startup createStartup(Startup startup) {
        log.info("Création startup {}", startup.getNom());

        if (startup.getMembres() != null)
            startup.getMembres().forEach(m -> m.setStartup(startup));

        if (startup.getCredits() != null)
            startup.getCredits().forEach(c -> c.setStartup(startup));

        Startup saved = startupRepository.save(startup);

        // ✅ NE PAS créer "main" ici.
        //    Le BusinessPlan n'existe pas encore à ce stade.
        //    "main" sera créée dans createBusinessPlan() avec les vraies données.
        log.info("Startup {} sauvegardée. 'main' sera créée avec le BusinessPlan.",
                saved.getId());

        return saved;
    }

    // ── READ ───────────────────────────────────────────────────────────────────
    @Override
    public List<Startup> getAllStartups() {
        log.info("Récupération de toutes les startups");
        return startupRepository.findAll();
    }

    @Override
    public Startup getStartupWithDetails(Integer id) {
        return startupRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new RuntimeException("Startup non trouvée id : " + id));
    }

    @Override
    public List<Startup> getAllWithDetails() {
        return startupRepository.findAllWithDetails();
    }

    @Override
    public Startup getStartupById(Integer id) {
        log.info("Startup {}", id);
        return startupRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Startup non trouvée id : " + id));
    }

    // ── UPDATE ─────────────────────────────────────────────────────────────────
    @Override
    @Transactional
    public Startup updateStartup(Integer id, Startup startup) {
        log.info("Update startup {}", id);
        Startup existing = getStartupById(id);
        existing.setNom(startup.getNom());
        existing.setDescription(startup.getDescription());
        existing.setSecteur(startup.getSecteur());
        existing.setStade(startup.getStade());
        existing.setStatut(startup.getStatut());
        existing.setDateCreation(startup.getDateCreation());
        existing.setTypeClient(startup.getTypeClient());
        existing.setMrr(startup.getMrr());
        existing.setBudgetInitial(startup.getBudgetInitial());
        return startupRepository.save(existing);
    }

    // ── DELETE ─────────────────────────────────────────────────────────────────
    @Override
    @Transactional
    public void deleteStartup(Integer id) {
        log.info("Suppression startup {}", id);
        startupRepository.delete(getStartupById(id));
    }

    @Override
    public List<Startup> getMyStartups(Long entrepreneurId) {
        return startupRepository.findByEntrepreneur_Id(entrepreneurId);
    }

    @Override
    public List<Startup> getMyStartupsWithDetails(Long entrepreneurId) {
        return startupRepository.findAllWithDetailsByEntrepreneurId(entrepreneurId);
    }
}