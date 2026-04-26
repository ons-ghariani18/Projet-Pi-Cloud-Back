package com.PodCarthage.FlexBidaya.Interfaces;

import com.PodCarthage.FlexBidaya.DTO.CanvasSuggestionResponseDTO;
import java.util.List;

/**
 * Interface du service d'intelligence artificielle pour le Business Model Canvas.
 */
public interface ICanvasAiService {

    /**
     * Génère des suggestions pour les 9 blocs du Business Model Canvas.
     * @param startupId identifiant de la startup (Integer)
     * @return DTO contenant 3 suggestions par bloc + métadonnées
     */
    CanvasSuggestionResponseDTO genererSuggestions(Integer startupId);

    /**
     * Génère 3 suggestions pour un seul bloc.
     * @param startupId identifiant de la startup (Integer)
     * @param nomBloc nom technique du bloc (ex: "flux_revenus")
     * @return liste de 3 suggestions
     */
    List<String> genererSuggestionsBloc(Integer startupId, String nomBloc);
}