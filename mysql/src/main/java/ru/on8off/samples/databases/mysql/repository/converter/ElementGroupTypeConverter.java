package ru.on8off.samples.databases.mysql.repository.converter;


import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import ru.on8off.samples.databases.mysql.repository.entity.ElementGroup;

@Converter(autoApply = true)
public class ElementGroupTypeConverter implements AttributeConverter<ElementGroup.Type, Integer> {

    @Override
    public Integer convertToDatabaseColumn(ElementGroup.Type attribute) {
        return attribute.getId();
    }

    @Override
    public ElementGroup.Type convertToEntityAttribute(Integer dbData) {
        return ElementGroup.Type.valueOf(dbData);
    }
}
