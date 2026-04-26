package com.PodCarthage.FlexBidaya.Repository;

import com.PodCarthage.FlexBidaya.Entity.Commit;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CommitRepository extends JpaRepository<Commit, String> {
}
