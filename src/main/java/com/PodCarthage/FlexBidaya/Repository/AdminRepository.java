package com.PodCarthage.FlexBidaya.Repository;

import com.PodCarthage.FlexBidaya.Entity.Admin;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AdminRepository extends JpaRepository<Admin, Long> {
}