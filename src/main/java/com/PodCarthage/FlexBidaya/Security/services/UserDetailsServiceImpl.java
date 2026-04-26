package com.PodCarthage.FlexBidaya.Security.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.PodCarthage.FlexBidaya.Entity.User;
import com.PodCarthage.FlexBidaya.Repository.UserRepository;

import jakarta.transaction.Transactional;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {

	@Autowired
	UserRepository userRepository;

	@Override
	@Transactional
	public UserDetails loadUserByUsername(String login) throws UsernameNotFoundException {
		// Cette logique permet de se connecter soit avec le pseudo, soit avec l'email
		User user = userRepository.findByUsername(login)
				.or(() -> userRepository.findByEmail(login)) // Cherche par email si le pseudo n'existe pas
				.orElseThrow(() -> new UsernameNotFoundException("Utilisateur non trouvé avec l'identifiant : " + login));

		return UserDetailsImpl.build(user);
	}
}
