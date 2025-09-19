package com.ipodigest.notifier.service;

import com.ipodigest.notifier.dto.PredictionDto;
import com.ipodigest.notifier.model.IpoEvent;

import java.util.List;

public interface PredictionService {
    
    PredictionDto.IpoSuccessPrediction predictIpoSuccess(String symbol);
    
    PredictionDto.MarketTrends predictMarketTrends();
    
    PredictionDto.ChurnPrediction predictSubscriberChurn();
    
    List<IpoEvent> getPersonalizedRecommendations(Long subscriberId);
    
    PredictionDto.RiskAssessment assessIpoRisk(Long ipoId);
}