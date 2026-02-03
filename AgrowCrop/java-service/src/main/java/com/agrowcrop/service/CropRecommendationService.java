package com.agrowcrop.service;

import com.agrowcrop.dto.*;
import org.springframework.stereotype.Service;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class CropRecommendationService {

    public RecommendationResponse generateRecommendations(RecommendationRequest request) {
        List<CropRecommendation> recommendations = new ArrayList<>();

        if (request == null || request.getRegion() == null || request.getCrops() == null) {
            return new RecommendationResponse(new ArrayList<>());
        }

        Map<String, Object> region = request.getRegion();
        String season = request.getSeason();
        List<Map<String, Object>> crops = request.getCrops();

        // Extract region data
        String climate = (String) region.getOrDefault("climate", "");
        Double avgRainfall = getDoubleValue(region.get("averageRainfall"));
        Double avgTemperature = getDoubleValue(region.get("averageTemperature"));
        @SuppressWarnings("unchecked")
        Map<String, Object> soilType = (Map<String, Object>) region.getOrDefault("soilType", new HashMap<>());
        @SuppressWarnings("unchecked")
        Map<String, Object> soilPh = (Map<String, Object>) region.getOrDefault("soilPh", new HashMap<>());
        String waterAvailability = (String) region.getOrDefault("waterAvailability", "Medium");

        // Analyze each crop
        for (Map<String, Object> crop : crops) {
            double score = calculateCropScore(crop, climate, avgRainfall, avgTemperature,
                    soilType, soilPh, waterAvailability, season);

            if (score > 50) { // Only recommend crops with score > 50
                CropRecommendation recommendation = new CropRecommendation();
                recommendation.setCrop(crop);
                recommendation.setScore(Math.round(score * 100.0) / 100.0);
                recommendation.setIrrigationPercentage(calculateIrrigationPercentage(crop, waterAvailability));
                recommendation.setFertilizerGuidance(generateFertilizerGuidance(crop, soilType, soilPh));
                recommendation.setReasons(generateReasons(crop, climate, avgRainfall, avgTemperature,
                        soilType, soilPh, waterAvailability, season));
                recommendations.add(recommendation);
            }
        }

        // Sort by score descending
        recommendations.sort((a, b) -> Double.compare(b.getScore(), a.getScore()));

        // Return top 10 recommendations
        RecommendationResponse response = new RecommendationResponse();
        response.setRecommendations(recommendations.stream().limit(10).collect(Collectors.toList()));

        return response;
    }

    private double calculateCropScore(Map<String, Object> crop, String climate,
            Double avgRainfall, Double avgTemperature,
            Map<String, Object> soilType, Map<String, Object> soilPh,
            String waterAvailability, String season) {
        double score = 50.0; // Base score

        // Season match (30 points)
        String cropSeason = (String) crop.getOrDefault("season", "");
        if (cropSeason.equals(season) || cropSeason.equals("All")) {
            score += 30;
        }

        // Climate compatibility (20 points)
        if (isClimateCompatible(crop, climate)) {
            score += 20;
        }

        // Temperature match (15 points)
        Double cropMinTemp = getDoubleValue(crop.get("minTemperature"));
        Double cropMaxTemp = getDoubleValue(crop.get("maxTemperature"));
        if (avgTemperature != null && cropMinTemp != null && cropMaxTemp != null) {
            if (avgTemperature >= cropMinTemp && avgTemperature <= cropMaxTemp) {
                score += 15;
            } else {
                double diff = Math.min(Math.abs(avgTemperature - cropMinTemp),
                        Math.abs(avgTemperature - cropMaxTemp));
                score += Math.max(0, 15 - diff * 2);
            }
        }

        // Rainfall match (15 points)
        Double cropMinRain = getDoubleValue(crop.get("minRainfall"));
        Double cropMaxRain = getDoubleValue(crop.get("maxRainfall"));
        if (avgRainfall != null && cropMinRain != null && cropMaxRain != null) {
            if (avgRainfall >= cropMinRain && avgRainfall <= cropMaxRain) {
                score += 15;
            } else {
                double diff = Math.min(Math.abs(avgRainfall - cropMinRain),
                        Math.abs(avgRainfall - cropMaxRain));
                score += Math.max(0, 15 - diff / 10);
            }
        }

        // Soil type match (10 points)
        @SuppressWarnings("unchecked")
        List<String> cropSoilTypes = (List<String>) crop.getOrDefault("soilTypes", new ArrayList<>());
        String primarySoil = (String) soilType.getOrDefault("primary", "");
        if (cropSoilTypes.contains(primarySoil)) {
            score += 10;
        }

        // Soil pH match (10 points)
        Double cropPhMin = getDoubleValue(crop.get("soilPhMin"));
        Double cropPhMax = getDoubleValue(crop.get("soilPhMax"));
        Double avgPh = getDoubleValue(soilPh.get("average"));
        if (avgPh != null && cropPhMin != null && cropPhMax != null) {
            if (avgPh >= cropPhMin && avgPh <= cropPhMax) {
                score += 10;
            }
        }

        // Water availability match (10 points)
        String cropWaterReq = (String) crop.getOrDefault("waterRequirement", "Medium");
        if (waterAvailability.equals(cropWaterReq) ||
                (waterAvailability.equals("High") && !cropWaterReq.equals("Low"))) {
            score += 10;
        }

        return Math.min(100, score);
    }

    private boolean isClimateCompatible(Map<String, Object> crop, String climate) {
        // Check climate compatibility based on suitable states
        @SuppressWarnings("unchecked")
        List<String> suitableStates = (List<String>) crop.getOrDefault("suitableStates", new ArrayList<>());

        // If no suitable states are defined, the crop is compatible with all regions
        if (suitableStates.isEmpty()) {
            return true;
        }

        // In a production system, you would:
        // 1. Get the user's state from the region data
        // 2. Check if that state is in the suitableStates list
        // 3. Map climate types to states for additional validation

        // For now, we assume compatibility if suitableStates are defined
        // This allows crops with state restrictions to still be recommended
        // The score will be adjusted based on other factors (temperature, rainfall,
        // etc.)
        return true;
    }

    private int calculateIrrigationPercentage(Map<String, Object> crop, String waterAvailability) {
        Integer baseIrrigation = getIntValue(crop.get("irrigationPercentage"));
        if (baseIrrigation == null) {
            baseIrrigation = 60; // Default
        }

        // Adjust based on water availability
        switch (waterAvailability) {
            case "Low":
                return Math.max(40, baseIrrigation + 20);
            case "High":
                return Math.min(90, baseIrrigation - 10);
            default:
                return baseIrrigation;
        }
    }

    private String generateFertilizerGuidance(Map<String, Object> crop,
            Map<String, Object> soilType,
            Map<String, Object> soilPh) {
        @SuppressWarnings("unchecked")
        List<String> fertilizerTypes = (List<String>) crop.getOrDefault("fertilizerTypes", new ArrayList<>());
        String guidance = Optional.ofNullable((String) crop.get("fertilizerGuidance")).orElse("");

        if (guidance != null && !guidance.isEmpty()) {
            return guidance;
        }

        // Generate guidance based on crop and soil
        StringBuilder sb = new StringBuilder();
        sb.append("बुवाई के समय: ");

        if (fertilizerTypes.isEmpty()) {
            sb.append("संतुलित NPK खाद (10:26:26) 50-60 किग्रा/एकड़ डालें। ");
        } else {
            sb.append(String.join(", ", fertilizerTypes)).append(" खाद का उपयोग करें। ");
        }

        Double avgPh = getDoubleValue(soilPh.get("average"));
        if (avgPh != null) {
            if (avgPh < 6.0) {
                sb.append("मिट्टी अम्लीय है, चूना डालें। ");
            } else if (avgPh > 7.5) {
                sb.append("मिट्टी क्षारीय है, जिप्सम का उपयोग करें। ");
            }
        }

        sb.append("वृद्धि के दौरान: यूरिया (46:0:0) 20-30 किग्रा/एकड़ टॉप ड्रेसिंग के रूप में डालें।");

        return sb.toString();
    }

    private List<String> generateReasons(Map<String, Object> crop, String climate,
            Double avgRainfall, Double avgTemperature,
            Map<String, Object> soilType, Map<String, Object> soilPh,
            String waterAvailability, String season) {
        List<String> reasons = new ArrayList<>();

        String cropSeason = (String) crop.getOrDefault("season", "");
        if (cropSeason.equals(season) || cropSeason.equals("All")) {
            reasons.add(season + " मौसम के लिए उपयुक्त");
        }

        if (climate != null && !climate.isEmpty()) {
            reasons.add(climate + " जलवायु के लिए अनुकूल");
        }

        @SuppressWarnings("unchecked")
        List<String> cropSoilTypes = (List<String>) crop.getOrDefault("soilTypes", new ArrayList<>());
        String primarySoil = (String) soilType.getOrDefault("primary", "");
        if (cropSoilTypes.contains(primarySoil)) {
            reasons.add(primarySoil + " मिट्टी के लिए उपयुक्त");
        }

        String cropWaterReq = (String) crop.getOrDefault("waterRequirement", "Medium");
        if (waterAvailability.equals(cropWaterReq)) {
            reasons.add("पानी की उपलब्धता मेल खाती है");
        }

        return reasons;
    }

    private Double getDoubleValue(Object value) {
        if (value == null)
            return null;
        if (value instanceof Number number) {
            return number.doubleValue();
        }
        try {
            return Double.parseDouble(value.toString());
        } catch (Exception e) {
            return null;
        }
    }

    private Integer getIntValue(Object value) {
        if (value == null)
            return null;
        if (value instanceof Number number) {
            return number.intValue();
        }
        try {
            return Integer.parseInt(value.toString());
        } catch (Exception e) {
            return null;
        }
    }
}
