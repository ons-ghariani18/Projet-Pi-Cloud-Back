package com.PodCarthage.FlexBidaya.Security.services;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.PodCarthage.FlexBidaya.Entity.User;
import com.fasterxml.jackson.annotation.JsonIgnore;

public class UserDetailsImpl implements UserDetails {
    private static final long serialVersionUID = 1L;
    private Long id;
    private String username;
    private String email;

    @JsonIgnore
    private String password;
    private Collection<? extends GrantedAuthority> authorities;

    // Propriétés spécifiques aux nouvelles classes d'utilisateurs
    private String associationName;    // Pour RespAssociation
    private String associationField;   // Pour RespAssociation
    private String specialization;     // Pour Consultant
    private Integer experienceYears;   // Pour Consultant
    private Double hourlyRate;         // Pour Consultant
    private String projectDomain;      // Pour ChefProjet
    private Integer teamSize;          // Pour ChefProjet

    public UserDetailsImpl(Long id, String username, String email, String password,
            Collection<? extends GrantedAuthority> authorities, String associationName, 
            String associationField, String specialization, Integer experienceYears, 
            Double hourlyRate, String projectDomain, Integer teamSize) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.password = password;
        this.authorities = authorities;
        this.associationName = associationName;
        this.associationField = associationField;
        this.specialization = specialization;
        this.experienceYears = experienceYears;
        this.hourlyRate = hourlyRate;
        this.projectDomain = projectDomain;
        this.teamSize = teamSize;
    }

    public static UserDetailsImpl build(User user) {
        List<GrantedAuthority> authorities = user.getRoles().stream()
                .map(role -> new SimpleGrantedAuthority(role.getName().name()))
                .collect(Collectors.toList());

        // Propriétés spécifiques aux nouvelles classes d'utilisateurs
        String associationName = null;
        String associationField = null;
        String specialization = null;
        Integer experienceYears = null;
        Double hourlyRate = null;
        String projectDomain = null;
        Integer teamSize = null;

       /* if (user instanceof RespAssociation) {
            RespAssociation respAssociation = (RespAssociation) user;
        } else if (user instanceof Consultant) {
            Consultant consultant = (Consultant) user;
        
        } else if (user instanceof ChefProjet) {
            ChefProjet chefProjet = (ChefProjet) user;
           
        }
*/
        // Définir des valeurs par défaut si null
        if (associationName == null) associationName = "";
        if (associationField == null) associationField = "";
        if (specialization == null) specialization = "";
        if (experienceYears == null) experienceYears = 0;
        if (hourlyRate == null) hourlyRate = 0.0;
        if (projectDomain == null) projectDomain = "";
        if (teamSize == null) teamSize = 0;

        return new UserDetailsImpl(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getPassword(),
                authorities,
                associationName,
                associationField,
                specialization,
                experienceYears,
                hourlyRate,
                projectDomain,
                teamSize);
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    public Long getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return username;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        UserDetailsImpl user = (UserDetailsImpl) o;
        return Objects.equals(id, user.id);
    }

    // Getters pour les nouvelles propriétés
    public String getAssociationName() {
        return associationName;
    }

    public String getAssociationField() {
        return associationField;
    }

    public String getSpecialization() {
        return specialization;
    }

    public Integer getExperienceYears() {
        return experienceYears;
    }

    public Double getHourlyRate() {
        return hourlyRate;
    }

    public String getProjectDomain() {
        return projectDomain;
    }

    public Integer getTeamSize() {
        return teamSize;
    }
}