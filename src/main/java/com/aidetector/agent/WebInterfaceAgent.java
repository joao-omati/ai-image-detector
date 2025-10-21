package com.aidetector.agent;

import jadex.bridge.service.annotation.Service;
import jadex.bridge.service.annotation.ServiceComponent;
import jadex.bridge.IInternalAccess;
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

import com.aidetector.service.IWebService;
import com.aidetector.service.IDetectionService;
import com.aidetector.model.*;

import static spark.Spark.*;
import spark.Request;
import spark.Response;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.Base64;

@Agent
@ProvidedServices(@ProvidedService(
    type = IWebService.class, 
    implementation = @Implementation(WebInterfaceAgent.class)
))
@RequiredServices({
    @RequiredService(name = "detector", type = IDetectionService.class)
})
public class WebInterfaceAgent implements IWebService {
    
    @Agent
    protected IInternalAccess agent;
    
    @ServiceComponent
    protected IDetectionService detector;
    
    private ObjectMapper mapper;
    private boolean webServerStarted;
    
    @AgentCreated
    public void setup() {
        System.out.println("🌐 WebInterfaceAgent iniciado");
        this.mapper = new ObjectMapper();
        this.webServerStarted = false;
        startWebServer();
    }
    
    @AgentKilled
    public void shutdown() {
        if (webServerStarted) {
            stop();
            System.out.println("🛑 Servidor web parado");
        }
    }
    
    private void startWebServer() {
        try {
            port(8080);
            
            // Configurar CORS
            before((request, response) -> {
                response.header("Access-Control-Allow-Origin", "*");
                response.header("Access-Control-Allow-Methods", "GET,POST,PUT,DELETE,OPTIONS");
                response.header("Access-Control-Allow-Headers", "Content-Type,Authorization,X-Requested-With,Content-Length,Accept,Origin,");
            });
            
            // Rota de saúde
            get("/health", (req, res) -> {
                res.type("application/json");
                return "{\"status\": \"online\", \"agent\": \"WebInterfaceAgent\"}";
            });
            
            // Rota de análise de imagem
            post("/analyze", (req, res) -> {
                try {
                    res.type("application/json");
                    
                    String body = req.body();
                    ImageUploadRequest uploadRequest = mapper.readValue(body, ImageUploadRequest.class);
                    
                    if (uploadRequest.getImageData() == null || uploadRequest.getImageData().isEmpty()) {
                        return "{\"error\": \"Dados da imagem não fornecidos\"}";
                    }
                    
                    // Decodificar imagem base64
                    byte[] imageData = Base64.getDecoder().decode(uploadRequest.getImageData());
                    ImageData image = new ImageData(uploadRequest.getFilename(), imageData);
                    
                    // Realizar análise
                    DetectionResult result = detector.analyzeImage(image).get();
                    
                    return mapper.writeValueAsString(result);
                    
                } catch (Exception e) {
                    res.status(500);
                    return "{\"error\": \"Erro interno: " + e.getMessage() + "\"}";
                }
            });
            
            // Rota de estatísticas
            get("/stats", (req, res) -> {
                try {
                    res.type("application/json");
                    DetectionStats stats = detector.getDetectionStats().get();
                    return mapper.writeValueAsString(stats);
                } catch (Exception e) {
                    res.status(500);
                    return "{\"error\": \"Erro ao obter estatísticas: " + e.getMessage() + "\"}";
                }
            });
            
            // Rota de status do serviço
            get("/status", (req, res) -> {
                res.type("application/json");
                try {
                    boolean ready = detector.isServiceReady().get();
                    return "{\"ready\": " + ready + "}";
                } catch (Exception e) {
                    return "{\"ready\": false, \"error\": \"" + e.getMessage() + "\"}";
                }
            });
            
            webServerStarted = true;
            System.out.println("✅ Servidor web iniciado na porta 8080");
            
        } catch (Exception e) {
            System.err.println("❌ Erro ao iniciar servidor web: " + e.getMessage());
        }
    }
    
    @Override
    public IFuture<Boolean> isWebServerRunning() {
        return new Future<>(webServerStarted);
    }
    
    // Classe interna para requisições de upload
    public static class ImageUploadRequest {
        private String filename;
        private String imageData;
        
        public String getFilename() { return filename; }
        public void setFilename(String filename) { this.filename = filename; }
        
        public String getImageData() { return imageData; }
        public void setImageData(String imageData) { this.imageData = imageData; }
    }
}