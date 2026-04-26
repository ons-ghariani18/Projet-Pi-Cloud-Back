package com.PodCarthage.FlexBidaya.Repository;

import com.PodCarthage.FlexBidaya.Entity.StartupMembre;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StartupMembreRepository extends JpaRepository<StartupMembre, Integer> {

    List<StartupMembre> findByStartupId(Integer startupId);

    Optional<StartupMembre> findByMagicToken(String magicToken);

    Optional<StartupMembre> findByIdAndStartup_Entrepreneur_Id(Integer memberId, Long entrepreneurId);
}
