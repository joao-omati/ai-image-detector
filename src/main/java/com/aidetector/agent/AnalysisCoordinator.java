package com.aidetector.agent;

import jadex.bridge.IInternalAccess;
import jadex.commons.future.IFuture;
import jadex.commons.future.Future;
import jadex.commons.future.TerminationCommand;

import com.aidetector.service.IAnalyzerService;
import com.aidetector.analyzer.*;
import com.aidetector.model.*;

import java.util.*;

public class AnalysisCoordinator {
    
    private IInternalAccess agent;
    private List<IAnalyzerService> analyzers;
    private boolean ready;
    
    public AnalysisCoordinator(IInternalAccess agent) {
        this.agent = agent;
        this.analyzers = new ArrayList<>();
        this.ready = false;
        setupAnalyzers();
    }
    
    private void setupAnalyzers() {
        analyzers.add(new MetadataAnalyzer());
        analyzers.add(new ArtifactAnalyzer());
        analyzers.add(new ConsistencyAnalyzer());
        analyzers.add(new ForensicAnalyzer());
        
        this.ready = true;
        System.out.println("✅ " + analyzers.size() + " analisadores configurados");
    }
    
    public IFuture<DetectionResult> initiateAnalysis(ImageData image) {
        Future<DetectionResult> ret = new Future<DetectionResult>();
        
        if (!ready) {
            DetectionResult error = new DetectionResult();
            error.addIssue("Sistema não está pronto para análise");
            ret.setResult(error);
            return ret;
        }
        
        List<IFuture<AnalysisResult>> futures = new ArrayList<>();
        
        for (IAnalyzerService analyzer : analyzers) {
            try {
                futures.add(analyzer.analyze(image));
            } catch (Exception e) {
                System.err.println("Erro no analisador " + analyzer.getAnalyzerType() + ": " + e.getMessage());
            }
        }
        
        if (futures.isEmpty()) {
            DetectionResult error = new DetectionResult();
            error.addIssue("Nenhum analisador disponível");
            ret.setResult(error);
            return ret;
        }
        
        Future.all(futures.toArray(new IFuture[0]))
            .addResultListener(new TerminationCommand<Object[]>(ret) {
                public void terminated(Object[] results) {
                    DetectionResult finalResult = aggregateResults(results, image);
                    ret.setResult(finalResult);
                    image.cleanup();
                }
                
                public void exceptionOccurred(Exception exception) {
                    DetectionResult errorResult = new DetectionResult();
                    errorResult.addIssue("Erro na agregação de resultados: " + exception.getMessage());
                    ret.setResult(errorResult);
                    image.cleanup();
                }
            });
            
        return ret;
    }
    
    private DetectionResult aggregateResults(Object[] results, ImageData image) {
        DetectionResult finalResult = new DetectionResult();
        
        for (Object obj : results) {
            if (obj instanceof AnalysisResult) {
                AnalysisResult analysis = (AnalysisResult) obj;
                
                for (Evidence evidence : analysis.getEvidences()) {
                    finalResult.addEvidence(
                        evidence.getDescription(),
                        evidence.getConfidence(),
                        evidence.getAnalyzerType()
                    );
                }
                
                for (String issue : analysis.getIssues()) {
                    finalResult.addIssue(issue);
                }
            }
        }
        
        System.out.println("📊 Análise concluída para " + image.getFilename() + 
                          " - Probabilidade IA: " + finalResult.getAiProbability());
        
        return finalResult;
    }
    
    public void cleanup() {
        analyzers.clear();
        ready = false;
    }
    
    public boolean isReady() {
        return ready;
    }
}