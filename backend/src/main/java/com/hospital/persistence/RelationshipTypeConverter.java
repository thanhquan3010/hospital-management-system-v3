package com.hospital.persistence;

import com.hospital.enums.RelationshipType;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = false)
public class RelationshipTypeConverter implements AttributeConverter<RelationshipType, String> {

    @Override
    public String convertToDatabaseColumn(RelationshipType attribute) {
        return attribute != null ? attribute.name() : null;
    }

    @Override
    public RelationshipType convertToEntityAttribute(String dbData) {
        if (dbData == null || dbData.isBlank()) {
            return null;
        }

        String normalized = dbData.trim().replace('-', '_').replace(' ', '_').toUpperCase();
        return switch (normalized) {
            case "SELF" -> RelationshipType.SELF;
            case "SPOUSE" -> RelationshipType.SPOUSE;
            case "CHILD" -> RelationshipType.CHILD;
            case "PARENT" -> RelationshipType.PARENT;
            case "SIBLING" -> RelationshipType.SIBLING;
            default -> RelationshipType.OTHER;
        };
    }
}
