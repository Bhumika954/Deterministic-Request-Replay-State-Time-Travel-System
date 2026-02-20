package debug.gateway.grpc;

import debug.runtime.recording.Recorder;
import debug.runtime.recording.RecordingContext;
import debug.runtime.scheduler.LogicalScheduler;
import debug.runtime.scheduler.SchedulerMode;
import io.grpc.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Server-side interceptor that binds a {@link RecordingContext} for each gRPC call
 * and records RPC receive / complete events.
 */
@Component
public class RecordingServerInterceptor implements ServerInterceptor {

    private static final Logger log = LoggerFactory.getLogger(RecordingServerInterceptor.class);

    private static final Metadata.Key<String> TRACE_ID_KEY =
            Metadata.Key.of("trace-id", Metadata.ASCII_STRING_MARSHALLER);

    private final Recorder recorder;
    private final LogicalScheduler logicalScheduler;

    public RecordingServerInterceptor(Recorder recorder, LogicalScheduler logicalScheduler) {
        this.recorder = recorder;
        this.logicalScheduler = logicalScheduler;
    }

    @Override
    public <ReqT, RespT> ServerCall.Listener<ReqT> interceptCall(
            ServerCall<ReqT, RespT> call,
            Metadata headers,
            ServerCallHandler<ReqT, RespT> next) {

        String incomingTraceId = headers.get(TRACE_ID_KEY);
        String traceId = (incomingTraceId == null || incomingTraceId.isBlank())
                ? UUID.randomUUID().toString()
                : incomingTraceId;

        String spanId = UUID.randomUUID().toString();

        RecordingContext context =
                new RecordingContext(traceId, spanId, SchedulerMode.LIVE, logicalScheduler);
        RecordingContext.set(context);

        Map<String, String> tags = new HashMap<>();
        tags.put("method", call.getMethodDescriptor().getFullMethodName());
        tags.put("phase", "receive");

        try {
            recorder.recordRpcReceive("remote", call.getMethodDescriptor().getFullMethodName(),
                    null, tags);
        } catch (Exception e) {
            log.debug("Failed to record rpc-receive for traceId={}", traceId, e);
        }

        ServerCall<ReqT, RespT> wrappedCall = new ForwardingServerCall.SimpleForwardingServerCall<>(call) {
            @Override
            public void close(Status status, Metadata trailers) {
                Map<String, String> completeTags = new HashMap<>();
                completeTags.put("method", call.getMethodDescriptor().getFullMethodName());
                completeTags.put("phase", "complete");
                completeTags.put("status", status.getCode().name());
                try {
                    recorder.recordRpcReceive("remote", call.getMethodDescriptor().getFullMethodName(),
                            status.getCode().name().getBytes(StandardCharsets.UTF_8),
                            completeTags);
                } catch (Exception e) {
                    log.debug("Failed to record rpc-complete for traceId={}", traceId, e);
                } finally {
                    RecordingContext.clear();
                }
                super.close(status, trailers);
            }
        };

        return next.startCall(wrappedCall, headers);
    }
}

