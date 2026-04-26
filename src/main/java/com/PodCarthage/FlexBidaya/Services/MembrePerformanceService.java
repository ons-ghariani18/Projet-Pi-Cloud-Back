package com.PodCarthage.FlexBidaya.Services;

import com.PodCarthage.FlexBidaya.DTO.MembrePerformanceDTO;
import com.PodCarthage.FlexBidaya.Entity.Startup;
import com.PodCarthage.FlexBidaya.Entity.StartupMembre;
import com.PodCarthage.FlexBidaya.Entity.StatutMembre;
import com.PodCarthage.FlexBidaya.Entity.User;
import com.PodCarthage.FlexBidaya.Repository.MembrePerformanceRepository;
import com.PodCarthage.FlexBidaya.Repository.StartupMembreRepository;
import com.PodCarthage.FlexBidaya.Repository.StartupRepository;
import com.PodCarthage.FlexBidaya.Repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MembrePerformanceService {

    private final MembrePerformanceRepository performanceRepository;
    private final StartupRepository startupRepository;
    private final StartupMembreRepository startupMembreRepository;
    private final UserRepository userRepository;
    private final JavaMailSender mailSender;

    @Value("${app.frontend.url}")
    private String frontendUrl;

    @Value("${app.magic-token.expiry-days:7}")
    private int expiryDays;

    public List<MembrePerformanceDTO> getPerformanceByStartup(Integer startupId) {
        Long entrepreneurId = getConnectedUserId();
        ensureStartupOwnedByUser(startupId, entrepreneurId);

        return performanceRepository.getMembrePerformanceByStartupId(startupId)
                .stream()
                .map(this::mapRowToDto)
                .toList();
    }

    public StartupMembre suspendreMembre(Integer memberId) {
        StartupMembre membre = getOwnedMember(memberId);
        membre.setStatutMembre(StatutMembre.SUSPENDU);
        return startupMembreRepository.save(membre);
    }

    public StartupMembre revoquerMembre(Integer memberId) {
        StartupMembre membre = getOwnedMember(memberId);
        membre.setTokenExpiry(LocalDateTime.now().minusHours(1));
        membre.setTokenUsed(true);
        return startupMembreRepository.save(membre);
    }

    public StartupMembre relancerMembre(Integer memberId) {
        StartupMembre membre = getOwnedMember(memberId);

        String token = UUID.randomUUID().toString();
        membre.setMagicToken(token);
        membre.setTokenUsed(false);
        membre.setTokenExpiry(LocalDateTime.now().plusDays(expiryDays));
        StartupMembre updated = startupMembreRepository.save(membre);

        sendInvitationEmail(updated, updated.getStartup().getNom());
        return updated;
    }

    private MembrePerformanceDTO mapRowToDto(Object[] row) {
        Integer totalPropositions = toInteger(row[3]);
        Double tauxApprobation = toDouble(row[6]);
        Double heuresAvantPremiereAction = toDouble(row[7]);
        Double fenetreTotaleHeures = toDouble(row[8]);
        Double pctFenetreUtilisee = toDouble(row[9]);

        double score = (safe(tauxApprobation) * 0.40)
                + ((100 - safe(pctFenetreUtilisee)) * 0.40)
                + (Math.min(totalPropositions * 5, 100) * 0.20);

        return MembrePerformanceDTO.builder()
                .membreId(toInteger(row[0]))
                .nomPrenom(toStringValue(row[1]))
                .role(toStringValue(row[2]))
                .totalPropositions(totalPropositions)
                .totalApproved(toInteger(row[4]))
                .totalRejected(toInteger(row[5]))
                .tauxApprobation(tauxApprobation)
                .tempsAvantPremiereAction(heuresAvantPremiereAction)
                .fenetreTotaleHeures(fenetreTotaleHeures)
                .pctFenetreUtilisee(pctFenetreUtilisee)
                .scoreGlobal(roundOne(score))
                .niveauEngagement(resolveNiveauEngagement(totalPropositions, heuresAvantPremiereAction))
                .build();
    }

    private String resolveNiveauEngagement(Integer totalPropositions, Double heuresAvantPremiereAction) {
        if (totalPropositions == null || totalPropositions == 0) {
            return "Inactif ❌";
        }
        if (heuresAvantPremiereAction != null && heuresAvantPremiereAction < 2) {
            return "Très engagé ⭐⭐⭐";
        }
        if (heuresAvantPremiereAction != null && heuresAvantPremiereAction < 48) {
            return "Engagé ⭐⭐";
        }
        return "Peu engagé ⭐";
    }

    private StartupMembre getOwnedMember(Integer memberId) {
        Long entrepreneurId = getConnectedUserId();
        return startupMembreRepository.findByIdAndStartup_Entrepreneur_Id(memberId, entrepreneurId)
                .orElseThrow(() -> new RuntimeException("Membre introuvable ou non autorisé"));
    }

    private void ensureStartupOwnedByUser(Integer startupId, Long entrepreneurId) {
        Startup startup = startupRepository.findById(startupId)
                .orElseThrow(() -> new RuntimeException("Startup introuvable"));
        if (startup.getEntrepreneur() == null || !startup.getEntrepreneur().getId().equals(entrepreneurId)) {
            throw new RuntimeException("Accès refusé à cette startup");
        }
    }

    private Long getConnectedUserId() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable"));
        return user.getId();
    }

    private void sendInvitationEmail(StartupMembre membre, String startupNom) {
        String link = frontendUrl + "/bmc/join?token=" + membre.getMagicToken();

        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(membre.getEmail());
        message.setSubject("Relance invitation - " + startupNom);
        message.setText("Bonjour " + membre.getNomPrenom() + ",\n\n"
                + "Vous avez été relancé(e) pour rejoindre la startup \"" + startupNom + "\".\n\n"
                + "Accédez au Business Model Canvas via ce lien :\n"
                + link + "\n\n"
                + "Ce lien est valable " + expiryDays + " jours.\n\n"
                + "FlexBidaya");
        mailSender.send(message);
    }

    private Integer toInteger(Object value) {
        return value == null ? 0 : ((Number) value).intValue();
    }

    private Double toDouble(Object value) {
        return value == null ? null : ((Number) value).doubleValue();
    }

    private String toStringValue(Object value) {
        return value == null ? null : value.toString();
    }

    private double safe(Double value) {
        return value == null ? 0.0 : value;
    }

    private Double roundOne(double value) {
        return Math.round(value * 10.0) / 10.0;
    }
}
