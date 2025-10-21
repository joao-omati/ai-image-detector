package com.aidetector.service;

import jadex.bridge.service.annotation.Service;
import jadex.bridge.service.annotation.ServiceComponent;
import jadex.bridge.IInternalAccess;
import jadex.commons.future.IFuture;
import jadex.commons.future.Future;
import jadex.micro.annotation.Agent;
import jadex.micro.annotation.AgentCreated;
import jadex.micro.annotation.Implementation;
import jadex.micro.annotation.ProvidedService;
import jadex.micro.annotation.ProvidedServices;

import com.aidetector.model.DetectionResult;
import com.aidetector.model.DetectionStats;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.Map;

@Service
@ProvidedServices(@ProvidedService(
    type = IDetectionStatsService.class, 
    implementation = @Implementation(DetectionStatsService.class)
))
public class DetectionStatsService implements IDetectionStatsService {
    
    @Agent
    protected IInternalAccess agent;
    
    // Estatísticas principais
    private AtomicLong totalAnalyses = new AtomicLong(0);
    private AtomicLong aiDetections = new AtomicLong(0);
    private AtomicLong realDetections = new AtomicLong(0);
    private AtomicLong uncertainDetections = new AtomicLong(0);
    
    // Estatísticas por analisador
    private Map<String, AtomicLong> analyzerUsage = new ConcurrentHashMap<>();
    private Map<String, AtomicLong> analyzerFindings = new ConcurrentHashMap<>();
    
    // Tempos de processamento
    private AtomicLong totalProcessingTime = new AtomicLong(0);
    private AtomicLong lastAnalysisTimestamp = new AtomicLong(0);
    
    // Estatísticas de confiança
    private AtomicLong highConfidenceAnalyses = new AtomicLong(0);
    private AtomicLong mediumConfidenceAnalyses = new AtomicLong(0);
    private AtomicLong lowConfidenceAnalyses = new AtomicLong(0);
    
    @AgentCreated
    public void setup() {
        System.out.println("📊 DetectionStatsService iniciado");
        initializeAnalyzerStats();
    }
    
    private void initializeAnalyzerStats() {
        String[] analyzerTypes = {"METADATA", "ARTIFACT", "CONSISTENCY", "FORENSIC"};
        for (String type : analyzerTypes) {
            analyzerUsage.put(type, new AtomicLong(0));
            analyzerFindings.put(type, new AtomicLong(0));
        }
    }
    
    @Override
    public void recordAnalysis(DetectionResult result) {
        if (result == null) return;
        
        totalAnalyses.incrementAndGet();
        lastAnalysisTimestamp.set(System.currentTimeMillis());
        
        double probability = result.getAiProbability();
        
        // Classificar por probabilidade
        if (probability >= 0.7) {
            aiDetections.incrementAndGet();
            highConfidenceAnalyses.incrementAndGet();
        } else if (probability >= 0.3) {
            uncertainDetections.incrementAndGet();
            mediumConfidenceAnalyses.incrementAndGet();
        } else {
            realDetections.incrementAndGet();
            lowConfidenceAnalyses.incrementAndGet();
        }
        
        // Registrar uso dos analisadores
        recordAnalyzerUsage(result);
        
        System.out.println("📈 Estatística registrada: " + result.getSummary());
    }
    
    private void recordAnalyzerUsage(DetectionResult result) {
        for (String analyzerType : result.getConfidenceScores().keySet()) {
            // Incrementar uso do analisador
            analyzerUsage.computeIfAbsent(analyzerType, k -> new AtomicLong(0))
                        .incrementAndGet();
            
            // Registrar se encontrou evidências
            long findingsCount = result.getEvidences().stream()
                .filter(evidence -> analyzerType.equals(evidence.getAnalyzerType()))
                .count();
                
            if (findingsCount > 0) {
                analyzerFindings.computeIfAbsent(analyzerType, k -> new AtomicLong(0))
                              .incrementAndGet();
            }
        }
    }
    
    @Override
    public void recordProcessingTime(long processingTime) {
        totalProcessingTime.addAndGet(processingTime);
    }
    
