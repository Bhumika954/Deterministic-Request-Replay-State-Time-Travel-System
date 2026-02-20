package debug.inventory.config;

import debug.inventory.grpc.RecordingServerInterceptor;
import debug.platform.v1.DemoServiceGrpc;
import io.grpc.Server;
import io.grpc.ServerInterceptors;
import io.grpc.netty.shaded.io.grpc.netty.NettyServerBuilder;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.IOException;

@Configuration
public class GrpcConfig {

    @Bean
    public Server grpcServer(
            @Value("${grpc.server.port:9092}") int port,
            RecordingServerInterceptor serverInterceptor,
            DemoServiceGrpc.DemoServiceImplBase demoService) throws IOException {

        Server server = NettyServerBuilder.forPort(port)
                .addService(ServerInterceptors.intercept(demoService, serverInterceptor))
                .build()
                .start();
        return server;
    }

    @Bean
    public DisposableBean grpcServerShutdownHook(Server server) {
        return server::shutdownNow;
    }
}


