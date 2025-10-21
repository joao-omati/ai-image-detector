package com.aidetector.util;

public class Constants {
    
    // Configurações da aplicação
    public static final String APP_NAME = "AI Image Detector";
    public static final String APP_VERSION = "1.0.0";
    public static final int MAX_FILE_SIZE = 50 * 1024 * 1024; // 50MB
    public static final int WEB_PORT = 8080;
    
    // Tipos de analisadores
    public static final String ANALYZER_METADATA = "METADATA";
    public static final String ANALYZER_ARTIFACT = "ARTIFACT";
    public static final String ANALYZER_CONSISTENCY = "CONSISTENCY";
    public static final String ANALYZER_FORENSIC = "FORENSIC";
    
    // Limiares de confiança
    public static final double HIGH_CONFIDENCE_THRESHOLD = 0.7;
    public static final double MEDIUM_CONFIDENCE_THRESHOLD = 0.5;
    public static final double LOW_CONFIDENCE_THRESHOLD = 0.3;
    
    // Vereditos
    public static final String VERDICT_HIGHLY_LIKELY_AI = "HIGHLY_LIKELY_AI";
    public static final String VERDICT_LIKELY_AI = "LIKELY_AI";
    public static final String VERDICT_UNCERTAIN = "UNCERTAIN";
    public static final String VERDICT_LIKELY_REAL = "LIKELY_REAL";
    public static final String VERDICT_HIGHLY_LIKELY_REAL = "HIGHLY_LIKELY_REAL";
    public static final String VERDICT_INCONCLUSIVE = "INCONCLUSIVE";
    
    // Formatos de imagem suportados
    public static final String[] SUPPORTED_FORMATS = {
        "jpg", "jpeg", "png", "webp", "bmp", "tiff"
    };
    
    // Padrões de metadados para IA
    public static final String[] AI_SOFTWARE_INDICATORS = {
        "dall-e", "midjourney", "stable diffusion", "dreamstudio", 
        "firefly", "generative", "ai", "neural", "gan"
    };
    
    public static final String[] AI_METADATA_FIELDS = {
        "software", "generator", "model", "prompt", "negative_prompt",
        "parameters", "version", "comment"
    };
    
    // Mensagens de erro
    public static final String ERROR_INVALID_IMAGE = "Imagem inválida ou corrompida";
    public static final String ERROR_UNSUPPORTED_FORMAT = "Formato de imagem não suportado";
    public static final String ERROR_FILE_TOO_LARGE = "Arquivo muito grande";
    public static final String ERROR_ANALYSIS_FAILED = "Falha na análise da imagem";
    
    private Constants() {
        // Classe de constantes, não instanciável
    }
}