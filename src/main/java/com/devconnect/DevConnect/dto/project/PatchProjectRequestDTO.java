package com.devconnect.DevConnect.dto.project;

import com.fasterxml.jackson.annotation.JsonAnySetter;
import java.util.LinkedHashMap;
import java.util.Map;

/** Only supplied fields are changed. Explicit null clears nullable fields; required fields reject null. */
public class PatchProjectRequestDTO {
    private final Map<String, Object> fields = new LinkedHashMap<>();
    @JsonAnySetter public void put(String key, Object value) { fields.put(key, value); }
    public Map<String, Object> getFields() { return fields; }
}
