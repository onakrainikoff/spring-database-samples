//package ru.on8off.samples.databases.sqlite.repository.entity;
//
//import jakarta.persistence.AttributeConverter;
//import jakarta.persistence.Converter;
//import org.springframework.stereotype.Component;
//
//import java.time.Instant;
//import java.time.ZoneOffset;
//import java.time.format.DateTimeFormatter;
//
//
//@Converter(autoApply = true)
//@Component
//public class InstantConverter implements AttributeConverter<Instant, String> {
//    private static final DateTimeFormatter FORMATTER = DateTimeFormatter
//            .ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")
//            .withZone(ZoneOffset.UTC);
//
//    @Override
//    public String convertToDatabaseColumn(Instant instant) {
//        return instant == null ? null : FORMATTER.format(instant);
//    }
//
//    @Override
//    public Instant convertToEntityAttribute(String dbData) {
//        return dbData == null ? null : Instant.parse(dbData);
//    }
//
//}