    @Override
    public IFuture<DetectionStats> getStats() {
        DetectionStats stats = new DetectionStats();
        long total = totalAnalyses.get();
        
        // Estatísticas básicas
        stats.setTotalAnalyses(total);
        stats.setAiDetections(aiDetections.get());
        stats.setRealDetections(realDetections.get());
        stats.setUncertainDetections(uncertainDetections.get());
        
        // Calcular porcentagens
        if (total > 0) {
            stats.setAiPercentage((double) aiDetections.get() / total * 100);
            stats.setRealPercentage((double) realDetections.get() / total * 100);
            stats.setUncertainPercentage((double) uncertainDetections.get() / total * 100);
            
            // Tempo médio de processamento
            stats.setAverageProcessingTime((double) totalProcessingTime.get() / total);
        }
        
        // Estatísticas de uso dos analisadores
        Map<String, Long> usageStats = new ConcurrentHashMap<>();
        analyzerUsage.forEach((type, count) -> usageStats.put(type, count.get()));
        stats.setAnalyzerUsage(usageStats);
        
        // Estatísticas de confiança
        if (total > 0) {
            stats.setHighConfidencePercentage((double) highConfidenceAnalyses.get() / total * 100);
            stats.setMediumConfidencePercentage((double) mediumConfidenceAnalyses.get() / total * 100);
            stats.setLowConfidencePercentage((double) lowConfidenceAnalyses.get() / total * 100);
        }
        
        // Timestamp da última análise
        stats.setLastAnalysisTimestamp(lastAnalysisTimestamp.get());
        
        return new Future<>(stats);
    }
    
    @Override
    public IFuture<Map<String, Object>> getDetailedStats() {
        Map<String, Object> detailedStats = new ConcurrentHashMap<>();
        
        // Estatísticas básicas
        detailedStats.put("totalAnalyses", totalAnalyses.get());
        detailedStats.put("aiDetections", aiDetections.get());
        detailedStats.put("realDetections", realDetections.get());
        detailedStats.put("uncertainDetections", uncertainDetections.get());
        
        // Estatísticas de analisadores detalhadas
        Map<String, Map<String, Long>> analyzerDetails = new ConcurrentHashMap<>();
        analyzerUsage.forEach((type, usageCount) -> {
            Map<String, Long> analyzerStat = new ConcurrentHashMap<>();
            analyzerStat.put("usage", usageCount.get());
            analyzerStat.put("findings", analyzerFindings.getOrDefault(type, new AtomicLong(0)).get());
            analyzerStat.put("effectiveness", usageCount.get() > 0 ? 
                (analyzerFindings.getOrDefault(type, new AtomicLong(0)).get() * 100 / usageCount.get()) : 0);
            analyzerDetails.put(type, analyzerStat);
        });
        detailedStats.put("analyzerDetails", analyzerDetails);
        
        // Estatísticas de tempo
        detailedStats.put("totalProcessingTimeMs", totalProcessingTime.get());
        detailedStats.put("averageProcessingTimeMs", totalAnalyses.get() > 0 ? 
            totalProcessingTime.get() / totalAnalyses.get() : 0);
        detailedStats.put("lastAnalysisTimestamp", lastAnalysisTimestamp.get());
        
        // Estatísticas de confiança
        detailedStats.put("highConfidenceAnalyses", highConfidenceAnalyses.get());
        detailedStats.put("mediumConfidenceAnalyses", mediumConfidenceAnalyses.get());
        detailedStats.put("lowConfidenceAnalyses", lowConfidenceAnalyses.get());
        
        return new Future<>(detailedStats);
    }
    
    @Override
    public IFuture<Boolean> resetStats() {
        totalAnalyses.set(0);
        aiDetections.set(0);
        realDetections.set(0);
        uncertainDetections.set(0);
        highConfidenceAnalyses.set(0);
        mediumConfidenceAnalyses.set(0);
        lowConfidenceAnalyses.set(0);
        totalProcessingTime.set(0);
        lastAnalysisTimestamp.set(0);
        
        // Resetar estatísticas dos analisadores
        analyzerUsage.values().forEach(count -> count.set(0));
        analyzerFindings.values().forEach(count -> count.set(0));
        
        System.out.println("🔄 Estatísticas resetadas");
        return new Future<>(true);
    }
    
    @Override
    public IFuture<Long> getTotalAnalyses() {
        return new Future<>(totalAnalyses.get());
    }
    
    @Override
    public IFuture<Double> getAIDetectionRate() {
        long total = totalAnalyses.get();
        if (total == 0) return new Future<>(0.0);
        return new Future<>((double) aiDetections.get() / total * 100);
    }
    
    @Override
    public IFuture<Map<String, Double>> getAnalyzerEffectiveness() {
        Map<String, Double> effectiveness = new ConcurrentHashMap<>();
        
        analyzerUsage.forEach((type, usageCount) -> {
            long usage = usageCount.get();
            long findings = analyzerFindings.getOrDefault(type, new AtomicLong(0)).get();
            double rate = usage > 0 ? (double) findings / usage * 100 : 0.0;
            effectiveness.put(type, rate);
        });
        
        return new Future<>(effectiveness);
    }
}