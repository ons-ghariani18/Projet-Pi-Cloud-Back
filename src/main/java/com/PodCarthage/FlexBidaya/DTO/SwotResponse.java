package com.PodCarthage.FlexBidaya.DTO;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
public class SwotResponse {

    private String startup;
    private String secteur;
    private String stade;

    @JsonProperty("score_bmc")
    private Integer scoreBmc;

    private Map<String, List<String>> swot;
}