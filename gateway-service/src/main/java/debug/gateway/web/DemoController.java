package debug.gateway.web;

import debug.platform.v1.DemoRequest;
import debug.platform.v1.DemoResponse;
import debug.platform.v1.DemoServiceGrpc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
public class DemoController {

    private final DemoServiceGrpc.DemoServiceBlockingStub orderDemoStub;

    public DemoController(DemoServiceGrpc.DemoServiceBlockingStub orderDemoStub) {
        this.orderDemoStub = orderDemoStub;
    }

    @GetMapping("/demo")
    public Mono<String> demo() {
        DemoRequest request = DemoRequest.newBuilder()
                .setMessage("demo-request")
                .build();
        DemoResponse response = orderDemoStub.handleDemo(request);
        return Mono.just(response.getResult());
    }
}


