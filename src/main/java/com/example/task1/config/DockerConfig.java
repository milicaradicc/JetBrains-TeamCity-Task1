package com.example.task1.config;

import com.github.dockerjava.core.DefaultDockerClientConfig;
import com.github.dockerjava.core.DockerClientImpl;
import com.github.dockerjava.httpclient5.ApacheDockerHttpClient;
import com.github.dockerjava.api.DockerClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.net.URI;
import java.time.Duration;

@Configuration
public class DockerConfig {

    @Value("${executor.type:local}")
    private String executorType;

    @Value("${docker.host.remote:tcp://13.51.109.255:2375}")
    private String remoteHost;

    @Bean
    public DockerClient dockerClient() {
        System.out.println(">>> executor.type = " + executorType);
        System.out.println(">>> remoteHost = " + remoteHost);
        DefaultDockerClientConfig config;

        if (executorType.equals("ec2")) {
            config = DefaultDockerClientConfig.createDefaultConfigBuilder()
                    .withDockerHost(remoteHost)
                    .build();
        } else {
            config = DefaultDockerClientConfig.createDefaultConfigBuilder()
                    .build();
        }

        ApacheDockerHttpClient httpClient = new ApacheDockerHttpClient.Builder()
                .dockerHost(config.getDockerHost())
                .sslConfig(config.getSSLConfig())
                .maxConnections(100)
                .connectionTimeout(Duration.ofSeconds(30))
                .responseTimeout(Duration.ofSeconds(60))
                .build();

        return DockerClientImpl.getInstance(config, httpClient);
    }
}