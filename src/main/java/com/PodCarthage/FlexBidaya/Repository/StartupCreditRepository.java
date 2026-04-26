package com.PodCarthage.FlexBidaya.Repository;
import  com.PodCarthage.FlexBidaya.Entity.StartupCredit;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface StartupCreditRepository extends JpaRepository<StartupCredit, Integer> {
    List<StartupCredit> findByStartupId(Integer startupId);
}