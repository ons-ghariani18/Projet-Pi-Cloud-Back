package com.PodCarthage.FlexBidaya.Interfaces;

import com.PodCarthage.FlexBidaya.DTO.ProposeRequest;
import com.PodCarthage.FlexBidaya.Entity.BmcProposal;

import java.util.List;

public interface IBmcProposalService {
    BmcProposal createProposal(ProposeRequest request);
    List<BmcProposal> getPendingProposals(Integer startupId);
    List<BmcProposal> getAllProposals(Integer startupId);
    BmcProposal approveProposal(Long proposalId);
    BmcProposal rejectProposal(Long proposalId);

}
