package com.PodCarthage.FlexBidaya.Repository;

import com.PodCarthage.FlexBidaya.Entity.Startup;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface StartupRepository extends JpaRepository<Startup, Integer> {

    // Déjà existants
    @Query("SELECT DISTINCT s FROM Startup s " +
            "LEFT JOIN FETCH s.membres " +
            "LEFT JOIN FETCH s.credits " +
            "WHERE s.id = :id")
    Optional<Startup> findByIdWithDetails(@Param("id") Integer id);

    @Query("SELECT DISTINCT s FROM Startup s " +
            "LEFT JOIN FETCH s.membres " +
            "LEFT JOIN FETCH s.credits")
    List<Startup> findAllWithDetails();

    List<Startup> findByEntrepreneur_Id(Long entrepreneurId);

    @Query("SELECT DISTINCT s FROM Startup s " +
            "LEFT JOIN FETCH s.membres " +
            "LEFT JOIN FETCH s.credits " +
            "WHERE s.entrepreneur.id = :entrepreneurId")
    List<Startup> findAllWithDetailsByEntrepreneurId(@Param("entrepreneurId") Long entrepreneurId);

    // Ajouté pour SimulationFinanciereService
    @Query("""
        SELECT s FROM Startup s
        WHERE s.statut = 'Active'
          AND s.mrr IS NOT NULL
          AND s.mrr > 0
          AND s.entrepreneur.id = :entrepreneurId
    """)
    List<Startup> findActivesAvecMrrByEntrepreneur(@Param("entrepreneurId") Long entrepreneurId);
}