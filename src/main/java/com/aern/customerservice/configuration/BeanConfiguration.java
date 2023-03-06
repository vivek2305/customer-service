package com.aern.customerservice.configuration;

import com.amazonaws.auth.AWSStaticCredentialsProvider;
import com.amazonaws.auth.BasicAWSCredentials;
import com.amazonaws.services.sns.AmazonSNSClient;
import com.amazonaws.services.sns.AmazonSNSClientBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.retry.support.RetryTemplate;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwtEncodingException;
import org.springframework.web.client.RestTemplate;

@Configuration
public class BeanConfiguration {

    @Autowired
    private SNSProperties snsProperties;

    @Bean
    public AmazonSNSClient amazonSNSClient() {
        BasicAWSCredentials credentials =
                new BasicAWSCredentials(snsProperties.getAwsAccessKeyId(),snsProperties.getAwsSecretKey());
        return (AmazonSNSClient) AmazonSNSClientBuilder.standard().withRegion(snsProperties.getAwsRegion())
                .withCredentials(new AWSStaticCredentialsProvider(credentials)).build();
    }

    @Bean
    public RestTemplate restTemplate(){
        return new RestTemplate();
    }

    @Bean
    public RetryTemplate retryTemplate() {return new RetryTemplate();}
}
