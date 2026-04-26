package com.PodCarthage.FlexBidaya.Repository;

import com.PodCarthage.FlexBidaya.Entity.Startup;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface StartupRepository extends JpaRepository<Startup, Integer> {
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
}