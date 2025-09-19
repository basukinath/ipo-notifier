package com.ipodigest.notifier.service;

import com.ipodigest.notifier.dto.SentimentDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class SentimentAnalysisService {
    
    private static final List<String> POSITIVE_KEYWORDS = Arrays.asList(
        "growth", "profit", "strong", "bullish", "positive", "excellent", "good", "high"
    );
    
    private static final List<String> NEGATIVE_KEYWORDS = Arrays.asList(
        "loss", "decline", "weak", "bearish", "negative", "poor", "low", "risk"
    );
    
    public SentimentDto.SentimentScore analyzeSentiment(String text) {
        if (text == null || text.trim().isEmpty()) {
            return createNeutralSentiment();
        }
        
        String lowerText = text.toLowerCase();
        int positiveCount = 0;
        int negativeCount = 0;
        
        for (String keyword : POSITIVE_KEYWORDS) {
            positiveCount += countOccurrences(lowerText, keyword);
        }
        
        for (String keyword : NEGATIVE_KEYWORDS) {
            negativeCount += countOccurrences(lowerText, keyword);
        }
        
        return calculateSentiment(positiveCount, negativeCount);
    }
    
    public SentimentDto.MarketSentiment analyzeMarketSentiment(List<String> newsArticles) {
        if (newsArticles == null || newsArticles.isEmpty()) {
            return SentimentDto.MarketSentiment.builder()
                    .overallSentiment("NEUTRAL")
                    .sentimentScore(BigDecimal.valueOf(0.5))
                    .confidence(BigDecimal.valueOf(0.3))
                    .articlesAnalyzed(0)
                    .build();
        }
        
        double totalScore = 0;
        int validArticles = 0;
        
        for (String article : newsArticles) {
            SentimentDto.SentimentScore score = analyzeSentiment(article);
            if (score.getConfidence().compareTo(BigDecimal.valueOf(0.3)) > 0) {
                totalScore += score.getScore().doubleValue();
                validArticles++;
            }
        }
        
        if (validArticles == 0) {
            return createNeutralMarketSentiment(newsArticles.size());
        }
        
        double avgScore = totalScore / validArticles;
        String sentiment = avgScore > 0.6 ? "POSITIVE" : avgScore < 0.4 ? "NEGATIVE" : "NEUTRAL";
        
        return SentimentDto.MarketSentiment.builder()
                .overallSentiment(sentiment)
                .sentimentScore(BigDecimal.valueOf(avgScore))
                .confidence(BigDecimal.valueOf(Math.min(0.9, validArticles * 0.1)))
                .articlesAnalyzed(validArticles)
                .build();
    }
    
    private int countOccurrences(String text, String keyword) {
        int count = 0;
        int index = 0;
        while ((index = text.indexOf(keyword, index)) != -1) {
            count++;
            index += keyword.length();
        }
        return count;
    }
    
    private SentimentDto.SentimentScore calculateSentiment(int positive, int negative) {
        int total = positive + negative;
        if (total == 0) {
            return createNeutralSentiment();
        }
        
        double score = (double) positive / total;
        double confidence = Math.min(0.9, total * 0.1);
        String sentiment = score > 0.6 ? "POSITIVE" : score < 0.4 ? "NEGATIVE" : "NEUTRAL";
        
        return SentimentDto.SentimentScore.builder()
                .sentiment(sentiment)
                .score(BigDecimal.valueOf(score))
                .confidence(BigDecimal.valueOf(confidence))
                .positiveWords(positive)
                .negativeWords(negative)
                .build();
    }
    
    private SentimentDto.SentimentScore createNeutralSentiment() {
        return SentimentDto.SentimentScore.builder()
                .sentiment("NEUTRAL")
                .score(BigDecimal.valueOf(0.5))
                .confidence(BigDecimal.valueOf(0.3))
                .positiveWords(0)
                .negativeWords(0)
                .build();
    }
    
    private SentimentDto.MarketSentiment createNeutralMarketSentiment(int articlesCount) {
        return SentimentDto.MarketSentiment.builder()
                .overallSentiment("NEUTRAL")
                .sentimentScore(BigDecimal.valueOf(0.5))
                .confidence(BigDecimal.valueOf(0.3))
                .articlesAnalyzed(articlesCount)
                .build();
    }
}