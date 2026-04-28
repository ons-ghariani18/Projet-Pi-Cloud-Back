package com.PodCarthage.FlexBidaya.Services;

import com.PodCarthage.FlexBidaya.DTO.*;
import com.PodCarthage.FlexBidaya.Entity.Startup;
import com.PodCarthage.FlexBidaya.Repository.StartupRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.*;

@Service
@RequiredArgsConstructor
public class SimulationFinanciereService {

    private final StartupRepository startupRepository;
    // ← CreditMemoryStore SUPPRIMÉ

    private static final int        SCALE = 2;
    private static final MathContext MC    = new MathContext(10, RoundingMode.HALF_UP);
    private static final BigDecimal  CENT  = new BigDecimal("100");
    private static final BigDecimal  DOUZE = new BigDecimal("12");

    // ═══════════════════════════════════════════════════════════
    //  KPIs GLOBAUX D'UNE STARTUP
    //  Les crédits viennent du localStorage (envoyés dans le body)
    // ═══════════════════════════════════════════════════════════
    public KpiStartupDTO getKpisStartup(Integer startupId, List<CreditSimulationDTO> credits) {

        Startup startup = startupRepository.findById(startupId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Startup introuvable : id=" + startupId));

        List<CreditSimulationDTO> creditList = credits != null ? credits : List.of();

        BigDecimal mrr    = nvl(startup.getMrr());
        BigDecimal budget = nvl(startup.getBudgetInitial());

        BigDecimal totalDette = creditList.stream()
                .map(c -> nvl(c.getMontant()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalInterets = creditList.stream()
                .map(c -> coutTotalInterets(
                        nvl(c.getMontant()),
                        nvl(c.getTauxInteret()),
                        c.getDureeMois()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal assetTotal      = totalDette.add(budget);
        BigDecimal tauxEndettement = assetTotal.compareTo(BigDecimal.ZERO) > 0
                ? totalDette.divide(assetTotal, 4, RoundingMode.HALF_UP)
                .multiply(CENT).setScale(SCALE, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        return KpiStartupDTO.builder()
                .startupId(startupId)
                .nom(startup.getNom())
                .secteur(startup.getSecteur() != null ? startup.getSecteur().name() : null)
                .stade(startup.getStade()     != null ? startup.getStade().name()   : null)
                .statut(startup.getStatut()   != null ? startup.getStatut().name()  : null)
                .mrr(mrr)
                .budgetInitial(budget)
                .totalFinancement(totalDette)
                .totalInterets(totalInterets.setScale(SCALE, RoundingMode.HALF_UP))
                .tauxEndettement(tauxEndettement)
                .nbCredits(creditList.size())
                .build();
    }

    // ═══════════════════════════════════════════════════════════
    //  AMORTISSEMENT D'UN CRÉDIT UNIQUE (depuis localStorage)
    // ═══════════════════════════════════════════════════════════
    public AmortissementResultDTO calculerAmortissement(CreditSimulationDTO credit, int index) {

        BigDecimal montant    = nvl(credit.getMontant());
        BigDecimal tauxAnnuel = nvl(credit.getTauxInteret());
        int        dureeMois  = credit.getDureeMois();

        List<LigneAmortissementDTO> tableau = buildTableau(montant, tauxAnnuel, dureeMois);

        BigDecimal totalInterets = tableau.stream()
                .map(LigneAmortissementDTO::getInterets)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(SCALE, RoundingMode.HALF_UP);

        BigDecimal annuite = tableau.isEmpty() ? BigDecimal.ZERO : tableau.get(0).getAnnuite();

        return AmortissementResultDTO.builder()
                .creditId(index)  // index local, pas d'ID BDD
                .source(credit.getSource() != null ? credit.getSource().name() : null)
                .montant(montant)
                .tauxAnnuel(tauxAnnuel)
                .dureeMois(dureeMois)
                .annuiteMensuelle(annuite)
                .coutTotalInterets(totalInterets)
                .coutTotalCredit(montant.add(totalInterets))
                .tableau(tableau)
                .build();
    }

    // ═══════════════════════════════════════════════════════════
    //  AMORTISSEMENTS DE TOUS LES CRÉDITS (depuis localStorage)
    // ═══════════════════════════════════════════════════════════
    public List<AmortissementResultDTO> calculerAmortissements(
            Integer startupId, List<CreditSimulationDTO> credits) {

        if (!startupRepository.existsById(startupId)) {
            throw new EntityNotFoundException("Startup introuvable : id=" + startupId);
        }

        if (credits == null || credits.isEmpty()) return List.of();

        List<AmortissementResultDTO> result = new ArrayList<>();
        for (int i = 0; i < credits.size(); i++) {
            result.add(calculerAmortissement(credits.get(i), i + 1));
        }
        return result;
    }

    // ═══════════════════════════════════════════════════════════
    //  PROJECTION DE TRÉSORERIE (3 scénarios)
    //  Les crédits viennent de params.getCredits() (localStorage)
    // ═══════════════════════════════════════════════════════════
    public ProjectionResultDTO projeterTresorerie(Integer startupId,
                                                  ProjectionParamsDTO params) {

        Startup startup = startupRepository.findById(startupId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Startup introuvable : id=" + startupId));

        // ← Crédits reçus du frontend (localStorage), pas de BDD ni mémoire serveur
        List<CreditSimulationDTO> credits = params.getCredits() != null
                ? params.getCredits()
                : List.of();

        // Construire les tableaux d'amortissement depuis les crédits du localStorage
        Map<Integer, List<LigneAmortissementDTO>> tableaux = new LinkedHashMap<>();
        for (int i = 0; i < credits.size(); i++) {
            CreditSimulationDTO c = credits.get(i);
            tableaux.put(i, buildTableau(
                    nvl(c.getMontant()),
                    nvl(c.getTauxInteret()),
                    c.getDureeMois()));
        }

        int        nMois        = params.getMoisProjection()         != null ? params.getMoisProjection()         : 24;
        BigDecimal chargesFixes = params.getChargesFixesMensuelles() != null ? params.getChargesFixesMensuelles() : BigDecimal.ZERO;
        BigDecimal invest       = params.getInvestissementMensuel()  != null ? params.getInvestissementMensuel()  : BigDecimal.ZERO;
        BigDecimal mrrBase      = nvl(startup.getMrr());
        BigDecimal budget       = nvl(startup.getBudgetInitial());

        ScenarioResultDTO pessimiste = runScenario(mrrBase, new BigDecimal("0.70"),
                new BigDecimal("3"), chargesFixes, invest, budget, tableaux, nMois);

        ScenarioResultDTO base       = runScenario(mrrBase, BigDecimal.ONE,
                new BigDecimal("5"), chargesFixes, invest, budget, tableaux, nMois);

        ScenarioResultDTO optimiste  = runScenario(mrrBase, new BigDecimal("1.30"),
                new BigDecimal("8"), chargesFixes, invest, budget, tableaux, nMois);

        BigDecimal burnRate = calculerBurnRate(base.getLignes());
        int        runway   = calculerRunway(budget, burnRate);
        int        score    = calculerScore(runway, burnRate, mrrBase, chargesFixes, credits, budget);

        return ProjectionResultDTO.builder()
                .startupId(startupId)
                .startupNom(startup.getNom())
                .mrrInitial(mrrBase)
                .budgetInitial(budget)
                .moisProjection(nMois)
                .pessimiste(pessimiste)
                .base(base)
                .optimiste(optimiste)
                .burnRate(burnRate.setScale(SCALE, RoundingMode.HALF_UP))
                .runwayMois(runway)
                .scoreSante(score)
                .build();
    }

    // ═══════════════════════════════════════════════════════════
    //  MÉTHODES PRIVÉES — inchangées sauf calculerScore
    // ═══════════════════════════════════════════════════════════

    private ScenarioResultDTO runScenario(BigDecimal mrrBase,
                                          BigDecimal facteurMrr,
                                          BigDecimal croissancePct,
                                          BigDecimal chargesFixes,
                                          BigDecimal invest,
                                          BigDecimal budget,
                                          Map<Integer, List<LigneAmortissementDTO>> tableaux,
                                          int nMois) {

        BigDecimal tresorerie  = budget;
        BigDecimal mrr         = mrrBase.multiply(facteurMrr, MC).setScale(SCALE, RoundingMode.HALF_UP);
        BigDecimal tauxMensuel = croissancePct.divide(CENT, 10, RoundingMode.HALF_UP);

        List<LigneProjectionDTO> lignes      = new ArrayList<>();
        Integer                  runwayDetect = null;

        for (int mois = 1; mois <= nMois; mois++) {

            if (mois > 1) {
                mrr = mrr.multiply(BigDecimal.ONE.add(tauxMensuel), MC)
                        .setScale(SCALE, RoundingMode.HALF_UP);
            }

            final int m = mois;
            BigDecimal remboursements = tableaux.values().stream()
                    .map(tab -> tab.stream()
                            .filter(l -> l.getMois() == m)
                            .map(LigneAmortissementDTO::getAnnuite)
                            .findFirst().orElse(BigDecimal.ZERO))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            BigDecimal charges = chargesFixes.add(remboursements).add(invest);
            BigDecimal fluxNet = mrr.subtract(charges).setScale(SCALE, RoundingMode.HALF_UP);
            tresorerie         = tresorerie.add(fluxNet).setScale(SCALE, RoundingMode.HALF_UP);

            if (tresorerie.compareTo(BigDecimal.ZERO) <= 0 && runwayDetect == null) {
                runwayDetect = mois;
            }

            lignes.add(LigneProjectionDTO.builder()
                    .mois(mois)
                    .mrr(mrr)
                    .revenus(mrr)
                    .remboursements(remboursements.setScale(SCALE, RoundingMode.HALF_UP))
                    .charges(charges.setScale(SCALE, RoundingMode.HALF_UP))
                    .fluxNet(fluxNet)
                    .tresorerie(tresorerie)
                    .build());
        }

        BigDecimal fluxTotal = lignes.stream()
                .map(LigneProjectionDTO::getFluxNet)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal variation = budget.compareTo(BigDecimal.ZERO) != 0
                ? fluxTotal.divide(budget, 4, RoundingMode.HALF_UP)
                .multiply(CENT).setScale(SCALE, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        LigneProjectionDTO dernierMois = lignes.get(lignes.size() - 1);

        return ScenarioResultDTO.builder()
                .tresorerieFinale(dernierMois.getTresorerie())
                .mrrFinal(dernierMois.getMrr())
                .fluxNetTotal(fluxTotal.setScale(SCALE, RoundingMode.HALF_UP))
                .variationPourcentage(variation)
                .runwayDetecteMois(runwayDetect)
                .lignes(lignes)
                .build();
    }

    private List<LigneAmortissementDTO> buildTableau(BigDecimal montant,
                                                     BigDecimal tauxAnnuel,
                                                     int dureeMois) {
        if (dureeMois <= 0 || montant.compareTo(BigDecimal.ZERO) == 0)
            return Collections.emptyList();

        List<LigneAmortissementDTO> lignes      = new ArrayList<>();
        BigDecimal                  tauxMensuel = tauxAnnuel
                .divide(CENT, 10, RoundingMode.HALF_UP)
                .divide(DOUZE, 10, RoundingMode.HALF_UP);

        BigDecimal annuite;
        if (tauxMensuel.compareTo(BigDecimal.ZERO) == 0) {
            annuite = montant.divide(new BigDecimal(dureeMois), SCALE, RoundingMode.HALF_UP);
        } else {
            BigDecimal unPlusTaux   = BigDecimal.ONE.add(tauxMensuel);
            BigDecimal puissance    = unPlusTaux.pow(-dureeMois, MC);
            BigDecimal denominateur = BigDecimal.ONE.subtract(puissance, MC);
            annuite = montant.multiply(tauxMensuel, MC)
                    .divide(denominateur, SCALE, RoundingMode.HALF_UP);
        }

        BigDecimal capitalRestant = montant;
        for (int mois = 1; mois <= dureeMois; mois++) {
            BigDecimal interets  = capitalRestant.multiply(tauxMensuel, MC)
                    .setScale(SCALE, RoundingMode.HALF_UP);
            BigDecimal principal = annuite.subtract(interets)
                    .max(BigDecimal.ZERO)
                    .setScale(SCALE, RoundingMode.HALF_UP);
            capitalRestant       = capitalRestant.subtract(principal)
                    .max(BigDecimal.ZERO)
                    .setScale(SCALE, RoundingMode.HALF_UP);
            lignes.add(LigneAmortissementDTO.builder()
                    .mois(mois)
                    .annuite(annuite)
                    .principal(principal)
                    .interets(interets.max(BigDecimal.ZERO))
                    .capitalRestant(capitalRestant)
                    .build());
        }
        return lignes;
    }

    private BigDecimal coutTotalInterets(BigDecimal montant, BigDecimal tauxAnnuel, int dureeMois) {
        if (dureeMois <= 0 || montant.compareTo(BigDecimal.ZERO) == 0) return BigDecimal.ZERO;
        return buildTableau(montant, tauxAnnuel, dureeMois).stream()
                .map(LigneAmortissementDTO::getInterets)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal calculerBurnRate(List<LigneProjectionDTO> lignes) {
        List<BigDecimal> deficits = lignes.stream()
                .filter(l -> l.getFluxNet().compareTo(BigDecimal.ZERO) < 0)
                .limit(3)
                .map(l -> l.getFluxNet().abs())
                .toList();
        if (deficits.isEmpty()) return BigDecimal.ZERO;
        return deficits.stream().reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(new BigDecimal(deficits.size()), SCALE, RoundingMode.HALF_UP);
    }

    private int calculerRunway(BigDecimal tresorerie, BigDecimal burnRate) {
        if (burnRate.compareTo(BigDecimal.ZERO) <= 0) return 999;
        return tresorerie.divide(burnRate, 0, RoundingMode.FLOOR).intValue();
    }

    // ← Adapté pour CreditSimulationDTO (plus de StartupCredit entity)
    private int calculerScore(int runway, BigDecimal burnRate, BigDecimal mrr,
                              BigDecimal charges, List<CreditSimulationDTO> credits,
                              BigDecimal budget) {
        int score = 100;

        if      (runway < 3)  score -= 40;
        else if (runway < 6)  score -= 20;
        else if (runway < 12) score -= 10;

        if (charges.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal ratio = mrr.divide(charges, 4, RoundingMode.HALF_UP);
            if      (ratio.compareTo(new BigDecimal("0.5")) < 0) score -= 20;
            else if (ratio.compareTo(new BigDecimal("0.8")) < 0) score -= 10;
        }

        BigDecimal totalDette = credits.stream()
                .map(c -> nvl(c.getMontant()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal assetTotal = totalDette.add(budget);
        if (assetTotal.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal taux = totalDette.divide(assetTotal, 4, RoundingMode.HALF_UP)
                    .multiply(CENT);
            if      (taux.compareTo(new BigDecimal("70")) > 0) score -= 20;
            else if (taux.compareTo(new BigDecimal("50")) > 0) score -= 10;
        }

        return Math.max(0, Math.min(100, score));
    }

    private BigDecimal nvl(BigDecimal value) {
        return value != null ? value : BigDecimal.ZERO;
    }
}