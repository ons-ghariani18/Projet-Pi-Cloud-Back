package com.PodCarthage.FlexBidaya.Entity;

import com.fasterxml.jackson.annotation.JsonAlias;

public enum StatutMembre {
    @JsonAlias({"Temps plein", "Tempsplein", "TEMPSPLEIN"})
    Tempsplein,

    @JsonAlias({"Part-time", "part-time", "Tempspartiel"})
    Tempspartiel,

    @JsonAlias({"Freelance", "freelance"})
    Freelance,

    @JsonAlias({"Advisor", "advisor"})
    Advisor,

    SUSPENDU
}