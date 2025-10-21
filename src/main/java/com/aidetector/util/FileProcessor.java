package com.aidetector.util;

import com.aidetector.model.ImageData;

import java.io.*;
import java.util.Base64;

public class FileProcessor {
    
    public static ImageData createImageFromBase64(String filename, String base64Data) {
        try {
            // Remover cabeçalho data URL se presente
            String imageData = base64Data;
            if (base64Data.contains(",")) {
                imageData = base64Data.split(",")[1];
            }
            
            byte[] data = Base64.getDecoder().decode(imageData);
            return new ImageData(filename, data);
            
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Dados Base64 inválidos: " + e.getMessage());
        }
    }
    
    public static String imageToBase64(ImageData imageData) {
        byte[] data = imageData.getData();
        return Base64.getEncoder().encodeToString(data);
    }
    
    public static ImageData createImageFromFile(File file) throws IOException {
        try (FileInputStream fis = new FileInputStream(file);
             ByteArrayOutputStream bos = new ByteArrayOutputStream()) {
            
            byte[] buffer = new byte[1024];
            int bytesRead;
            while ((bytesRead = fis.read(buffer)) != -1) {
                bos.write(buffer, 0, bytesRead);
            }
            
            return new ImageData(file.getName(), bos.toByteArray());
        }
    }
    
    public static void saveImageToFile(ImageData imageData, File outputFile) throws IOException {
        try (FileOutputStream fos = new FileOutputStream(outputFile)) {
            fos.write(imageData.getData());
        }
    }
    
    public static boolean isValidImageFile(File file) {
        if (!file.exists() || !file.isFile()) {
            return false;
        }
        
        String filename = file.getName().toLowerCase();
        return filename.endsWith(".jpg") || filename.endsWith(".jpeg") ||
               filename.endsWith(".png") || filename.endsWith(".webp") ||
               filename.endsWith(".bmp") || filename.endsWith(".tiff");
    }
}