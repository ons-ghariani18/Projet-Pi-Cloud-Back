package com.PodCarthage.FlexBidaya.Controller;

import java.util.*;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.web.bind.annotation.*;
import com.PodCarthage.FlexBidaya.Entity.*;
import com.PodCarthage.FlexBidaya.Playload.*;
import com.PodCarthage.FlexBidaya.Repository.*;
import com.PodCarthage.FlexBidaya.Security.jwt.JwtUtils;
import com.PodCarthage.FlexBidaya.Security.services.UserDetailsImpl;
import com.PodCarthage.FlexBidaya.Services.UserServiceImpl;
import jakarta.servlet.http.*;
import jakarta.validation.Valid;

@CrossOrigin(origins = "http://localhost:4200")
@RequestMapping("/api/auth")
@RestController
public class AuthController {

    @Autowired AuthenticationManager authenticationManager;
    @Autowired PasswordEncoder passwordEncoder;
    @Autowired UserRepository userRepository;
    @Autowired RoleRepository roleRepository;
    @Autowired JwtUtils jwtUtils;

    @PostMapping("/signin")
    public ResponseEntity<?> authenticateUser(@Valid @RequestBody LoginRequest loginRequest) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(loginRequest.getUsername(), loginRequest.getPassword()));
            SecurityContextHolder.getContext().setAuthentication(authentication);
            String jwt = jwtUtils.generateJwtToken(authentication);
            UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
            List<String> roles = userDetails.getAuthorities().stream().map(item -> item.getAuthority()).collect(Collectors.toList());
            return ResponseEntity.ok(new JwtResponse(userDetails.getId(), userDetails.getUsername(), userDetails.getEmail(), roles, jwt));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new Message("Identifiants incorrects"));
        }
    }

    @PostMapping("/signup")
    public ResponseEntity<?> registerUser(@Valid @RequestBody SignupRequest signUpRequest) {
        if (userRepository.existsByUsername(signUpRequest.getUsername())) return ResponseEntity.badRequest().body("Pseudo déjà pris!");
        if (userRepository.existsByEmail(signUpRequest.getEmail())) return ResponseEntity.badRequest().body("Email déjà utilisé!");
        User user = createUserByRole(signUpRequest);
        user.setRoles(setRoles(signUpRequest.getRoles()));
        userRepository.save(user);
        return ResponseEntity.ok("Utilisateur inscrit avec succès!");
    }

    private User createUserByRole(SignupRequest req) {
        String role = (req.getRoles() != null && !req.getRoles().isEmpty()) ? req.getRoles().get(0).toLowerCase() : "user";
        String pass = passwordEncoder.encode(req.getPassword());
        User user;
        switch (role) {
            case "entrepreneur": user = new Entrepreneur(req.getUsername(), req.getEmail(), pass, req.getStartupDescription()); break;
            case "expert": Expert ex = new Expert(req.getUsername(), req.getEmail(), pass); ex.setDomaine(req.getDomaine()); user = ex; break;
            case "organisateur": Organisateur org = new Organisateur(req.getUsername(), req.getEmail(), pass); org.setOrganisation(req.getOrganisation()); user = org; break;
            default: user = new User(req.getUsername(), req.getEmail(), pass);
        }
        user.setTel(req.getTel());
        return user;
    }

    private Set<Role> setRoles(List<String> strRoles) {
        Set<Role> roles = new HashSet<>();
        if (strRoles == null) roles.add(roleRepository.findByName(numrole.ROLE_USER).get());
        else {
            strRoles.forEach(r -> {
                switch (r.toLowerCase()) {
                    case "admin": roles.add(roleRepository.findByName(numrole.ROLE_ADMIN).get()); break;
                    case "entrepreneur": roles.add(roleRepository.findByName(numrole.ROLE_ENTREPRENEUR).get()); break;
                    case "expert": roles.add(roleRepository.findByName(numrole.ROLE_EXPERT).get()); break;
                    case "organisateur": roles.add(roleRepository.findByName(numrole.ROLE_ORGANISATEUR).get()); break;
                    default: roles.add(roleRepository.findByName(numrole.ROLE_USER).get());
                }
            });
        }
        return roles;
    }
}
