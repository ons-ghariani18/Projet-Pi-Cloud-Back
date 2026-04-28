package com.PodCarthage.FlexBidaya.Services;

import com.PodCarthage.FlexBidaya.DTO.SimulationAnalyseDTO;
import com.PodCarthage.FlexBidaya.DTO.SimulationAnalyseResponseDTO;
import com.PodCarthage.FlexBidaya.Interfaces.ISimulationAiService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Service
public class SimulationAiServiceImpl implements ISimulationAiService {

    private static final Logger log        = LoggerFactory.getLogger(SimulationAiServiceImpl.class);
    private static final String OLLAMA_URL = "http://localhost:11434/api/generate";
    private static final String MODEL      = "llama3.2:3b";

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    public SimulationAiServiceImpl(ObjectMapper objectMapper) {
        this.restTemplate = new RestTemplate();
        this.objectMapper = objectMapper;
    }

    @Override
    public SimulationAnalyseResponseDTO analyserSimulation(SimulationAnalyseDTO data) {
        String prompt  = buildPrompt(data);
        String rawJson = appelOllama(prompt);
        String cleaned = cleanJson(rawJson);

        try {
            return objectMapper.readValue(cleaned, SimulationAnalyseResponseDTO.class);
        } catch (Exception e) {
            log.error("Erreur parsing JSON Ollama simulation : {}", rawJson, e);
            throw new RuntimeException("L'IA n'a pas retourné un JSON valide. Réessayez.", e);
        }
    }

    private String buildPrompt(SimulationAnalyseDTO d) {
        return String.format("""
            Tu es un conseiller financier qui explique des résultats financiers
            à un entrepreneur non-expert en finance. Ton langage doit être
            SIMPLE, CLAIR, BIENVEILLANT et CONCRET. Pas de jargon financier.

            Voici les résultats de la simulation financière de la startup "%s" :

            - Budget initial : %.0f TND
            - MRR (revenu mensuel) : %.0f TND
            - Durée de projection : %d mois
            - Trésorerie finale (scénario base) : %.0f TND
            - Trésorerie finale (optimiste) : %.0f TND
            - Trésorerie finale (pessimiste) : %.0f TND
            - Flux net total : %.0f TND (variation %.1f%%)
            - Burn rate mensuel : %.0f TND
            - Runway (mois avant épuisement) : %d mois
            - Score de santé financière : %d/100
            - Nombre de crédits : %d
            - Total financement externe : %.0f TND
            - Taux d'endettement : %.1f%%
            - Total intérêts à payer : %.0f TND
            %s

            Génère une analyse en JSON valide avec exactement ces champs.
            Chaque champ : 2-3 phrases MAXIMUM, langage simple comme si tu
            parlais à quelqu'un qui ne connaît pas la finance.
            Pas de texte avant, pas de texte après, pas de ```.

            {
              "diagnostic":    "État général de la startup en 1-2 phrases très simples",
              "pointsForts":   "Ce qui fonctionne bien, formulé de manière encourageante",
              "pointsFaibles": "Les risques expliqués simplement sans alarmer inutilement",
              "conseil":       "1 ou 2 actions concrètes que l'entrepreneur peut faire maintenant",
              "alertes":       "Alertes importantes si runway < 6 mois ou score < 50, sinon 'Aucune alerte critique'",
              "resumeSimple":  "Résumé en 2 phrases comme si tu l'expliquais à un ami : est-ce que ça va bien ou pas ?"
            }
            """,
                d.getStartupNom(),
                d.getBudgetInitial(),
                d.getMrrInitial(),
                d.getMoisProjection(),
                d.getTresorerieFinaleBase(),
                d.getTresorerieFinaleOptimiste(),
                d.getTresorerieFinalesPessimiste(),
                d.getFluxNetTotalBase(),
                d.getVariationPourcentageBase(),
                d.getBurnRate(),
                d.getRunwayMois(),
                d.getScoreSante(),
                d.getNbCredits(),
                d.getTotalFinancement(),
                d.getTauxEndettement(),
                d.getTotalInterets(),
                // Alerte runway critique
                d.getRunwayMois() != null && d.getRunwayMois() < 6
                        ? "⚠️ ATTENTION : runway très court, moins de 6 mois !"
                        : ""
        );
    }

    @SuppressWarnings("unchecked")
    private String appelOllama(String prompt) {
        Map<String, Object> requestBody = Map.of(
                "model",  MODEL,
                "prompt", prompt,
                "stream", false);
        try {
            Map<String, Object> response = restTemplate.postForObject(
                    OLLAMA_URL, requestBody, Map.class);
            if (response == null || !response.containsKey("response")) {
                throw new RuntimeException("Réponse vide d'Ollama");
            }
            return (String) response.get("response");
        } catch (Exception e) {
            log.error("Impossible de contacter Ollama sur {}", OLLAMA_URL, e);
            throw new RuntimeException("Ollama n'est pas accessible.", e);
        }
    }

    private String cleanJson(String raw) {
        if (raw == null) return "{}";
        return raw.replaceAll("(?s)```json\\s*", "")
                .replaceAll("(?s)```\\s*", "")
                .trim();
    }
}