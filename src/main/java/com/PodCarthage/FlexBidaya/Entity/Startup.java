package com.PodCarthage.FlexBidaya.Entity;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;


@Entity
@Table(name = "startups")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Startup {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, length = 100)
    private String nom;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Secteur secteur;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Stade stade;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Statut statut = Statut.Active;

    private LocalDate dateCreation;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TypeClient typeClient;

    @Column(precision = 15, scale = 2)
    private BigDecimal mrr = BigDecimal.ZERO;

    @Column(precision = 15, scale = 2)
    private BigDecimal budgetInitial = BigDecimal.ZERO;

    @OneToMany(mappedBy = "startup", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnoreProperties("startup")
    private Set<StartupMembre> membres;


    @OneToMany(mappedBy = "startup", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnoreProperties("startup")
    private Set<StartupCredit> credits;


    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "entrepreneur_id", nullable = false)

    @JsonIgnoreProperties({"startups", "password", "roles", "membres",
            "hibernateLazyInitializer", "handler"})
    private Entrepreneur entrepreneur;

}