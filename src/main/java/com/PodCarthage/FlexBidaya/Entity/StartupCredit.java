package com.PodCarthage.FlexBidaya.Entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "startup_credits")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StartupCredit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne
    @JsonIgnoreProperties({"membres", "credits"})
    @JoinColumn(name = "startup_id", nullable = false)
    private Startup startup;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal montant;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal tauxInteret;

    @Column(nullable = false)
    private Integer dureeMois;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Source source;
}
