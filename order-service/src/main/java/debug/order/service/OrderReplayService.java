package debug.order.service;

import debug.platform.v1.DemoRequest;
import debug.platform.v1.DemoResponse;
import debug.platform.v1.DemoServiceGrpc;
import io.grpc.stub.StreamObserver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Demo gRPC service: Implements DemoService.HandleDemo and delegates to inventory-service's DemoService.
 */
@Service
public class OrderReplayService extends DemoServiceGrpc.DemoServiceImplBase {

    private static final Logger log = LoggerFactory.getLogger(OrderReplayService.class);

    private final DemoServiceGrpc.DemoServiceBlockingStub inventoryDemoStub;

    public OrderReplayService(DemoServiceGrpc.DemoServiceBlockingStub inventoryDemoStub) {
        this.inventoryDemoStub = inventoryDemoStub;
    }

    @Override
    public void handleDemo(DemoRequest request, StreamObserver<DemoResponse> responseObserver) {
        // Call inventory-service via gRPC as part of the demo chain.
        DemoRequest inventoryRequest = DemoRequest.newBuilder()
                .setMessage("from-order:" + request.getMessage())
                .build();
        DemoResponse inventoryResponse = inventoryDemoStub.handleDemo(inventoryRequest);

        String result = "order-service received: " + request.getMessage()
                + "; inventory says: " + inventoryResponse.getResult();

        DemoResponse response = DemoResponse.newBuilder()
                .setResult(result)
                .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }
}


