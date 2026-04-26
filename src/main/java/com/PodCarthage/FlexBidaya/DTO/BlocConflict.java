package com.PodCarthage.FlexBidaya.DTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BlocConflict {
    private String blocName;
    private List<String> mainTags;
    private List<String> sourceTags;
    private List<String> originTags;
}
