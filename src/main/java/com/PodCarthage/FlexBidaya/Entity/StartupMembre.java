package com.PodCarthage.FlexBidaya.Entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "startup_membres")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StartupMembre {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne
    @JsonIgnoreProperties({"membres", "credits", "hibernateLazyInitializer", "handler"})
    @JoinColumn(name = "startup_id", nullable = false)
    private Startup startup;

    @Column(nullable = false, length = 100)
    private String nomPrenom;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RoleStartup role;

    @Column(nullable = false, length = 150)
    private String email;

    @Column(nullable = false)
    @Convert(converter = StatutMembreConverter.class)
    private StatutMembre statutMembre;

    @Column(name = "magic_token", unique = true)
    private String magicToken;

    @Column(name = "token_expiry")
    private LocalDateTime tokenExpiry;

    @Column(name = "token_used")
    @Builder.Default
    private Boolean tokenUsed = false;


    // Méthode utilitaire pour vérifier la validité du token
    public boolean isTokenValid() {
        return magicToken != null
                && !Boolean.TRUE.equals(tokenUsed)  // null-safe
                && tokenExpiry != null
                && LocalDateTime.now().isBefore(tokenExpiry);
    }
}