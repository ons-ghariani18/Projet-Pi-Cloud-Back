package com.PodCarthage.FlexBidaya.Repository;

import com.PodCarthage.FlexBidaya.Entity.StartupCredit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface StartupCreditRepository extends JpaRepository<StartupCredit, Integer> {

    // Déjà existant
    List<StartupCredit> findByStartupId(Integer startupId);

    // Ajouté pour SimulationFinanciereService
    @Query("""
        SELECT c FROM StartupCredit c
        WHERE c.startup.id = :startupId
          AND c.dureeMois > 0
          AND c.montant > 0
    """)
    List<StartupCredit> findActifsParStartup(@Param("startupId") Integer startupId);

    // Ajouté pour SimulationFinanciereService
    boolean existsByStartupIdAndId(Integer startupId, Integer creditId);
}