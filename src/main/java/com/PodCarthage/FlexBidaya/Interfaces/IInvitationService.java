package com.PodCarthage.FlexBidaya.Interfaces;


import com.PodCarthage.FlexBidaya.DTO.InviteMembreRequest;
import com.PodCarthage.FlexBidaya.Entity.StartupMembre;

import java.util.List;

public interface IInvitationService {
    StartupMembre inviteMembre(Integer startupId, InviteMembreRequest request);
    List<StartupMembre> getMembresByStartup(Integer startupId);
    StartupMembre validateAndConsumeToken(String token);
}
