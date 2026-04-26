package com.PodCarthage.FlexBidaya.Controller;

import com.PodCarthage.FlexBidaya.DTO.BmcEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

@Controller
@RequiredArgsConstructor
public class BmcWebSocketController {

    private final SimpMessagingTemplate messagingTemplate;

    @MessageMapping("/bmc/{startupId}/event")
    public void handleBmcEvent(
            @DestinationVariable Integer startupId,
            BmcEvent event) {
        event.setStartupId(startupId);
        messagingTemplate.convertAndSend("/topic/bmc/" + startupId, event);
    }

    @MessageMapping("/bmc/{startupId}/propose")
    public void handleProposal(
            @DestinationVariable Integer startupId,
            BmcEvent event) {
        event.setType(BmcEvent.EventType.PROPOSAL_SENT);
        event.setStartupId(startupId);
        messagingTemplate.convertAndSend("/topic/bmc/" + startupId, event);
    }

    @MessageMapping("/bmc/{startupId}/review")
    public void handleReview(
            @DestinationVariable Integer startupId,
            BmcEvent event) {
        event.setType(BmcEvent.EventType.PROPOSAL_REVIEWED);
        event.setStartupId(startupId);
        messagingTemplate.convertAndSend("/topic/bmc/" + startupId, event);
    }
}