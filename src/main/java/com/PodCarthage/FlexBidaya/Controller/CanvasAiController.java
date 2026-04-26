package com.PodCarthage.FlexBidaya.Controller;

import com.PodCarthage.FlexBidaya.DTO.CanvasSuggestionResponseDTO;
import com.PodCarthage.FlexBidaya.Interfaces.ICanvasAiService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/canvas")
@CrossOrigin(origins = "*")
public class CanvasAiController {

    private final ICanvasAiService canvasAiService;

    public CanvasAiController(ICanvasAiService canvasAiService) {
        this.canvasAiService = canvasAiService;
    }

    @PostMapping("/suggestions")
    public ResponseEntity<?> getSuggestions(@RequestParam Integer startupId) { // ✅ Integer
        try {
            return ResponseEntity.ok(canvasAiService.genererSuggestions(startupId));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.notFound().build();
        } catch (RuntimeException e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("erreur", e.getMessage()));
        }
    }

    @PostMapping("/suggestions/bloc")
    public ResponseEntity<?> getSuggestionsBloc(
            @RequestParam Integer startupId,  // ✅ Integer
            @RequestParam String bloc) {
        try {
            List<String> suggestions = canvasAiService.genererSuggestionsBloc(startupId, bloc);
            return ResponseEntity.ok(Map.of("suggestions", suggestions, "bloc", bloc));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.notFound().build();
        } catch (RuntimeException e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("erreur", e.getMessage()));
        }
    }
}