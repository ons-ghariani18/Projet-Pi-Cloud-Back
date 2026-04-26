package com.PodCarthage.FlexBidaya.Services;

import com.PodCarthage.FlexBidaya.DTO.CanvasSuggestionResponseDTO;
import com.PodCarthage.FlexBidaya.Entity.Startup;
import com.PodCarthage.FlexBidaya.Interfaces.ICanvasAiService;
import com.PodCarthage.FlexBidaya.Repository.StartupRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

@Service
public class CanvasAiServiceImpl implements ICanvasAiService {

    private static final Logger log = LoggerFactory.getLogger(CanvasAiServiceImpl.class);
    private static final String OLLAMA_URL = "http://localhost:11434/api/generate";
    private static final String MODEL      = "llama3.2:3b";

    private final RestTemplate      restTemplate;
    private final ObjectMapper      objectMapper;
    private final StartupRepository startupRepository;

    public CanvasAiServiceImpl(ObjectMapper objectMapper,
                               StartupRepository startupRepository) {
        this.restTemplate      = new RestTemplate();
        this.objectMapper      = objectMapper;
        this.startupRepository = startupRepository;
    }

    @Override
    public CanvasSuggestionResponseDTO genererSuggestions(Integer startupId) { // ✅ Integer
        Startup startup = startupRepository.findById(startupId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Startup introuvable : " + startupId));

        // ✅ .name() convertit chaque Enum en String
        String secteur    = startup.getSecteur().name();
        String stade      = startup.getStade().name();
        String typeClient = startup.getTypeClient().name();

        String prompt  = buildPromptComplet(secteur, stade, typeClient);
        String rawJson = appelOllama(prompt);
        String cleaned = cleanJson(rawJson);

        try {
            CanvasSuggestionResponseDTO dto =
                    objectMapper.readValue(cleaned, CanvasSuggestionResponseDTO.class);
            dto.setSecteur(secteur);
            dto.setStade(stade);
            dto.setTypeClient(typeClient);
            return dto;
        } catch (Exception e) {
            log.error("Erreur parsing JSON Ollama : {}", rawJson, e);
            throw new RuntimeException("L'IA n'a pas retourné un JSON valide. Réessayez.", e);
        }
    }

    @Override
    public List<String> genererSuggestionsBloc(Integer startupId, String nomBloc) { // ✅ Integer
        Startup startup = startupRepository.findById(startupId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Startup introuvable : " + startupId));

        String prompt  = buildPromptBloc(
                startup.getSecteur().name(),   // ✅ .name()
                startup.getStade().name(),     // ✅ .name()
                startup.getTypeClient().name(), // ✅ .name()
                traduireBloc(nomBloc));

        String rawJson = appelOllama(prompt);
        String cleaned = cleanJson(rawJson);

        try {
            Map<?, ?> map = objectMapper.readValue(cleaned, Map.class);
            return objectMapper.convertValue(
                    map.get("suggestions"),
                    objectMapper.getTypeFactory()
                            .constructCollectionType(List.class, String.class));
        } catch (Exception e) {
            log.error("Erreur parsing JSON bloc '{}' : {}", nomBloc, cleaned, e);
            throw new RuntimeException("Erreur génération IA pour le bloc : " + nomBloc, e);
        }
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

    private String buildPromptComplet(String secteur, String stade, String typeClient) {
        return String.format("""
            Tu es un expert en Business Model Canvas.
            Startup : secteur %s, stade %s, clients %s.

            Génère exactement 3 suggestions pour chacun des 9 blocs.
            Chaque suggestion : concrète, spécifique au secteur %s, en français, max 10 mots.

            IMPORTANT : Réponds UNIQUEMENT en JSON valide.
            Pas de texte avant, pas de texte après, pas de ```.

            {
              "partenaires_cles":    ["suggestion1", "suggestion2", "suggestion3"],
              "activites_cles":      ["suggestion1", "suggestion2", "suggestion3"],
              "ressources_cles":     ["suggestion1", "suggestion2", "suggestion3"],
              "proposition_valeurs": ["suggestion1", "suggestion2", "suggestion3"],
              "relations_clients":   ["suggestion1", "suggestion2", "suggestion3"],
              "canaux_distribution": ["suggestion1", "suggestion2", "suggestion3"],
              "segments_clients":    ["suggestion1", "suggestion2", "suggestion3"],
              "structures_couts":    ["suggestion1", "suggestion2", "suggestion3"],
              "flux_revenus":        ["suggestion1", "suggestion2", "suggestion3"]
            }
            """, secteur, stade, typeClient, secteur); // ✅ 4 arguments pour 4 %s
    }

    private String buildPromptBloc(String secteur, String stade,
                                   String typeClient, String labelBloc) {
        return String.format("""
            Tu es un expert en Business Model Canvas.
            Startup : secteur %s, stade %s, clients %s.
            Génère 3 suggestions pour le bloc "%s".
            Chaque suggestion : concrète, en français, max 10 mots.
            Réponds UNIQUEMENT avec ce JSON, rien d'autre :
            {"suggestions": ["suggestion1", "suggestion2", "suggestion3"]}
            """, secteur, stade, typeClient, labelBloc); // ✅ 4 arguments pour 4 %s
    }

    private String cleanJson(String raw) {
        if (raw == null) return "{}";
        return raw.replaceAll("(?s)```json\\s*", "")
                .replaceAll("(?s)```\\s*", "")
                .trim();
    }

    private String traduireBloc(String nomBloc) {
        return switch (nomBloc) {
            case "partenaires_cles"    -> "Partenaires clés";
            case "activites_cles"      -> "Activités clés";
            case "ressources_cles"     -> "Ressources clés";
            case "proposition_valeurs" -> "Proposition de valeurs";
            case "relations_clients"   -> "Relations avec les clients";
            case "canaux_distribution" -> "Canaux de distribution";
            case "segments_clients"    -> "Segments de clients";
            case "structures_couts"    -> "Structure de coûts";
            case "flux_revenus"        -> "Flux de revenus";
            default                    -> nomBloc;
        };
    }
}