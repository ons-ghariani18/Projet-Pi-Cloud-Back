package com.PodCarthage.FlexBidaya.Repository;


import com.PodCarthage.FlexBidaya.Entity.BusinessPlan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BusinessPlanRepository  extends JpaRepository<BusinessPlan, Long> {

    /**
     * Trouve tous les business plans d'une startup donnée.
     */
    List<BusinessPlan> findByStartupId(Long startupId);

    /**
     * Trouve le business plan d'une startup (un seul attendu).
     */
    Optional<BusinessPlan> findFirstByStartupId(Long startupId);

    /**
     * Vérifie si une startup a déjà un business plan.
     */
    boolean existsByStartupId(Long startupId);

    /**
     * Supprime tous les business plans d'une startup.
     */
    void deleteByStartupId(Long startupId);

}
