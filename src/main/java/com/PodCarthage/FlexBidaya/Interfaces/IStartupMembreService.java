package com.PodCarthage.FlexBidaya.Interfaces;


import com.PodCarthage.FlexBidaya.Entity.StartupMembre;
import java.util.List;

public interface IStartupMembreService {

    StartupMembre createMembre(Integer startupId, StartupMembre membre);
    List<StartupMembre> getAllMembresByStartup(Integer startupId);
    StartupMembre getMembreById(Integer id);
    StartupMembre updateMembre(Integer id, StartupMembre membre);
    void deleteMembre(Integer id);

}
