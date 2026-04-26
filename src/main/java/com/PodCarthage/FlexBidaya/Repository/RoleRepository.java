package com.PodCarthage.FlexBidaya.Repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.PodCarthage.FlexBidaya.Entity.Role;
import com.PodCarthage.FlexBidaya.Entity.numrole;

@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {
	Optional<Role> findByName(numrole name);
}