package com.aidetector.model;

import java.util.*;

public class DetectionResult {
    private double aiProbability;
    private List<Evidence> evidences;
    private List<String> issues;
    private String finalVerdict;
    private Map<String, Double> confidenceScores;
    private long analysisTimestamp;
    private String imageId;
    
    public DetectionResult() {
        this.evidences = new ArrayList<>();
        this.issues = new ArrayList<>();
        this.confidenceScores = new HashMap<>();
        this.analysisTimestamp = System.currentTimeMillis();
        this.imageId = UUID.randomUUID().toString();
    }
    
    public void addEvidence(String description, double confidence, String analyzerType) {
        Evidence evidence = new Evidence(description, confidence, analyzerType);
        this.evidences.add(evidence);
        this.confidenceScores.put(analyzerType, confidence);
        recalculateProbability();
    }
    
    public void addIssue(String issue) {
        this.issues.add(issue);
    }
    
    private void recalculateProbability() {
        if (evidences.isEmpty()) {
            this.aiProbability = 0.0;
            this.finalVerdict = "INCONCLUSIVE";
            return;
        }
        
        double weightedSum = 0.0;
        double totalWeight = 0.0;
        
        for (Evidence evidence : evidences) {
            double weight = getAnalyzerWeight(evidence.getAnalyzerType());
            weightedSum += evidence.getConfidence() * weight;
            totalWeight += weight;
        }
        
        this.aiProbability = totalWeight > 0 ? weightedSum / totalWeight : 0.0;
        
        // Determinar veredito final
        if (aiProbability >= 0.8) {
            this.finalVerdict = "HIGHLY_LIKELY_AI";
        } else if (aiProbability >= 0.6) {
            this.finalVerdict = "LIKELY_AI";
        } else if (aiProbability >= 0.4) {
            this.finalVerdict = "UNCERTAIN";
        } else if (aiProbability >= 0.2) {
            this.finalVerdict = "LIKELY_REAL";
        } else {
            this.finalVerdict = "HIGHLY_LIKELY_REAL";
        }
    }
    
    private double getAnalyzerWeight(String analyzerType) {
        Map<String, Double> weights = Map.of(
            "FORENSIC", 1.2,
            "ARTIFACT", 1.1,
            "METADATA", 1.0,
            "CONSISTENCY", 0.9
        );
        return weights.getOrDefault(analyzerType, 1.0);
    }
    
    // Getters
    public double getAiProbability() { return aiProbability; }
    public List<Evidence> getEvidences() { return Collections.unmodifiableList(evidences); }
    public List<String> getIssues() { return Collections.unmodifiableList(issues); }
    public String getFinalVerdict() { return finalVerdict; }
    public Map<String, Double> getConfidenceScores() { return Collections.unmodifiableMap(confidenceScores); }
    public long getAnalysisTimestamp() { return analysisTimestamp; }
    public String getImageId() { return imageId; }
    
    public String getSummary() {
        return String.format(
            "DetectionResult{probability=%.2f, verdict=%s, evidences=%d, issues=%d}",
            aiProbability, finalVerdict, evidences.size(), issues.size()
        );
    }
}