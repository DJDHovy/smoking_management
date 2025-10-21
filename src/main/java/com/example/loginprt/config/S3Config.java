package com.example.loginprt.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3Configuration;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import java.net.URI;


@Configuration
@ConditionalOnProperty(prefix = "app.s3", name = "enabled", havingValue = "true")

public class S3Config {

    @Value("${s3.endpoint}") private String endpoint;      // ex) http://minio:9000
    @Value("${s3.region}")   private String region;        // ex) ap-northeast-2 (임의값 OK)
    @Value("${S3_ACCESS_KEY}") private String accessKey;   // k8s Secret 주입
    @Value("${S3_SECRET_KEY}") private String secretKey;   // k8s Secret 주입

    @Bean
    public S3Client s3Client() {
        return S3Client.builder()
                .endpointOverride(URI.create(endpoint))
                .credentialsProvider(StaticCredentialsProvider.create(
                        AwsBasicCredentials.create(accessKey, secretKey)
                ))
                .region(Region.of(region))
                .serviceConfiguration(
                        S3Configuration.builder()
                                .pathStyleAccessEnabled(true) // MinIO 필수
                                .build()
                )
                .build();
    }

    @Bean
    public S3Presigner s3Presigner() {
        return S3Presigner.builder()
                .endpointOverride(URI.create(endpoint))
                .credentialsProvider(StaticCredentialsProvider.create(
                        AwsBasicCredentials.create(accessKey, secretKey)
                ))
                .region(Region.of(region))
                .build();
    }
}
