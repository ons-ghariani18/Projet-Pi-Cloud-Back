package com.PodCarthage.FlexBidaya.Services;

import com.PodCarthage.FlexBidaya.Entity.Startup;
import com.PodCarthage.FlexBidaya.Entity.StartupCredit;
import com.PodCarthage.FlexBidaya.Interfaces.IStartupCreditService;
import com.PodCarthage.FlexBidaya.Interfaces.IStartupService;
import com.PodCarthage.FlexBidaya.Repository.StartupCreditRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class StartupCreditServiceImpl implements IStartupCreditService {

    private final StartupCreditRepository creditRepository;
    private final IStartupService startupService;

    // ── CREATE ──
    @Override
    public StartupCredit createCredit(Integer startupId, StartupCredit credit) {
        log.info("Ajout d'un crédit à la startup id : {}", startupId);
        Startup startup = startupService.getStartupById(startupId);
        credit.setStartup(startup);
        return creditRepository.save(credit);
    }

    // ── READ ALL BY STARTUP ──
    @Override
    public List<StartupCredit> getAllCreditsByStartup(Integer startupId) {
        log.info("Récupération des crédits de la startup id : {}", startupId);
        return creditRepository.findByStartupId(startupId);
    }

    // ── READ BY ID ──
    @Override
    public StartupCredit getCreditById(Integer id) {
        log.info("Récupération du crédit id : {}", id);
        return creditRepository.findById(id)
                .orElseThrow(() -> new RuntimeException(
                        "Crédit non trouvé avec l'id : " + id));
    }

    // ── UPDATE ──
    @Override
    public StartupCredit updateCredit(Integer id, StartupCredit credit) {
        log.info("Mise à jour du crédit id : {}", id);
        StartupCredit existing = getCreditById(id);
        existing.setMontant(credit.getMontant());
        existing.setTauxInteret(credit.getTauxInteret());
        existing.setDureeMois(credit.getDureeMois());
        existing.setSource(credit.getSource());
        return creditRepository.save(existing);
    }

    // ── DELETE ──
    @Override
    public void deleteCredit(Integer id) {
        log.info("Suppression du crédit id : {}", id);
        StartupCredit existing = getCreditById(id);
        creditRepository.delete(existing);
    }
}
