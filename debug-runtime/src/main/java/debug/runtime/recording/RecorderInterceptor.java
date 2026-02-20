package debug.runtime.recording;

import debug.runtime.scheduler.LogicalScheduler;
import debug.runtime.scheduler.SchedulerMode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * WebFlux {@link WebFilter} that initializes {@link RecordingContext} for each incoming request,
 * binds it to the current thread, and records request lifecycle events.
 */
@Component
public class RecorderInterceptor implements WebFilter {

    public static final String TRACE_ID_HEADER = "X-Trace-Id";
    public static final String SPAN_ID_HEADER = "X-Span-Id";

    private static final Logger log = LoggerFactory.getLogger(RecorderInterceptor.class);

    private final Recorder recorder;
    private final LogicalScheduler logicalScheduler;

    public RecorderInterceptor(Recorder recorder, LogicalScheduler logicalScheduler) {
        this.recorder = recorder;
        this.logicalScheduler = logicalScheduler;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        HttpHeaders headers = request.getHeaders();

        String incomingTraceId = headers.getFirst(TRACE_ID_HEADER);
        String traceId = (incomingTraceId == null || incomingTraceId.isBlank())
                ? UUID.randomUUID().toString()
                : incomingTraceId;

        String incomingSpanId = headers.getFirst(SPAN_ID_HEADER);
        String spanId = (incomingSpanId == null || incomingSpanId.isBlank())
                ? UUID.randomUUID().toString()
                : incomingSpanId;

        // Enrich headers with propagated IDs so downstream services can reuse them.
        ServerHttpRequest mutatedRequest = request.mutate()
                .header(TRACE_ID_HEADER, traceId)
                .header(SPAN_ID_HEADER, spanId)
                .build();

        RecordingContext context =
                new RecordingContext(traceId, spanId, SchedulerMode.LIVE, logicalScheduler);

        Map<String, String> startTags = new HashMap<>();
        startTags.put("path", request.getURI().getPath());
        startTags.put("method", request.getMethod().name());

        // Bind context and record request start.
        RecordingContext.set(context);
        recorder.recordEvent(Recorder.EventType.REQUEST_RECEIVED,
                request.getURI().toString().getBytes(StandardCharsets.UTF_8),
                startTags);

        return chain.filter(exchange.mutate().request(mutatedRequest).build())
                .doOnSuccess(v -> recordCompletion(null))
                .doOnError(this::recordCompletion)
                .doFinally(signalType -> {
                    // Clear thread-local context at the end of the request lifecycle.
                    RecordingContext.clear();
                });
    }

    private void recordCompletion(Throwable error) {
        RecordingContext ctx = RecordingContext.get();
        if (ctx == null) {
            return;
        }
        Map<String, String> tags = new HashMap<>();
        if (error != null) {
            tags.put("status", "ERROR");
            tags.put("exception", error.getClass().getSimpleName());
            tags.put("message", error.getMessage() == null ? "" : error.getMessage());
        } else {
            tags.put("status", "OK");
        }
        try {
            recorder.recordEvent(
                    Recorder.EventType.REQUEST_COMPLETED,
                    (error == null ? "OK" : "ERROR").getBytes(StandardCharsets.UTF_8),
                    tags
            );
        } catch (Exception ex) {
            log.warn("Failed to record request completion event for traceId={}",
                    ctx.getTraceId(), ex);
        }
    }
}

