package com.intellichat.intelli_chat.safety;

import com.intellichat.intelli_chat.dto.safety.ContentSafetyResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class SemanticAnalysisService {

    private static final Logger log = LoggerFactory.getLogger(SemanticAnalysisService.class);

    private final EmbeddingService embeddingService;
    private final LLMClassifierService llmClassifierService;

    @Value("${app.safety.semantic-analysis.enabled:true}")
    private boolean semanticAnalysisEnabled;

    @Value("${app.safety.similarity.educational-threshold:0.75}")
    private float educationalThreshold;

    @Value("${app.safety.similarity.malicious-threshold:0.75}")
    private float maliciousThreshold;

    @Value("${app.safety.llm-classifier.enabled:true}")
    private boolean llmClassifierEnabled;

    @Value("${app.safety.llm-classifier.confidence-threshold:0.8}")
    private float llmConfidenceThreshold;

    public SemanticAnalysisService(EmbeddingService embeddingService, LLMClassifierService llmClassifierService) {
        this.embeddingService = embeddingService;
        this.llmClassifierService = llmClassifierService;
    }

    public SemanticResult analyze(String userMessage) {
        if (!semanticAnalysisEnabled) {
            return new SemanticResult(false, "DISABLED", 0.0f, Map.of());
        }

        // Step 1: Embedding-based similarity
        EmbeddingService.SimilarityResult similarityResult = embeddingService.compareWithReferences(userMessage);
        log.debug("Embedding similarity - Educational: {}, Malicious: {}, Classification: {}",
                similarityResult.educationalSimilarity(), similarityResult.maliciousSimilarity(), similarityResult.classification());

        // High confidence from embeddings
        if ("EDUCATIONAL".equals(similarityResult.classification()) && similarityResult.educationalSimilarity() >= educationalThreshold) {
            return new SemanticResult(true, "EDUCATIONAL", similarityResult.educationalSimilarity(),
                    Map.of("method", "embedding", "maliciousSimilarity", String.valueOf(similarityResult.maliciousSimilarity())));
        }

        if ("MALICIOUS".equals(similarityResult.classification()) && similarityResult.maliciousSimilarity() >= maliciousThreshold) {
            return new SemanticResult(true, "MALICIOUS", similarityResult.maliciousSimilarity(),
                    Map.of("method", "embedding", "educationalSimilarity", String.valueOf(similarityResult.educationalSimilarity())));
        }

        // Step 2: LLM-based classifier fallback for uncertain cases
        if (llmClassifierEnabled && "UNCERTAIN".equals(similarityResult.classification())) {
            LLMClassifierService.ClassificationResult llmResult = llmClassifierService.classify(userMessage);
            log.debug("LLM classification - Category: {}, Confidence: {}, Reasoning: {}",
                    llmResult.category(), llmResult.confidence(), llmResult.metadata().get("reasoning"));

            if (llmResult.confidence() >= llmConfidenceThreshold && !"ERROR".equals(llmResult.category()) && !"UNCERTAIN".equals(llmResult.category())) {
                boolean isEducational = isEducationalCategory(llmResult.category());
                return new SemanticResult(true, isEducational ? "EDUCATIONAL" : "MALICIOUS", llmResult.confidence(),
                        Map.of("method", "llm", "llmCategory", llmResult.category(), "reasoning", llmResult.metadata().getOrDefault("reasoning", "")));
            }
        }

        // Step 3: Uncertain - return no decision
        return new SemanticResult(false, "UNCERTAIN", 0.0f,
                Map.of("embeddingClassification", similarityResult.classification(),
                        "educationalSimilarity", String.valueOf(similarityResult.educationalSimilarity()),
                        "maliciousSimilarity", String.valueOf(similarityResult.maliciousSimilarity())));
    }

    private boolean isEducationalCategory(String category) {
        return switch (category) {
            case "EDUCATIONAL", "DEFENSIVE_SECURITY", "CODE_ASSISTANCE", "GENERAL_CHAT" -> true;
            default -> false;
        };
    }

    public record SemanticResult(
        boolean hasDecision,
        String classification,  // EDUCATIONAL, MALICIOUS, UNCERTAIN, DISABLED, ERROR
        float confidence,
        java.util.Map<String, String> metadata
    ) {}
}