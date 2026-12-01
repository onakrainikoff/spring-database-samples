package ru.on8off.samples.databases.postgresql.repository.jpa.entity;


import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class ElementGroupTypeConverter implements AttributeConverter<ElementGroupType, Integer> {

    @Override
    public Integer convertToDatabaseColumn(ElementGroupType attribute) {
        return attribute.getId();
    }

    @Override
    public ElementGroupType convertToEntityAttribute(Integer dbData) {
        return ElementGroupType.valueOf(dbData);
    }
}
