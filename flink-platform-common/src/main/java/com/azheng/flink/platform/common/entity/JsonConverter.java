package com.azheng.flink.platform.common.entity;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import lombok.extern.slf4j.Slf4j;
import org.postgresql.util.PGobject;

import java.sql.SQLException;
import java.util.Map;

/**
 * JSON属性转换器，用于处理PostgreSQL的JSONB字段
 */
@Converter
@Slf4j
public class JsonConverter implements AttributeConverter<Map<String, Object>, PGobject> {
    
    private static final ObjectMapper objectMapper = new ObjectMapper();
    
    @Override
    public PGobject convertToDatabaseColumn(Map<String, Object> attribute) {
        if (attribute == null) {
            return null;
        }
        
        try {
            PGobject pgObject = new PGobject();
            pgObject.setType("jsonb");
            pgObject.setValue(objectMapper.writeValueAsString(attribute));
            return pgObject;
        } catch (JsonProcessingException | SQLException e) {
            log.error("Failed to convert map to JSONB", e);
            throw new RuntimeException("Failed to convert map to JSONB", e);
        }
    }
    
    @Override
    public Map<String, Object> convertToEntityAttribute(PGobject dbData) {
        if (dbData == null || dbData.getValue() == null) {
            return null;
        }
        
        try {
            return objectMapper.readValue(dbData.getValue(), new TypeReference<Map<String, Object>>() {});
        } catch (JsonProcessingException e) {
            log.error("Failed to convert JSONB to map", e);
            throw new RuntimeException("Failed to convert JSONB to map", e);
        }
    }
}