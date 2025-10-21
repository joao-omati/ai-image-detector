package com.aidetector.model;

import java.util.*;

public class DetectionStats {
    private long totalAnalyses;
    private long aiDetections;
    private long realDetections;
    private long uncertainDetections;
    private Map<String, Long> analyzerUsage;
    private double averageProcessingTime;
    private double aiPercentage;
    private double realPercentage;
    private double uncertainPercentage;
    
    public DetectionStats() {
        this.analyzerUsage = new HashMap<>();
    }
    
    // Getters and Setters
    public long getTotalAnalyses() { return totalAnalyses; }
    public void setTotalAnalyses(long totalAnalyses) { this.totalAnalyses = totalAnalyses; }
    
    public long getAiDetections() { return aiDetections; }
    public void setAiDetections(long aiDetections) { this.aiDetections = aiDetections; }
    
    public long getRealDetections() { return realDetections; }
    public void setRealDetections(long realDetections) { this.realDetections = realDetections; }
    
    public long getUncertainDetections() { return uncertainDetections; }
    public void setUncertainDetections(long uncertainDetections) { this.uncertainDetections = uncertainDetections; }
    
    public Map<String, Long> getAnalyzerUsage() { return Collections.unmodifiableMap(analyzerUsage); }
    public void setAnalyzerUsage(Map<String, Long> analyzerUsage) { this.analyzerUsage = new HashMap<>(analyzerUsage); }
    
    public double getAverageProcessingTime() { return averageProcessingTime; }
    public void setAverageProcessingTime(double averageProcessingTime) { this.averageProcessingTime = averageProcessingTime; }
    
    public double getAiPercentage() { return aiPercentage; }
    public void setAiPercentage(double aiPercentage) { this.aiPercentage = aiPercentage; }
    
    public double getRealPercentage() { return realPercentage; }
    public void setRealPercentage(double realPercentage) { this.realPercentage = realPercentage; }
    
    public double getUncertainPercentage() { return uncertainPercentage; }
    public void setUncertainPercentage(double uncertainPercentage) { this.uncertainPercentage = uncertainPercentage; }
    
    public void incrementAnalyzerUsage(String analyzerType) {
        analyzerUsage.merge(analyzerType, 1L, Long::sum);
    }
    
    public String getSummary() {
        return String.format(
            "Total: %d, AI: %d (%.1f%%), Real: %d (%.1f%%), Uncertain: %d (%.1f%%)",
            totalAnalyses, aiDetections, aiPercentage, realDetections, realPercentage, 
            uncertainDetections, uncertainPercentage
        );
    }
}