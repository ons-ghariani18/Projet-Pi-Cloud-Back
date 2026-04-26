package com.PodCarthage.FlexBidaya.Repository;


import com.PodCarthage.FlexBidaya.Entity.BmcProposal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository


public interface BmcProposalRepository extends JpaRepository<BmcProposal, Long> {
    // Toutes les propositions d'une startup
    List<BmcProposal> findByStartupId(Integer startupId);

    // Propositions en attente d'une startup
    List<BmcProposal> findByStartupIdAndStatus(
            Integer startupId,
            BmcProposal.ProposalStatus status
    );

    // Propositions d'un membre spécifique
    List<BmcProposal> findByMemberId(Integer memberId);
}
