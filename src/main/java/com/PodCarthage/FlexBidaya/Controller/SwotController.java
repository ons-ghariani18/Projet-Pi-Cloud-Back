package com.PodCarthage.FlexBidaya.Controller;

import com.PodCarthage.FlexBidaya.DTO.SwotRequest;
import com.PodCarthage.FlexBidaya.DTO.SwotResponse;
import com.PodCarthage.FlexBidaya.Services.SwotService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/swot")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class SwotController {

    private final SwotService swotService;

    /**
     * POST /api/swot/analyze
     * Envoie un JSON manuel et reçoit le SWOT
     */
    @PostMapping("/analyze")
    public ResponseEntity<SwotResponse> analyze(@RequestBody SwotRequest request) {
        return ResponseEntity.ok(swotService.analyserSwot(request));
    }
}
