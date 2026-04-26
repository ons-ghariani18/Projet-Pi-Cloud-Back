package com.PodCarthage.FlexBidaya.Interfaces;


import com.PodCarthage.FlexBidaya.Entity.Startup;
import java.util.List;

public interface IStartupService {


    Startup createStartup(Startup startup);
    Startup getStartupWithDetails(Integer id);  // avec membres + credits

    List<Startup> getAllStartups();
    Startup getStartupById(Integer id);// sans détails

    List<Startup> getAllWithDetails();          // avec membres + credits

    Startup updateStartup(Integer id, Startup startup);
    void deleteStartup(Integer id);

    List<Startup> getMyStartups(Long entrepreneurId);
    List<Startup> getMyStartupsWithDetails(Long entrepreneurId);
}
