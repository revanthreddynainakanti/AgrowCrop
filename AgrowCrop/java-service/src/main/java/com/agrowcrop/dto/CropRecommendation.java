package com.agrowcrop.dto;

import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
public class CropRecommendation {
    private Map<String, Object> crop;
    private double score;
    private int irrigationPercentage;
    private String fertilizerGuidance;
    private List<String> reasons;
}


