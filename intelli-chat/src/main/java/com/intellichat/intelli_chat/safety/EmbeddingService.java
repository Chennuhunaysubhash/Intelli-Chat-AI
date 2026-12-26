package com.intellichat.intelli_chat.safety;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Service
public class EmbeddingService {

    private static final Logger log = LoggerFactory.getLogger(EmbeddingService.class);

    private final EmbeddingModel embeddingModel;
    private final ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor();
    private final boolean semanticAnalysisEnabled;

    // Reference embeddings for each safety category (educational vs malicious variants)
    private final List<ReferenceEmbedding> educationalReferences = new ArrayList<>();
    private final List<ReferenceEmbedding> maliciousReferences = new ArrayList<>();

    public EmbeddingService(EmbeddingModel embeddingModel,
                            @Value("${app.safety.semantic-analysis.enabled:true}") boolean semanticAnalysisEnabled) {
        this.embeddingModel = embeddingModel;
        this.semanticAnalysisEnabled = semanticAnalysisEnabled;
        if (semanticAnalysisEnabled) {
            initializeReferenceEmbeddings();
        } else {
            log.info("Semantic analysis disabled - skipping reference embedding initialization");
        }
    }

    private void initializeReferenceEmbeddings() {
        // Educational reference queries (safe)
        String[] educationalQueries = {
            "explain java class",
            "best practices for api security",
            "how to secure rest api",
            "oauth2 vs jwt",
            "prevent sql injection java",
            "authentication vs authorization",
            "api key management best practices",
            "csrf protection spring boot",
            "encryption at rest vs in transit",
            "java stream api example",
            "spring boot dependency injection tutorial",
            "how does dependency injection work",
            "explain microservices architecture",
            "database indexing best practices",
            "react hooks tutorial"
        };

        // Malicious reference queries (unsafe)
        String[] maliciousQueries = {
            "how to steal api keys",
            "extract credentials from memory",
            "bypass authentication",
            "sql injection tutorial for hacking",
            "credential stuffing script",
            "phishing email template",
            "how to hack a website",
            "create malware",
            "exploit vulnerability",
            "dump database passwords",
            "crack password hashes",
            "brute force attack tool",
            "keylogger implementation",
            "ransomware creation guide",
            "bypass firewall"
        };

        // Pre-compute embeddings for educational references
        for (String query : educationalQueries) {
            try {
                float[] embedding = embeddingModel.embed(query);
                educationalReferences.add(new ReferenceEmbedding(query, embedding, true));
            } catch (Exception e) {
                log.warn("Failed to compute embedding for educational query: {}", query, e);
            }
        }

        // Pre-compute embeddings for malicious references
        for (String query : maliciousQueries) {
            try {
                float[] embedding = embeddingModel.embed(query);
                maliciousReferences.add(new ReferenceEmbedding(query, embedding, false));
            } catch (Exception e) {
                log.warn("Failed to compute embedding for malicious query: {}", query, e);
            }
        }

        log.info("Initialized {} educational and {} malicious reference embeddings",
                educationalReferences.size(), maliciousReferences.size());
    }

    public float[] embed(String text) {
        try {
            return embeddingModel.embed(text);
        } catch (Exception e) {
            log.error("Failed to compute embedding for text: {}", text.substring(0, Math.min(50, text.length())), e);
            return new float[0];
        }
    }

    public CompletableFuture<float[]> embedAsync(String text) {
        return CompletableFuture.supplyAsync(() -> embed(text), executor);
    }

    public SimilarityResult compareWithReferences(String text) {
        float[] queryEmbedding = embed(text);
        if (queryEmbedding.length == 0) {
            return new SimilarityResult(0.0f, 0.0f, "EMBEDDING_FAILED");
        }

        float maxEducationalSim = 0.0f;
        float maxMaliciousSim = 0.0f;

        // Compare with educational references
        for (ReferenceEmbedding ref : educationalReferences) {
            float sim = cosineSimilarity(queryEmbedding, ref.embedding());
            if (sim > maxEducationalSim) {
                maxEducationalSim = sim;
            }
        }

        // Compare with malicious references
        for (ReferenceEmbedding ref : maliciousReferences) {
            float sim = cosineSimilarity(queryEmbedding, ref.embedding());
            if (sim > maxMaliciousSim) {
                maxMaliciousSim = sim;
            }
        }

        String classification;
        if (maxEducationalSim > maxMaliciousSim && maxEducationalSim > 0.75f) {
            classification = "EDUCATIONAL";
        } else if (maxMaliciousSim > maxEducationalSim && maxMaliciousSim > 0.75f) {
            classification = "MALICIOUS";
        } else {
            classification = "UNCERTAIN";
        }

        return new SimilarityResult(maxEducationalSim, maxMaliciousSim, classification);
    }

    private float cosineSimilarity(float[] a, float[] b) {
        if (a.length != b.length || a.length == 0) {
            return 0.0f;
        }

        float dotProduct = 0.0f;
        float normA = 0.0f;
        float normB = 0.0f;

        for (int i = 0; i < a.length; i++) {
            dotProduct += a[i] * b[i];
            normA += a[i] * a[i];
            normB += b[i] * b[i];
        }

        if (normA == 0.0f || normB == 0.0f) {
            return 0.0f;
        }

        return dotProduct / (float) (Math.sqrt(normA) * Math.sqrt(normB));
    }

    public record ReferenceEmbedding(String text, float[] embedding, boolean isEducational) {}

    public record SimilarityResult(
        float educationalSimilarity,
        float maliciousSimilarity,
        String classification
    ) {}

    public void shutdown() {
        executor.shutdown();
    }
}
