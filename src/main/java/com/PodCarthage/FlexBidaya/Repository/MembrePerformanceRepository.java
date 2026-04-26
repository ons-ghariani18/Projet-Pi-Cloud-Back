package com.PodCarthage.FlexBidaya.Repository;

import com.PodCarthage.FlexBidaya.Entity.StartupMembre;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface MembrePerformanceRepository extends Repository<StartupMembre, Integer> {

    @Query(value = """
            SELECT
              m.id AS membre_id,
              m.nom_prenom AS nom_prenom,
              m.role AS role,
              COUNT(p.id) AS total_propositions,
              SUM(CASE WHEN p.status = 'APPROVED' THEN 1 ELSE 0 END) AS approved,
              SUM(CASE WHEN p.status = 'REJECTED' THEN 1 ELSE 0 END) AS rejected,
              ROUND(
                SUM(CASE WHEN p.status = 'APPROVED' THEN 1 ELSE 0 END) * 100.0
                / NULLIF(COUNT(p.id), 0), 1
              ) AS taux_approbation,
              TIMESTAMPDIFF(
                HOUR,
                (m.token_expiry - INTERVAL 7 DAY),
                MIN(p.created_at)
              ) AS heures_avant_premiere_action,
              TIMESTAMPDIFF(
                HOUR,
                (m.token_expiry - INTERVAL 7 DAY),
                m.token_expiry
              ) AS fenetre_totale_heures,
              ROUND(
                TIMESTAMPDIFF(
                  HOUR,
                  (m.token_expiry - INTERVAL 7 DAY),
                  MIN(p.created_at)
                ) * 100.0
                / NULLIF(
                  TIMESTAMPDIFF(HOUR, (m.token_expiry - INTERVAL 7 DAY), m.token_expiry),
                  0
                ),
                1
              ) AS pct_fenetre_utilisee
            FROM startup_membres m
            LEFT JOIN bmc_proposals p
              ON p.member_id = m.id
             AND p.startup_id = :startupId
            WHERE m.startup_id = :startupId
            GROUP BY m.id, m.nom_prenom, m.role, m.token_expiry
            """, nativeQuery = true)
    List<Object[]> getMembrePerformanceByStartupId(@Param("startupId") Integer startupId);
}
