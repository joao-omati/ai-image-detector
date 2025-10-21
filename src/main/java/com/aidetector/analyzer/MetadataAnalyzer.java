package com.aidetector.analyzer;

import jadex.commons.future.IFuture;
import jadex.commons.future.Future;
import com.aidetector.service.IAnalyzerService;
import com.aidetector.model.*;

import java.util.*;

public class MetadataAnalyzer implements IAnalyzerService {
    
    private static final Set<String> AI_SOFTWARE_INDICATORS = Set.of(
        "dall-e", "midjourney", "stable diffusion", "dreamstudio", 
        "firefly", "generative", "ai", "neural", "gan"
    );
    
    private static final Set<String> AI_METADATA_FIELDS = Set.of(
        "software", "generator", "model", "prompt", "negative_prompt",
        "parameters", "version", "comment"
    );
    
    @Override
    public IFuture<AnalysisResult> analyze(ImageData image) {
        AnalysisResult result = new AnalysisResult(getAnalyzerType());
        long startTime = System.currentTimeMillis();
        
        try {
            System.out.println("🔍 MetadataAnalyzer analisando: " + image.getFilename());
            
            // Verificar formato suportado
            if (!isSupportedFormat(image.getFormat())) {
                result.addIssue("Formato de imagem não suportado para análise de metadados: " + image.getFormat());
                return new Future<>(result);
            }
            
            // Análise básica de metadados
            analyzeBasicMetadata(image, result);
            
            // Verificar padrões de IA em metadados
            analyzeAIPatterns(image, result);
            
            // Verificar consistência de metadados
            analyzeMetadataConsistency(image, result);
            
        } catch (Exception e) {
            result.addIssue("Erro na análise de metadados: " + e.getMessage());
        } finally {
            result.setProcessingTime(System.currentTimeMillis() - startTime);
        }
        
        return new Future<>(result);
    }
    
    private boolean isSupportedFormat(String format) {
        return Set.of("jpg", "jpeg", "png", "webp", "tiff").contains(format.toLowerCase());
    }
    
    private void analyzeBasicMetadata(ImageData image, AnalysisResult result) {
        // Verificar tamanho da imagem
        if (image.getSize() < 1024) {
            result.addEvidence("Imagem muito pequena (possível thumbnail ou preview)", 0.3);
        }
        
        if (image.getSize() > 50 * 1024 * 1024) {
            result.addEvidence("Imagem muito grande (atípico para fotos comuns)", 0.2);
        }
        
        // Verificar formato
        if ("webp".equalsIgnoreCase(image.getFormat())) {
            result.addEvidence("Formato WebP (comum em imagens web, mas também em IA)", 0.4);
        }
    }
    
    private void analyzeAIPatterns(ImageData image, AnalysisResult result) {
        Map<String, String> metadata = image.getUserMetadata();
        
        for (Map.Entry<String, String> entry : metadata.entrySet()) {
            String key = entry.getKey().toLowerCase();
            String value = entry.getValue().toLowerCase();
            
            // Verificar campos específicos de IA
            if (AI_METADATA_FIELDS.stream().anyMatch(key::contains)) {
                result.addEvidence(
                    "Campo de metadado suspeito encontrado: " + key,
                    0.7
                );
            }
            
            // Verificar indicadores de software de IA
            for (String indicator : AI_SOFTWARE_INDICATORS) {
                if (value.contains(indicator)) {
                    result.addEvidence(
                        "Metadado contém indicador de IA: " + key + "=" + value,
                        0.8
                    );
                    break;
                }
            }
            
            // Verificar padrões de prompt
            if (containsAIPromptPatterns(value)) {
                result.addEvidence(
                    "Padrão de prompt de IA detectado em metadados",
                    0.6
                );
            }
        }
        
        // Verificar ausência de metadados importantes
        if (metadata.isEmpty()) {
            result.addEvidence("Metadados ausentes ou removidos (comum em imagens IA)", 0.5);
        }
    }
    
    private boolean containsAIPromptPatterns(String text) {
        String[] promptPatterns = {
            "a photo of", "digital art", "trending on", "artstation",
            "unreal engine", "octane render", "high quality"
        };
        
        return Arrays.stream(promptPatterns)
            .anyMatch(pattern -> text.toLowerCase().contains(pattern));
    }
    
    private void analyzeMetadataConsistency(ImageData image, AnalysisResult result) {
        Map<String, String> metadata = image.getUserMetadata();
        
        // Verificar timestamps inconsistentes
        if (metadata.containsKey("creation_time") && metadata.containsKey("modification_time")) {
            String creation = metadata.get("creation_time");
            String modification = metadata.get("modification_time");
            
            if (creation.equals(modification)) {
                result.addEvidence("Timestamps de criação e modificação idênticos", 0.4);
            }
        }
        
        // Verificar dados de câmera ausentes
        String[] cameraFields = {"make", "model", "exposure", "aperture", "focal_length"};
        long cameraFieldsPresent = Arrays.stream(cameraFields)
            .filter(metadata::containsKey)
            .count();
            
        if (cameraFieldsPresent == 0) {
            result.addEvidence("Metadados de câmera ausentes", 0.5);
        }
    }
    
    @Override
    public String getAnalyzerType() {
        return "METADATA";
    }
    
    @Override
    public double getConfidenceThreshold() {
        return 0.5;
    }
}