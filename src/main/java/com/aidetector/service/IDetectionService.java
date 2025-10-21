package com.aidetector.service;

import jadex.bridge.service.annotation.Security;
import jadex.commons.future.IFuture;
import com.aidetector.model.*;

@Service
@Security(Security.UNRESTRICTED)
public interface IDetectionService {
    
    IFuture<DetectionResult> analyzeImage(ImageData image);
    
    IFuture<DetectionStats> getDetectionStats();
    
    IFuture<Boolean> isServiceReady();
}