package com.phs.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import com.amazonaws.auth.AWSStaticCredentialsProvider;
import com.amazonaws.auth.BasicAWSCredentials;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;

@Configuration
public class S3BucketConfig {
    private static final Logger LOGGER = LoggerFactory.getLogger(S3BucketConfig.class);

    @Value("${accessKey}")
    private String accessKey;

    @Value("${secretKey}")
    private String secretKey;

    @Value("${region}")
    private String region;

    @Bean
    public AmazonS3 amazonS3Client() {
        try {
            BasicAWSCredentials awsCredentials = new BasicAWSCredentials(accessKey,secretKey);
            return AmazonS3ClientBuilder
                    .standard()
                    .withCredentials(new AWSStaticCredentialsProvider(awsCredentials))
                    .withRegion(region)
                    .build();
        } catch (Exception exception) {
            LOGGER.error("Error creating AmazonS3 client: {}", exception.getMessage());
            throw exception;
        }
    }
}
