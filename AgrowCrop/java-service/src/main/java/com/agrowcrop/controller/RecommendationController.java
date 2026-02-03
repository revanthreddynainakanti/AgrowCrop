package com.agrowcrop.controller;

import com.agrowcrop.dto.RecommendationRequest;
import com.agrowcrop.dto.RecommendationResponse;
import com.agrowcrop.model.Crop;
import com.agrowcrop.model.Region;
import com.agrowcrop.repository.CropRepository;
import com.agrowcrop.repository.RegionRepository;
import com.agrowcrop.service.CropRecommendationService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/recommendations")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:5173")
public class RecommendationController {

    private final CropRecommendationService recommendationService;
    private final RegionRepository regionRepository;
    private final CropRepository cropRepository;
    private final ObjectMapper objectMapper;

    @PostMapping
    public ResponseEntity<RecommendationResponse> getRecommendations(@RequestBody Map<String, String> body) {
        String season = body.get("season");
        String state = body.get("state");

        if (season == null || state == null) {
            return ResponseEntity.status(400).build();
        }

        Region region = regionRepository.findByStateIgnoreCase(state).orElse(null);
        if (region == null) {
            return ResponseEntity.status(404).build();
        }

        List<Crop> seasonCrops = cropRepository.findBySeasonOrSeason(season, "All");

        RecommendationRequest request = new RecommendationRequest();
        request.setSeason(season);
        request.setState(state);
        request.setRegion(objectMapper.convertValue(region, new TypeReference<Map<String, Object>>() {
        }));
        request.setCrops(objectMapper.convertValue(seasonCrops, new TypeReference<List<Map<String, Object>>>() {
        }));

        RecommendationResponse response = recommendationService.generateRecommendations(request);
        response.setState(state);
        response.setSeason(season);
        response.setRegionData(request.getRegion());

        return ResponseEntity.ok(response);
    }

    @PostMapping("/analyze")
    public ResponseEntity<RecommendationResponse> analyzeRecommendations(
            @RequestBody RecommendationRequest request) {

        // Enrich request if data is missing using repositories
        if (request.getRegion() == null && request.getState() != null) {
            regionRepository.findByStateIgnoreCase(request.getState())
                    .ifPresent(r -> request
                            .setRegion(objectMapper.convertValue(r, new TypeReference<Map<String, Object>>() {
                            })));
        }
        if (request.getCrops() == null) {
            List<Crop> allCrops = cropRepository.findAll();
            request.setCrops(objectMapper.convertValue(allCrops, new TypeReference<List<Map<String, Object>>>() {
            }));
        }

        RecommendationResponse response = recommendationService.generateRecommendations(request);

        // Enrich response for frontend
        response.setState(request.getState());
        response.setSeason(request.getSeason());
        response.setRegionData(request.getRegion());

        return ResponseEntity.ok(response);
    }
}
