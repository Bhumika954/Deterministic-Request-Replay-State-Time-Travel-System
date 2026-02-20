package debug.order.config;

import debug.order.grpc.RecordingClientInterceptor;
import debug.order.grpc.RecordingServerInterceptor;
import debug.platform.v1.DemoServiceGrpc;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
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
    public ManagedChannel inventoryServiceChannel(
            @Value("${inventory.service.host:localhost}") String host,
            @Value("${inventory.service.grpc-port:9092}") int port,
            RecordingClientInterceptor clientInterceptor) {
        return ManagedChannelBuilder.forAddress(host, port)
                .usePlaintext()
                .intercept(clientInterceptor)
                .build();
    }

    @Bean
    public DemoServiceGrpc.DemoServiceBlockingStub inventoryDemoStub(ManagedChannel inventoryServiceChannel) {
        return DemoServiceGrpc.newBlockingStub(inventoryServiceChannel);
    }

    @Bean
    public Server grpcServer(
            @Value("${grpc.server.port:9091}") int port,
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


