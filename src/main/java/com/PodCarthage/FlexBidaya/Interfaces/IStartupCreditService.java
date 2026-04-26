package com.PodCarthage.FlexBidaya.Interfaces;

import com.PodCarthage.FlexBidaya.Entity.StartupCredit;
import java.util.List;
public interface IStartupCreditService {
    StartupCredit createCredit(Integer startupId, StartupCredit credit);
    List<StartupCredit> getAllCreditsByStartup(Integer startupId);
    StartupCredit getCreditById(Integer id);
    StartupCredit updateCredit(Integer id, StartupCredit credit);
    void deleteCredit(Integer id);

}
