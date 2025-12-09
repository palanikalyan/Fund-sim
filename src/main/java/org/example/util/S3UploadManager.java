package org.example.util;

import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectResponse;
import software.amazon.awssdk.core.sync.RequestBody;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class S3UploadManager {
    private static final String BUCKET_NAME = "fund-sim-outbox-palanikalyan-2025";
    private static final String REGION = "us-east-2";
    private static final String FOLDER_PREFIX = "outbox";
    
    private S3Client s3Client;
    
    public S3UploadManager() {
        this.s3Client = S3Client.builder()
                .region(software.amazon.awssdk.regions.Region.of(REGION))
                .build();
    }
    
    /**
     * Upload NAV data file to S3
     * @param filePath Path to the file to upload
     * @param fileName Name of the file in S3
     * @return true if successful, false otherwise
     */
    public boolean uploadFile(String filePath, String fileName) {
        try {
            String key = FOLDER_PREFIX + "/" + fileName;
            Path path = Path.of(filePath);
            
            if (!Files.exists(path)) {
                System.err.println("File not found: " + filePath);
                return false;
            }
            
            PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                    .bucket(BUCKET_NAME)
                    .key(key)
                    .contentType("application/json")
                    .build();
            
            PutObjectResponse response = s3Client.putObject(putObjectRequest,
                    RequestBody.fromFile(path));
            
            System.out.println("✓ File uploaded to S3: s3://" + BUCKET_NAME + "/" + key);
            System.out.println("  ETag: " + response.eTag());
            System.out.println("  Upload Time: " + LocalDateTime.now());
            
            return true;
        } catch (Exception e) {
            System.err.println("Error uploading file to S3: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Upload NAV data with timestamp
     * @param filePath Path to the file
     * @return true if successful
     */
    public boolean uploadNAVData(String filePath) {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"));
        String fileName = "nav-data-" + timestamp + ".json";
        return uploadFile(filePath, fileName);
    }
    
    /**
     * Upload order file
     * @param filePath Path to the file
     * @param orderNumber Order number for naming
     * @return true if successful
     */
    public boolean uploadOrderFile(String filePath, String orderNumber) {
        String fileName = "OrderFile" + orderNumber + ".txt";
        return uploadFile(filePath, fileName);
    }
    
    public void close() {
        if (s3Client != null) {
            s3Client.close();
        }
    }
}
