package com.agrowcrop.dto;

import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
public class RecommendationResponse {
    private String state;
    private String season;
    private Map<String, Object> regionData;
    private List<CropRecommendation> recommendations;

    public RecommendationResponse() {
    }

    public RecommendationResponse(List<CropRecommendation> recommendations) {
        this.recommendations = recommendations;
    }
}
