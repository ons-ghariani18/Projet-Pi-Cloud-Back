package com.PodCarthage.FlexBidaya.DTO;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BmcEvent {

    public enum EventType {
        CURSOR_MOVE,
        TYPING,
        PROPOSAL_SENT,
        PROPOSAL_REVIEWED
    }

    private EventType type;
    private Integer startupId;
    private String membreNom;
    private String blockName;
    private String typingText;
    private String proposalStatus;
    private Double cursorX;
    private Double cursorY;
    private Long proposalId;
}