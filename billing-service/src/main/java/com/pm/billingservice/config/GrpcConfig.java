package com.pm.billingservice.config;

import io.grpc.protobuf.services.ProtoReflectionService;
import net.devh.boot.grpc.server.serverfactory.GrpcServerConfigurer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration class for gRPC server settings
 * Enables server reflection so that clients (like IntelliJ HTTP Client)
 * can discover services without needing the .proto files
 */
@Configuration
public class GrpcConfig {

    /**
     * Registers gRPC server reflection service
     * This allows clients to query the server for available services and methods
     */
    @Bean
    public GrpcServerConfigurer grpcServerConfigurer() {
        return serverBuilder -> serverBuilder.addService(ProtoReflectionService.newInstance());
    }
}

