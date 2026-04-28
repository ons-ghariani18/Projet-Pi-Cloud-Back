package com.PodCarthage.FlexBidaya.Services;

import com.PodCarthage.FlexBidaya.DTO.SwotRequest;
import com.PodCarthage.FlexBidaya.DTO.SwotResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
@RequiredArgsConstructor
@Slf4j
public class SwotService {

    private final RestTemplate restTemplate;

    @Value("${python.swot.url:http://localhost:5000/swot/analyze}")
    private String pythonSwotUrl;

    public SwotResponse analyserSwot(SwotRequest request) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<SwotRequest> entity = new HttpEntity<>(request, headers);

        try {
            ResponseEntity<SwotResponse> response = restTemplate.exchange(
                    pythonSwotUrl,
                    HttpMethod.POST,
                    entity,
                    SwotResponse.class
            );
            return response.getBody();
        } catch (Exception e) {
            log.error("Erreur appel service SWOT Python : {}", e.getMessage());
            throw new RuntimeException("Service SWOT indisponible", e);
        }
    }
}