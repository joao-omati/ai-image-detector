package com.aidetector.util;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import javax.imageio.ImageIO;

public class ImageUtils {
    
    public static BufferedImage bytesToImage(byte[] imageData) throws IOException {
        try (ByteArrayInputStream bis = new ByteArrayInputStream(imageData)) {
            return ImageIO.read(bis);
        }
    }
    
    public static boolean isValidImage(byte[] imageData) {
        try {
            BufferedImage image = bytesToImage(imageData);
            return image != null;
        } catch (IOException e) {
            return false;
        }
    }
    
    public static String getImageInfo(byte[] imageData) {
        try {
            BufferedImage image = bytesToImage(imageData);
            if (image != null) {
                return String.format("Dimensions: %dx%d, Type: %d", 
                    image.getWidth(), image.getHeight(), image.getType());
            }
        } catch (IOException e) {
            // Ignore errors
        }
        return "Unknown";
    }
    
    public static String formatFileSize(long bytes) {
        if (bytes < 1024) return bytes + " B";
        if (bytes < 1024 * 1024) return String.format("%.1f KB", bytes / 1024.0);
        if (bytes < 1024 * 1024 * 1024) return String.format("%.1f MB", bytes / (1024.0 * 1024.0));
        return String.format("%.1f GB", bytes / (1024.0 * 1024.0 * 1024.0));
    }
    
    public static boolean isSupportedFormat(String format) {
        if (format == null) return false;
        String lowerFormat = format.toLowerCase();
        return lowerFormat.equals("jpg") || lowerFormat.equals("jpeg") || 
               lowerFormat.equals("png") || lowerFormat.equals("webp") ||
               lowerFormat.equals("bmp") || lowerFormat.equals("tiff");
    }
}