package com.aidetector.agent;

import jadex.bridge.service.annotation.Service;
import jadex.bridge.service.annotation.ServiceComponent;
import jadex.bridge.IInternalAccess;
import jadex.bridge.service.types.cms.IComponentManagementService;
import jadex.commons.future.IFuture;
import jadex.commons.future.Future;
import jadex.micro.annotation.Agent;
import jadex.micro.annotation.AgentCreated;
import jadex.micro.annotation.AgentKilled;
import jadex.micro.annotation.Implementation;
import jadex.micro.annotation.ProvidedService;
import jadex.micro.annotation.ProvidedServices;
import jadex.micro.annotation.RequiredService;
import jadex.micro.annotation.RequiredServices;

import com.aidetector.service.IDetectionService;
import com.aidetector.model.*;

@Agent
@ProvidedServices(@ProvidedService(
    type = IDetectionService.class, 
    implementation = @Implementation(AgentDetector.class)
))
@RequiredServices({
    @RequiredService(name = "cms", type = IComponentManagementService.class)
})
public class AgentDetector implements IDetectionService {
    
    @Agent
    protected IInternalAccess agent;
    
    @ServiceComponent
    protected IComponentManagementService cms;
    
    private AnalysisCoordinator coordinator;
    
    @AgentCreated
    public void setup() {
        System.out.println("🤖 AgentDetector iniciado - " + agent.getComponentIdentifier());
        this.coordinator = new AnalysisCoordinator(agent);
    }
    
    @AgentKilled
    public void shutdown() {
        System.out.println("🛑 AgentDetector finalizado");
        if (coordinator != null) {
            coordinator.cleanup();
        }
    }
    
    @Override
    public IFuture<DetectionResult> analyzeImage(ImageData image) {
        System.out.println("🔍 Analisando imagem: " + image.getFilename());
        
        if (image == null || image.getData() == null || image.getData().length == 0) {
            DetectionResult errorResult = new DetectionResult();
            errorResult.addIssue("Imagem inválida ou vazia");
            return new Future<>(errorResult);
        }
        
        try {
            return coordinator.initiateAnalysis(image);
        } catch (Exception e) {
            DetectionResult errorResult = new DetectionResult();
            errorResult.addIssue("Erro durante análise: " + e.getMessage());
            return new Future<>(errorResult);
        }
    }
    
    @Override
    public IFuture<DetectionStats> getDetectionStats() {
        DetectionStats stats = new DetectionStats();
        stats.setTotalAnalyses(0);
        stats.setAiDetections(0);
        stats.setRealDetections(0);
        stats.setUncertainDetections(0);
        return new Future<>(stats);
    }
    
    @Override
    public IFuture<Boolean> isServiceReady() {
        return new Future<>(coordinator != null && coordinator.isReady());
    }
}