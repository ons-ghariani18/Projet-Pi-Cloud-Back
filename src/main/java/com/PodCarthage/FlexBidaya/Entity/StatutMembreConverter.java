package com.PodCarthage.FlexBidaya.Entity;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import lombok.extern.slf4j.Slf4j;

@Converter(autoApply = false)
@Slf4j
public class StatutMembreConverter implements AttributeConverter<StatutMembre, String> {

    @Override
    public String convertToDatabaseColumn(StatutMembre attribute) {
        return attribute != null ? attribute.name() : null;
    }

    @Override
    public StatutMembre convertToEntityAttribute(String dbData) {
        if (dbData == null || dbData.trim().isEmpty()) {
            return StatutMembre.Tempsplein;
        }
        try {
            return StatutMembre.valueOf(dbData.trim());
        } catch (IllegalArgumentException ex) {
            log.warn("Valeur statut_membre invalide '{}' détectée en base, fallback=Tempsplein", dbData);
            return StatutMembre.Tempsplein;
        }
    }
}
