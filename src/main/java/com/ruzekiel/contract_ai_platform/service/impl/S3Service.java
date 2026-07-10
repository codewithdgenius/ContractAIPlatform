package com.ruzekiel.contract_ai_platform.service.impl;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.sts.StsClient;
import software.amazon.awssdk.services.sts.model.GetCallerIdentityRequest;

import java.io.IOException;
import java.util.UUID;

@Service
public class S3Service {

    private final S3Client s3Client;
    private final String bucket;
    private final String accountId;

    public S3Service(
            @Value("${aws.access-key}") String accessKey,
            @Value("${aws.secret-key}") String secretKey,
            @Value("${aws.s3.region}") String region,
            @Value("${aws.s3.bucket}") String bucket) {
        this.bucket = bucket;
        StaticCredentialsProvider credentials = StaticCredentialsProvider.create(
                AwsBasicCredentials.create(accessKey, secretKey));
        this.s3Client = S3Client.builder()
                .region(Region.of(region))
                .credentialsProvider(credentials)
                .build();
        this.accountId = StsClient.builder()
                .region(Region.of(region))
                .credentialsProvider(credentials)
                .build()
                .getCallerIdentity(GetCallerIdentityRequest.builder().build())
                .account();
    }

    public String uploadFile(MultipartFile file) throws IOException {
        String key = "documents/" + UUID.randomUUID() + "_" + file.getOriginalFilename();
        s3Client.putObject(
                PutObjectRequest.builder().bucket(bucket).key(key)
                        .contentType(file.getContentType())
                        .expectedBucketOwner(accountId)
                        .build(),
                software.amazon.awssdk.core.sync.RequestBody.fromBytes(file.getBytes()));
        return "https://" + bucket + ".s3.amazonaws.com/" + key;
    }

    public void deleteFile(String s3Url) {
        int idx = s3Url.indexOf("documents/");
        if (idx == -1) throw new IllegalArgumentException("Invalid S3 URL: " + s3Url);
        String key = s3Url.substring(idx);
        try {
            s3Client.deleteObject(DeleteObjectRequest.builder()
                    .bucket(bucket).key(key)
                    .expectedBucketOwner(accountId)
                    .build());
        } catch (software.amazon.awssdk.services.s3.model.S3Exception |
                 software.amazon.awssdk.core.exception.SdkClientException ex) {
            throw new RuntimeException("Failed to delete file from S3: " + ex.getMessage(), ex);
        }
    }
}
