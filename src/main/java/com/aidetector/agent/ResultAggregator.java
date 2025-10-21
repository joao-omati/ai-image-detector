package com.aidetector.agent;

import com.aidetector.model.DetectionResult;
import com.aidetector.model.Evidence;
import com.aidetector.model.AnalysisResult;

import java.util.*;

public class ResultAggregator {
    
    public DetectionResult aggregateResults(List<AnalysisResult> analysisResults) {
        DetectionResult finalResult = new DetectionResult();
        
        Map<String, List<Evidence>> evidenceByType = new HashMap<>();
        
        // Agrupar evidências por tipo de analisador
        for (AnalysisResult analysis : analysisResults) {
            for (Evidence evidence : analysis.getEvidences()) {
                evidenceByType
                    .computeIfAbsent(evidence.getAnalyzerType(), k -> new ArrayList<>())
                    .add(evidence);
            }
            
            // Adicionar issues
            for (String issue : analysis.getIssues()) {
                finalResult.addIssue(issue);
            }
        }
        
        // Processar evidências agrupadas
        for (Map.Entry<String, List<Evidence>> entry : evidenceByType.entrySet()) {
            processEvidenceGroup(entry.getKey(), entry.getValue(), finalResult);
        }
        
        return finalResult;
    }
    
    private void processEvidenceGroup(String analyzerType, List<Evidence> evidences, DetectionResult finalResult) {
        if (evidences.isEmpty()) {
            return;
        }
        
        // Calcular confiança média para este analisador
        double avgConfidence = evidences.stream()
            .mapToDouble(Evidence::getConfidence)
            .average()
            .orElse(0.0);
        
        // Encontrar evidência mais forte
        Evidence strongestEvidence = evidences.stream()
            .max(Comparator.comparingDouble(Evidence::getConfidence))
            .orElse(evidences.get(0));
        
        // Adicionar evidência consolidada
        if (avgConfidence > 0.3) {
            String description = String.format(
                "%s: %d evidências encontradas (mais forte: %s)",
                analyzerType,
                evidences.size(),
                strongestEvidence.getDescription()
            );
            
            finalResult.addEvidence(description, avgConfidence, analyzerType);
        }
    }
    
    public Map<String, Object> generateReport(DetectionResult result) {
        Map<String, Object> report = new HashMap<>();
        
        report.put("imageId", result.getImageId());
        report.put("aiProbability", result.getAiProbability());
        report.put("finalVerdict", result.getFinalVerdict());
        report.put("analysisTimestamp", result.getAnalysisTimestamp());
        
        // Estatísticas de evidências
        Map<String, Long> evidenceCount = new HashMap<>();
        for (Evidence evidence : result.getEvidences()) {
            evidenceCount.merge(evidence.getAnalyzerType(), 1L, Long::sum);
        }
        report.put("evidenceCountByType", evidenceCount);
        
        // Confiança por tipo
        report.put("confidenceByType", result.getConfidenceScores());
        
        // Issues
        report.put("issues", result.getIssues());
        report.put("hasIssues", !result.getIssues().isEmpty());
        
        return report;
    }
}3