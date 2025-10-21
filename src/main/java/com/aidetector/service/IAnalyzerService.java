package com.aidetector.service;

import jadex.commons.future.IFuture;
import com.aidetector.model.*;

public interface IAnalyzerService {
    
    IFuture<AnalysisResult> analyze(ImageData image);
    
    String getAnalyzerType();
    
    double getConfidenceThreshold();
}