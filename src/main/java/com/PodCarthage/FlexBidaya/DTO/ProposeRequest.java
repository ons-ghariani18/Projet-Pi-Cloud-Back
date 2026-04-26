package com.PodCarthage.FlexBidaya.DTO;

import lombok.Data;

@Data

public class ProposeRequest {
    private String token;
    private String blockName;
    private String oldValue;
    private String newValue;
}
