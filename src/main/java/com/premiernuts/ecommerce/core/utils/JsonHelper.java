package com.premiernuts.ecommerce.core.utils;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.util.Collections;
import java.util.List;

public final class JsonHelper {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    static {
        MAPPER.registerModule(new JavaTimeModule());
        MAPPER.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    }

    private JsonHelper() {
    }

    public static String toJson(Object data) {
        if (data == null) {
            return null;
        }
        try {
            return MAPPER.writeValueAsString(data);
        } catch (Exception e) {
            return null;
        }
    }

    public static <T> T toObject(String json, Class<T> clazz) {
        if (StringHelper.isBlank(json)) {
            return null;
        }
        try {
            return MAPPER.readValue(json, clazz);
        } catch (Exception e) {
            return null;
        }
    }

    public static <T> List<T> toList(String json, Class<T> elementType) {
        if (StringHelper.isBlank(json)) {
            return Collections.emptyList();
        }
        try {
            JavaType listType = MAPPER.getTypeFactory().constructCollectionType(List.class, elementType);
            List<T> result = MAPPER.readValue(json, listType);
            if (result == null) {
                return Collections.emptyList();
            }
            return result;
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    public static JsonNode toNode(String json) {
        if (StringHelper.isBlank(json)) {
            return null;
        }
        try {
            return MAPPER.readTree(json);
        } catch (Exception e) {
            return null;
        }
    }
}
