package com.PodCarthage.FlexBidaya.Entity;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "bmc_proposals")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BmcProposal {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Startup concernée
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "startup_id", nullable = false)
    private Startup startup;

    // Membre qui propose la modification
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id", nullable = false)
    private StartupMembre member;

    // Bloc BMC concerné (ex: "proposition", "segments")
    @Column(name = "block_name", nullable = false)
    private String blockName;

    // Valeur actuelle
    @Column(name = "old_value", columnDefinition = "TEXT")
    private String oldValue;

    // Valeur proposée
    @Column(name = "new_value", columnDefinition = "TEXT", nullable = false)
    private String newValue;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private ProposalStatus status = ProposalStatus.PENDING;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "reviewed_at")
    private LocalDateTime reviewedAt;

    // Enum imbriqué
    public enum ProposalStatus {
        PENDING, APPROVED, REJECTED
    }
}
