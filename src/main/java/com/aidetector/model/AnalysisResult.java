package com.aidetector.model;

import java.util.*;

public class AnalysisResult {
    private String analyzerType;
    private List<Evidence> evidences;
    private List<String> issues;
    private long processingTime;
    
    public AnalysisResult(String analyzerType) {
        this.analyzerType = analyzerType;
        this.evidences = new ArrayList<>();
        this.issues = new ArrayList<>();
        this.processingTime = 0;
    }
    
    public void addEvidence(String description, double confidence) {
        this.evidences.add(new Evidence(description, confidence, analyzerType));
    }
    
    public void addIssue(String issue) {
        this.issues.add(issue);
    }
    
    // Getters
    public String getAnalyzerType() { return analyzerType; }
    public List<Evidence> getEvidences() { return Collections.unmodifiableList(evidences); }
    public List<String> getIssues() { return Collections.unmodifiableList(issues); }
    public long getProcessingTime() { return processingTime; }
    public void setProcessingTime(long processingTime) { this.processingTime = processingTime; }
    
    public boolean hasEvidences() {
        return !evidences.isEmpty();
    }
    
    public double getAverageConfidence() {
        if (evidences.isEmpty()) return 0.0;
        return evidences.stream()
            .mapToDouble(Evidence::getConfidence)
            .average()
            .orElse(0.0);
    }
    
    @Override
    public String toString() {
        return String.format("AnalysisResult{type=%s, evidences=%d, issues=%d, time=%dms}", 
            analyzerType, evidences.size(), issues.size(), processingTime);
    }
}