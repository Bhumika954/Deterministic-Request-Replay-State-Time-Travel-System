package debug.inventory.service;

import debug.platform.v1.DemoRequest;
import debug.platform.v1.DemoResponse;
import debug.platform.v1.DemoServiceGrpc;
import debug.runtime.scheduler.LogicalExecutor;
import io.grpc.stub.StreamObserver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

/**
 * Inventory-service implementation of DemoService.HandleDemo that executes
 * exactly one async task via {@link LogicalExecutor} before replying.
 */
@Service
public class InventoryReplayService extends DemoServiceGrpc.DemoServiceImplBase {

    private static final Logger log = LoggerFactory.getLogger(InventoryReplayService.class);

    private final LogicalExecutor logicalExecutor;

    public InventoryReplayService(LogicalExecutor logicalExecutor) {
        this.logicalExecutor = logicalExecutor;
    }

    @Override
    public void handleDemo(DemoRequest request, StreamObserver<DemoResponse> responseObserver) {
        try {
            // Submit exactly one async task and wait for completion.
            CompletableFuture<Void> future = logicalExecutor.submit(() -> {
                log.info("Inventory async task executed for message={}", request.getMessage());
                return null;
            });
            future.get(5, TimeUnit.SECONDS);

            DemoResponse response = DemoResponse.newBuilder()
                    .setResult("inventory async task completed")
                    .build();
            responseObserver.onNext(response);
            responseObserver.onCompleted();
        } catch (Exception e) {
            log.error("Inventory async task failed", e);
            responseObserver.onError(io.grpc.Status.INTERNAL
                    .withDescription("Inventory async task failed")
                    .withCause(e)
                    .asRuntimeException());
        }
    }
}


