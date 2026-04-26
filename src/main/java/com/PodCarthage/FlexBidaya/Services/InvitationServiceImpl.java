package com.PodCarthage.FlexBidaya.Services;

import com.PodCarthage.FlexBidaya.DTO.InviteMembreRequest;
import com.PodCarthage.FlexBidaya.Entity.Branch;
import com.PodCarthage.FlexBidaya.Entity.Startup;
import com.PodCarthage.FlexBidaya.Entity.StartupMembre;
import com.PodCarthage.FlexBidaya.Interfaces.IInvitationService;
import com.PodCarthage.FlexBidaya.Repository.BranchRepository;
import com.PodCarthage.FlexBidaya.Repository.StartupMembreRepository;
import com.PodCarthage.FlexBidaya.Repository.StartupRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class InvitationServiceImpl implements IInvitationService {

    private final StartupMembreRepository membreRepository;
    private final StartupRepository startupRepository;
    private final JavaMailSender mailSender;
    private final BranchRepository branchRepository;
    private final MergeService mergeService;

    @Value("${app.frontend.url}")
    private String frontendUrl;

    @Value("${app.magic-token.expiry-days:7}")
    private int expiryDays;

    @Override
    public StartupMembre inviteMembre(Integer startupId, InviteMembreRequest request) {
        Startup startup = startupRepository.findById(startupId)
                .orElseThrow(() -> new RuntimeException("Startup introuvable"));

        String token = UUID.randomUUID().toString();

        StartupMembre membre = StartupMembre.builder()
                .startup(startup)
                .nomPrenom(request.getNomPrenom())
                .role(request.getRole())
                .email(request.getEmail())
                .statutMembre(request.getStatutMembre())
                .magicToken(token)
                .tokenExpiry(LocalDateTime.now().plusDays(expiryDays))
                .tokenUsed(false)
                .build();

        membreRepository.save(membre);
        sendInvitationEmail(membre, startup.getNom());
        return membre;
    }

    @Override
    public List<StartupMembre> getMembresByStartup(Integer startupId) {
        return membreRepository.findByStartupId(startupId);
    }

    @Override
    public StartupMembre validateAndConsumeToken(String token) {
        log.info("=== validateAndConsumeToken appelé avec token={}", token);

        StartupMembre membre = membreRepository.findByMagicToken(token)
                .orElseThrow(() -> new RuntimeException("Token invalide ou introuvable"));

        log.info("=== Membre trouvé : id={}, nom={}", membre.getId(), membre.getNomPrenom());
        log.info("=== Startup : id={}", membre.getStartup().getId());
        log.info("=== Token valide : {}", membre.isTokenValid());

        if (!membre.isTokenValid()) {
            throw new RuntimeException("Ce lien est invalide ou expiré");
        }

        Long startupId   = membre.getStartup().getId().longValue(); // ✅ Integer → Long
        String membreId  = membre.getId().toString();               // ✅ reste String

        log.info("=== startupId={}, membreId={}", startupId, membreId);

        boolean branchExiste = branchRepository
                .existsByStartupIdAndMembreId(startupId, membreId); // ✅ Long, String

        log.info("=== branchExiste={}", branchExiste);

        if (!branchExiste) {
            Branch main = branchRepository
                    .findByStartupIdAndNom(startupId, "main")       // ✅ Long
                    .orElseThrow(() -> new RuntimeException("Branche main introuvable"));

            log.info("=== Branche main trouvée : id={}", main.getId());

            Branch membreBranch = new Branch();
            membreBranch.setId(UUID.randomUUID().toString());
            membreBranch.setNom("membre-" + membre.getNomPrenom());
            membreBranch.setStartupId(startupId);                   // ✅ Long
            membreBranch.setMembreId(membreId);                     // ✅ String
            membreBranch.setBmcSnapshot(mergeService.cloneSnapshot(main.getBmcSnapshot()));
            branchRepository.save(membreBranch);
            log.info("=== Branche membre créée avec succès");
        }

        return membre;
    }

    private void sendInvitationEmail(StartupMembre membre, String startupNom) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(membre.getEmail());
        message.setSubject("Invitation à rejoindre " + startupNom);
        message.setText(buildEmailBody(membre, startupNom));
        mailSender.send(message);
    }

    private String buildEmailBody(StartupMembre m, String startupNom) {
        String link = frontendUrl + "/bmc/join?token=" + m.getMagicToken();
        return "Bonjour " + m.getNomPrenom() + ",\n\n"
                + "Vous avez été invité(e) à rejoindre la startup \""
                + startupNom + "\" en tant que " + m.getRole() + ".\n\n"
                + "Accédez au Business Model Canvas via ce lien :\n"
                + link + "\n\n"
                + "Ce lien est valable " + expiryDays + " jours.\n\n"
                + "FlexBidaya";
    }
}