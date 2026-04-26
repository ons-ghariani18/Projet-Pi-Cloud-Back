package com.PodCarthage.FlexBidaya.Controller;

import com.PodCarthage.FlexBidaya.Entity.User;
import com.PodCarthage.FlexBidaya.Repository.StartupRepository;
import com.PodCarthage.FlexBidaya.Repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/debug")
@RequiredArgsConstructor
public class DebugController {

    private final StartupRepository startupRepository;
    private final UserRepository userRepository;

    @GetMapping("/startups")
    public List<String> getStartups() {
        return startupRepository.findAll().stream()
                .map(s -> "Startup: " + s.getNom() + " | Owner: " + 
                     (s.getEntrepreneur() != null ? s.getEntrepreneur().getUsername() + " (ID:" + s.getEntrepreneur().getId() + ")" : "NULL"))
                .collect(Collectors.toList());
    }

    @GetMapping("/whoami")
    public String whoami() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) return "No Auth";
        String username = auth.getName();
        User user = userRepository.findByUsername(username).orElse(null);
        if (user == null) return "User " + username + " not found in DB";
        
        return "Username: " + username + " | ID: " + user.getId() + " | Class: " + user.getClass().getName() + " | Roles: " + user.getRoles();
    }
}
