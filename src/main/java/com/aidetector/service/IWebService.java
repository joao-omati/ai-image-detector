package com.aidetector.service;

import jadex.bridge.service.annotation.Security;
import jadex.commons.future.IFuture;

@Service
@Security(Security.UNRESTRICTED)
public interface IWebService {
    
    IFuture<Boolean> isWebServerRunning();
}