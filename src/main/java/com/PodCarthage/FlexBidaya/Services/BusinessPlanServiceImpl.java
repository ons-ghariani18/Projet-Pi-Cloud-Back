package com.PodCarthage.FlexBidaya.Services;

import com.PodCarthage.FlexBidaya.DTO.BusinessPlanDTO;
import com.PodCarthage.FlexBidaya.Entity.Branch;
import com.PodCarthage.FlexBidaya.Entity.BusinessPlan;
import com.PodCarthage.FlexBidaya.Interfaces.IBusinessPlanService;
import com.PodCarthage.FlexBidaya.Repository.BranchRepository;
import com.PodCarthage.FlexBidaya.Repository.BusinessPlanRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@Transactional
public class BusinessPlanServiceImpl implements IBusinessPlanService {

    private final BusinessPlanRepository businessPlanRepository;
    private final BranchRepository      branchRepository;  // ✅ AJOUT
    private final BranchService         branchService;

    // ✅ @Lazy évite la dépendance circulaire BranchService ↔ BusinessPlanService
    public BusinessPlanServiceImpl(BusinessPlanRepository businessPlanRepository,
                                   BranchRepository branchRepository,
                                   @Lazy BranchService branchService) {
        this.businessPlanRepository = businessPlanRepository;
        this.branchRepository       = branchRepository;
        this.branchService          = branchService;
    }

    // ── Mapper Entity → DTO ────────────────────────────────────────────────────
    private BusinessPlanDTO toDTO(BusinessPlan entity) {
        return BusinessPlanDTO.builder()
                .id(entity.getId())
                .startupId(entity.getStartupId())
                .partenairesCles(entity.getPartenairesCles())
                .activitesCles(entity.getActivitesCles())
                .ressourcesCles(entity.getRessourcesCles())
                .propositionValeurs(entity.getPropositionValeurs())
                .relationsClients(entity.getRelationsClients())
                .canauxDistribution(entity.getCanauxDistribution())
                .segmentsClients(entity.getSegmentsClients())
                .structuresCouts(entity.getStructuresCouts())
                .fluxRevenus(entity.getFluxRevenus())
                .build();
    }

    // ── Mapper DTO → Entity ────────────────────────────────────────────────────
    private BusinessPlan toEntity(BusinessPlanDTO dto) {
        return BusinessPlan.builder()
                .startupId(dto.getStartupId())
                .partenairesCles(dto.getPartenairesCles())
                .activitesCles(dto.getActivitesCles())
                .ressourcesCles(dto.getRessourcesCles())
                .propositionValeurs(dto.getPropositionValeurs())
                .relationsClients(dto.getRelationsClients())
                .canauxDistribution(dto.getCanauxDistribution())
                .segmentsClients(dto.getSegmentsClients())
                .structuresCouts(dto.getStructuresCouts())
                .fluxRevenus(dto.getFluxRevenus())
                .build();
    }

    // ── CREATE ─────────────────────────────────────────────────────────────────
    @Override
    public BusinessPlanDTO createBusinessPlan(BusinessPlanDTO dto) {
        log.info("Création BP pour startupId={}", dto.getStartupId());

        // 1. Sauvegarder le BusinessPlan en base
        BusinessPlan saved = businessPlanRepository.save(toEntity(dto));

        // 2. Maintenant que le BP existe, gérer la branche "main"
        boolean mainExists = branchRepository
                .findByStartupIdAndNom(dto.getStartupId(), "main")
                .isPresent();

        if (!mainExists) {
            // ✅ "main" n'existe pas encore → la créer avec le vrai snapshot
            Map<String, List<String>> snapshot =
                    branchService.buildSnapshotFromBusinessPlan(dto.getStartupId());

            Branch main = new Branch();
            main.setId(UUID.randomUUID().toString());
            main.setNom("main");
            main.setStartupId(dto.getStartupId());
            main.setMembreId(null);
            main.setBmcSnapshot(snapshot);
            branchRepository.save(main);
            log.info("[BP] Branche 'main' créée avec snapshot réel pour startupId={}",
                    dto.getStartupId());
        } else {
            // ✅ "main" existe déjà (startups migrées) → synchroniser
            branchService.syncMainBranchWithBusinessPlan(dto.getStartupId());
            log.info("[BP] Branche 'main' synchronisée pour startupId={}",
                    dto.getStartupId());
        }

        return toDTO(saved);
    }

    // ── READ ───────────────────────────────────────────────────────────────────
    @Override
    @Transactional(readOnly = true)
    public BusinessPlanDTO getBusinessPlanById(Long id) {
        log.info("Récupération BP id={}", id);
        return toDTO(businessPlanRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Business plan introuvable id : " + id)));
    }

    @Override
    @Transactional(readOnly = true)
    public List<BusinessPlanDTO> getAllBusinessPlans() {
        log.info("Récupération de tous les BPs");
        return businessPlanRepository.findAll()
                .stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<BusinessPlanDTO> getBusinessPlansByStartupId(Long startupId) {
        log.info("BPs pour startupId={}", startupId);
        return businessPlanRepository.findByStartupId(startupId)
                .stream().map(this::toDTO).collect(Collectors.toList());
    }

    // ── UPDATE ─────────────────────────────────────────────────────────────────
    @Override
    public BusinessPlanDTO updateBusinessPlan(Long id, BusinessPlanDTO dto) {
        log.info("Update BP id={}", id);
        BusinessPlan existing = businessPlanRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Business plan introuvable id : " + id));

        existing.setStartupId(dto.getStartupId());
        existing.setPartenairesCles(dto.getPartenairesCles());
        existing.setActivitesCles(dto.getActivitesCles());
        existing.setRessourcesCles(dto.getRessourcesCles());
        existing.setPropositionValeurs(dto.getPropositionValeurs());
        existing.setRelationsClients(dto.getRelationsClients());
        existing.setCanauxDistribution(dto.getCanauxDistribution());
        existing.setSegmentsClients(dto.getSegmentsClients());
        existing.setStructuresCouts(dto.getStructuresCouts());
        existing.setFluxRevenus(dto.getFluxRevenus());

        BusinessPlan updated = businessPlanRepository.save(existing);

        // ✅ Sync "main" après chaque update du BMC
        branchService.syncMainBranchWithBusinessPlan(dto.getStartupId());
        log.info("BP id={} mis à jour, 'main' synchronisée", updated.getId());

        return toDTO(updated);
    }

    // ── DELETE ─────────────────────────────────────────────────────────────────
    @Override
    public void deleteBusinessPlan(Long id) {
        log.info("Suppression BP id={}", id);
        if (!businessPlanRepository.existsById(id))
            throw new EntityNotFoundException("Business plan introuvable id : " + id);
        businessPlanRepository.deleteById(id);
        log.info("BP id={} supprimé", id);
    }

    @Override
    public void deleteBusinessPlansByStartupId(Long startupId) {
        log.info("Suppression BPs startupId={}", startupId);
        businessPlanRepository.deleteByStartupId(startupId);
    }
}