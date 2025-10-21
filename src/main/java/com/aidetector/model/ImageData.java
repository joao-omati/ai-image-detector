package com.aidetector.model;

import java.io.*;
import java.util.*;

public class ImageData {
    private String filename;
    private byte[] data;
    private String format;
    private long size;
    private Map<String, String> userMetadata;
    private String tempPath;
    
    public ImageData(String filename, byte[] data) {
        this.filename = filename;
        this.data = data;
        this.size = data.length;
        this.format = extractFormat(filename);
        this.userMetadata = new HashMap<>();
        initializeSampleMetadata();
    }
    
    private String extractFormat(String filename) {
        if (filename == null) return "unknown";
        int dotIndex = filename.lastIndexOf('.');
        return dotIndex > 0 ? filename.substring(dotIndex + 1).toLowerCase() : "unknown";
    }
    
    private void initializeSampleMetadata() {
        // Metadados de exemplo para demonstração
        this.userMetadata.put("filename", this.filename);
        this.userMetadata.put("size", String.valueOf(this.size));
        this.userMetadata.put("format", this.format);
        this.userMetadata.put("analysis_timestamp", String.valueOf(System.currentTimeMillis()));
    }
    
    public String getFilename() { return filename; }
    public byte[] getData() { return data; }
    public String getFormat() { return format; }
    public long getSize() { return size; }
    public Map<String, String> getUserMetadata() { return Collections.unmodifiableMap(userMetadata); }
    
    public void addMetadata(String key, String value) {
        this.userMetadata.put(key, value);
    }
    
    public InputStream getInputStream() {
        return new ByteArrayInputStream(data);
    }
    
    public String getTempPath() throws IOException {
        if (tempPath == null) {
            File tempFile = File.createTempFile("img_", "." + format);
            try (FileOutputStream fos = new FileOutputStream(tempFile)) {
                fos.write(data);
            }
            tempPath = tempFile.getAbsolutePath();
        }
        return tempPath;
    }
    
    public void cleanup() {
        if (tempPath != null) {
            new File(tempPath).delete();
            tempPath = null;
        }
    }
    
    @Override
    public String toString() {
        return String.format("ImageData{filename='%s', format='%s', size=%d}", 
            filename, format, size);
    }
}