package com.ipodigest.notifier.controller;

import com.ipodigest.notifier.dto.PredictionDto;
import com.ipodigest.notifier.model.IpoEvent;
import com.ipodigest.notifier.service.PredictionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/predictions")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "AI Predictions", description = "AI-powered prediction and recommendation endpoints")
public class PredictionController {
    
    private final PredictionService predictionService;
    
    @GetMapping("/ipo-success")
    @Operation(summary = "Predict IPO success", 
               description = "Get AI-powered prediction for IPO listing performance and success probability")
    @ApiResponse(responseCode = "200", description = "IPO success prediction generated successfully")
    public ResponseEntity<PredictionDto.IpoSuccessPrediction> predictIpoSuccess(
            @Parameter(description = "IPO symbol or company identifier", example = "TECHIN", required = true)
            @RequestParam String symbol) {
        return ResponseEntity.ok(predictionService.predictIpoSuccess(symbol));
    }
    
    @GetMapping("/market-trends")
    public ResponseEntity<PredictionDto.MarketTrends> predictMarketTrends() {
        return ResponseEntity.ok(predictionService.predictMarketTrends());
    }
    
    @GetMapping("/subscriber-churn")
    public ResponseEntity<PredictionDto.ChurnPrediction> predictSubscriberChurn() {
        return ResponseEntity.ok(predictionService.predictSubscriberChurn());
    }
    
    @GetMapping("/recommendations")
    public ResponseEntity<List<IpoEvent>> getPersonalizedRecommendations(
            @RequestParam Long subscriberId) {
        return ResponseEntity.ok(predictionService.getPersonalizedRecommendations(subscriberId));
    }
    
    @GetMapping("/risk-assessment")
    public ResponseEntity<PredictionDto.RiskAssessment> assessIpoRisk(
            @RequestParam Long ipoId) {
        return ResponseEntity.ok(predictionService.assessIpoRisk(ipoId));
    }
}