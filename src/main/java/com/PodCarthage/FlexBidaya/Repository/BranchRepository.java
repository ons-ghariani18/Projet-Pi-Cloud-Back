package com.PodCarthage.FlexBidaya.Repository;

import com.PodCarthage.FlexBidaya.Entity.Branch;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface  BranchRepository extends JpaRepository<Branch, String> {
    List<Branch> findByStartupId(Long startupId);
    Optional<Branch> findByStartupIdAndNom(Long startupId, String nom);
    boolean existsByStartupIdAndMembreId(Long startupId, String membreId);
    Optional<Branch> findByStartupIdAndMembreId(Long startupId, String membreId);

}