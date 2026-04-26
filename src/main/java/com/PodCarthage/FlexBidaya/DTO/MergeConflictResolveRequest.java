package com.PodCarthage.FlexBidaya.DTO;

import com.PodCarthage.FlexBidaya.Services.ResolutionChoice;
import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public class MergeConflictResolveRequest {

    @JsonProperty("blocName")
    @JsonAlias({"blocName", "bloc_name", "BlocName"})
    private String blocName;

    @JsonProperty("choice")
    private ResolutionChoice choice;

    @JsonProperty("customTags")
    private List<String> customTags;

    // Getters et Setters manuels — sans Lombok
    public String getBlocName() { return blocName; }
    public void setBlocName(String blocName) { this.blocName = blocName; }

    public ResolutionChoice getChoice() { return choice; }
    public void setChoice(ResolutionChoice choice) { this.choice = choice; }

    public List<String> getCustomTags() { return customTags; }
    public void setCustomTags(List<String> customTags) { this.customTags = customTags; }
}