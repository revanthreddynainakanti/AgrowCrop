package com.agrowcrop.dto;

import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
public class RecommendationRequest {
    private String season;
    private String state;
    private Map<String, Object> region;
    private List<Map<String, Object>> crops;
}
