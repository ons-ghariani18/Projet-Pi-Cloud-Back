package com.PodCarthage.FlexBidaya.Services;

import com.PodCarthage.FlexBidaya.DTO.ProposeRequest;
import com.PodCarthage.FlexBidaya.Entity.BmcProposal;
import com.PodCarthage.FlexBidaya.Entity.Branch;
import com.PodCarthage.FlexBidaya.Entity.StartupMembre;
import com.PodCarthage.FlexBidaya.Interfaces.IBmcProposalService;
import com.PodCarthage.FlexBidaya.Repository.BmcProposalRepository;
import com.PodCarthage.FlexBidaya.Repository.BranchRepository;
import com.PodCarthage.FlexBidaya.Repository.StartupMembreRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Lazy;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@Service
@Transactional
public class BmcProposalServiceImpl implements IBmcProposalService {

    private final BmcProposalRepository   proposalRepository;
    private final StartupMembreRepository membreRepository;
    private final BranchRepository        branchRepository;
    private final BranchService           branchService;  // ✅ AJOUT
    private final JavaMailSender          mailSender;

    // ✅ @Lazy sur BranchService pour éviter dépendance circulaire
    public BmcProposalServiceImpl(
            BmcProposalRepository proposalRepository,
            StartupMembreRepository membreRepository,
            BranchRepository branchRepository,
            @Lazy BranchService branchService,
            JavaMailSender mailSender) {
        this.proposalRepository = proposalRepository;
        this.membreRepository   = membreRepository;
        this.branchRepository   = branchRepository;
        this.branchService      = branchService;
        this.mailSender         = mailSender;
    }

    // ── Membre propose une modification ───────────────────────────────────────
    @Override
    public BmcProposal createProposal(ProposeRequest request) {

        StartupMembre membre = membreRepository
                .findByMagicToken(request.getToken())
                .orElseThrow(() -> new RuntimeException("Token invalide"));

        if (!membre.isTokenValid()) {
            throw new RuntimeException("Token expiré ou invalide");
        }

        // 1. Sauvegarder la proposal comme avant
        BmcProposal proposal = BmcProposal.builder()
                .startup(membre.getStartup())
                .member(membre)
                .blockName(request.getBlockName())
                .oldValue(request.getOldValue())
                .newValue(request.getNewValue())
                .build();
        proposalRepository.save(proposal);

        // ✅ 2. Écrire le changement dans la branche du membre
        //    Si la branche n'existe pas encore → la créer automatiquement
        Long startupId = membre.getStartup().getId().longValue();
        String membreId = membre.getId().toString();
        String branchName = "membre-" + membre.getNomPrenom()
                .toLowerCase()
                .replaceAll("\\s+", "-"); // ex: "membre-alice-martin"

        Branch memberBranch = branchRepository
                .findByStartupIdAndMembreId(startupId, membreId)
                .orElseGet(() -> {
                    // Créer la branche du membre (fork depuis main)
                    Branch newBranch = branchService.createBranch(
                            branchName, startupId, null
                    );
                    newBranch.setMembreId(membreId);
                    return branchRepository.save(newBranch);
                });

        // ✅ 3. Appliquer le changement proposé dans la branche du membre
        List<String> newTags = parseValue(request.getNewValue());
        branchService.updateBloc(memberBranch.getId(), request.getBlockName(), newTags);

        // 4. Notifier l'entrepreneur par email
        notifyEntrepreneur(proposal, membre);

        return proposal;
    }

    // ── Approuver → la branche du membre sera mergée dans main ───────────────
    @Override
    public BmcProposal approveProposal(Long proposalId) {
        BmcProposal proposal = proposalRepository.findById(proposalId)
                .orElseThrow(() -> new RuntimeException("Proposition introuvable"));
        proposal.setStatus(BmcProposal.ProposalStatus.APPROVED);
        proposal.setReviewedAt(LocalDateTime.now());
        return proposalRepository.save(proposal);
        // ℹ️ Le merge réel se fait via MergeController quand
        //    l'entrepreneur clique "Merger" dans l'onglet versioning
    }

    // ── Rejeter ───────────────────────────────────────────────────────────────
    @Override
    public BmcProposal rejectProposal(Long proposalId) {
        BmcProposal proposal = proposalRepository.findById(proposalId)
                .orElseThrow(() -> new RuntimeException("Proposition introuvable"));
        proposal.setStatus(BmcProposal.ProposalStatus.REJECTED);
        proposal.setReviewedAt(LocalDateTime.now());
        return proposalRepository.save(proposal);
    }

    @Override
    public List<BmcProposal> getPendingProposals(Integer startupId) {
        return proposalRepository.findByStartupIdAndStatus(
                startupId, BmcProposal.ProposalStatus.PENDING);
    }

    @Override
    public List<BmcProposal> getAllProposals(Integer startupId) {
        return proposalRepository.findByStartupId(startupId);
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    /**
     * Convertit la valeur texte de la proposal en List de tags.
     * Gère : "Tag1;Tag2", "Tag1,Tag2", "Tag1" (texte simple)
     */
    private List<String> parseValue(String value) {
        if (value == null || value.isBlank()) return List.of();
        return Arrays.stream(value.split("[;,]"))
                .map(String::trim)
                .filter(s -> !s.isBlank())
                .toList();
    }

    private void notifyEntrepreneur(BmcProposal proposal, StartupMembre membre) {
        try {
            String email = membre.getStartup().getEntrepreneur().getEmail();
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(email);
            message.setSubject("Nouvelle proposition — Bloc : " + proposal.getBlockName());
            message.setText(
                    "Le membre " + membre.getNomPrenom() + " a proposé une modification :\n\n"
                            + "Bloc      : " + proposal.getBlockName() + "\n"
                            + "Ancienne  : " + proposal.getOldValue()  + "\n"
                            + "Nouvelle  : " + proposal.getNewValue()  + "\n\n"
                            + "Sa branche 'membre-" + membre.getNomPrenom() + "' a été mise à jour.\n"
                            + "Connectez-vous pour merger ou rejeter."
            );
            mailSender.send(message);
        } catch (Exception e) {
            System.err.println("Erreur email : " + e.getMessage());
        }
    }
}