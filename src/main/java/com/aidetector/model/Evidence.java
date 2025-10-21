package com.aidetector.model;

public class Evidence {
    private String description;
    private double confidence;
    private String analyzerType;
    private long timestamp;
    
    public Evidence(String description, double confidence, String analyzerType) {
        this.description = description;
        this.confidence = confidence;
        this.analyzerType = analyzerType;
        this.timestamp = System.currentTimeMillis();
    }
    
    // Getters
    public String getDescription() { return description; }
    public double getConfidence() { return confidence; }
    public String getAnalyzerType() { return analyzerType; }
    public long getTimestamp() { return timestamp; }
    
    @Override
    public String toString() {
        return String.format("[%s] %s (Confidence: %.2f)", 
            analyzerType, description, confidence);
    }
}