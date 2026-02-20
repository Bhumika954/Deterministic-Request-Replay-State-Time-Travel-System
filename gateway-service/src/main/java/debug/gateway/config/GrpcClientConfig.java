package debug.gateway.config;

import debug.gateway.grpc.RecordingClientInterceptor;
import debug.platform.v1.DemoServiceGrpc;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GrpcClientConfig {

    @Bean
    public ManagedChannel orderServiceChannel(
            @Value("${order.service.host:localhost}") String host,
            @Value("${order.service.grpc-port:9091}") int port,
            RecordingClientInterceptor clientInterceptor) {
        return ManagedChannelBuilder.forAddress(host, port)
                .usePlaintext()
                .intercept(clientInterceptor)
                .build();
    }

    @Bean
    public DemoServiceGrpc.DemoServiceBlockingStub orderServiceDemoStub(ManagedChannel orderServiceChannel) {
        return DemoServiceGrpc.newBlockingStub(orderServiceChannel);
    }
}


