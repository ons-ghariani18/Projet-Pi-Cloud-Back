package com.PodCarthage.FlexBidaya.Interfaces;


import com.PodCarthage.FlexBidaya.DTO.BusinessPlanDTO;

import java.util.List;

public interface IBusinessPlanService {
    // ── CREATE ─────────────────────────────────────────────────────────────────

    /**
     * Crée un nouveau business plan pour une startup.
     *
     * @param dto les données du business plan à créer
     * @return le business plan créé avec son ID généré
     */
    BusinessPlanDTO createBusinessPlan(BusinessPlanDTO dto);

    // ── READ ───────────────────────────────────────────────────────────────────

    /**
     * Récupère un business plan par son identifiant.
     *
     * @param id l'identifiant du business plan
     * @return le business plan trouvé
     */
    BusinessPlanDTO getBusinessPlanById(Long id);

    /**
     * Récupère tous les business plans existants.
     *
     * @return liste de tous les business plans
     */
    List<BusinessPlanDTO> getAllBusinessPlans();

    /**
     * Récupère tous les business plans d'une startup donnée.
     *
     * @param startupId l'identifiant de la startup
     * @return liste des business plans de la startup
     */
    List<BusinessPlanDTO> getBusinessPlansByStartupId(Long startupId);

    // ── UPDATE ─────────────────────────────────────────────────────────────────

    /**
     * Met à jour un business plan existant.
     *
     * @param id  l'identifiant du business plan à mettre à jour
     * @param dto les nouvelles données
     * @return le business plan mis à jour
     */
    BusinessPlanDTO updateBusinessPlan(Long id, BusinessPlanDTO dto);

    // ── DELETE ─────────────────────────────────────────────────────────────────

    /**
     * Supprime un business plan par son identifiant.
     *
     * @param id l'identifiant du business plan à supprimer
     */
    void deleteBusinessPlan(Long id);

    /**
     * Supprime tous les business plans d'une startup.
     *
     * @param startupId l'identifiant de la startup
     */
    void deleteBusinessPlansByStartupId(Long startupId);
}
