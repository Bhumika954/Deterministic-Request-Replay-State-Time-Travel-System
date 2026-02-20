package debug.gateway.grpc;

import debug.runtime.recording.Recorder;
import debug.runtime.recording.RecordingContext;
import debug.runtime.replay.ReplayRpcLookup;
import debug.runtime.scheduler.SchedulerMode;
import io.grpc.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * Client-side interceptor that propagates trace-id via gRPC metadata
 * and records RPC send / response events.
 */
@Component
public class RecordingClientInterceptor implements ClientInterceptor {

    private static final Logger log = LoggerFactory.getLogger(RecordingClientInterceptor.class);

    private static final Metadata.Key<String> TRACE_ID_KEY =
            Metadata.Key.of("trace-id", Metadata.ASCII_STRING_MARSHALLER);

    private final Recorder recorder;
    private final ReplayRpcLookup replayRpcLookup;

    public RecordingClientInterceptor(Recorder recorder, ReplayRpcLookup replayRpcLookup) {
        this.recorder = recorder;
        this.replayRpcLookup = replayRpcLookup;
    }

    @Override
    public <ReqT, RespT> ClientCall<ReqT, RespT> interceptCall(
            MethodDescriptor<ReqT, RespT> method,
            CallOptions callOptions,
            Channel next) {

        RecordingContext ctx = RecordingContext.get();
        String traceId = ctx != null ? ctx.getTraceId() : "no-trace";

        Map<String, String> sendTags = new HashMap<>();
        sendTags.put("method", method.getFullMethodName());
        sendTags.put("phase", "send");

        try {
            recorder.recordRpcSend("remote", method.getFullMethodName(), null, sendTags);
        } catch (Exception e) {
            log.debug("Failed to record rpc-send for traceId={}", traceId, e);
        }

        // REPLAY mode: short-circuit the network and return recorded payload.
        if (ctx != null && ctx.getReplayMode() == SchedulerMode.REPLAY) {
            return new ClientCall<ReqT, RespT>() {
                @Override
                public void start(Listener<RespT> responseListener, Metadata headers) {
                    headers.put(TRACE_ID_KEY, traceId);
                    try {
                        var payload = replayRpcLookup.next(traceId, method.getFullMethodName());
                        byte[] bytes = payload.getResponsePayload().toByteArray();
                        MethodDescriptor.Marshaller<RespT> marshaller = method.getResponseMarshaller();
                        InputStream is = new ByteArrayInputStream(bytes);
                        RespT resp = marshaller.parse(is);

                        Map<String, String> responseTags = new HashMap<>();
                        responseTags.put("method", method.getFullMethodName());
                        responseTags.put("phase", "response");
                        responseTags.put("status", Status.OK.getCode().name());
                        recorder.recordRpcReceive("remote", method.getFullMethodName(),
                                "REPLAY_OK".getBytes(StandardCharsets.UTF_8),
                                responseTags);

                        responseListener.onHeaders(new Metadata());
                        responseListener.onMessage(resp);
                        responseListener.onClose(Status.OK, new Metadata());
                    } catch (Exception e) {
                        log.error("Failed to provide replay RPC response for traceId={} method={}",
                                traceId, method.getFullMethodName(), e);
                        responseListener.onClose(Status.INTERNAL.withCause(e), new Metadata());
                    }
                }

                @Override public void request(int numMessages) { }
                @Override public void cancel(String message, Throwable cause) { }
                @Override public void halfClose() { }
                @Override public void sendMessage(ReqT message) { }
            };
        }

        // LIVE mode: delegate to real channel.
        ClientCall<ReqT, RespT> delegate = next.newCall(method, callOptions);

        return new ForwardingClientCall.SimpleForwardingClientCall<>(delegate) {

            @Override
            public void start(Listener<RespT> responseListener, Metadata headers) {
                headers.put(TRACE_ID_KEY, traceId);

                Listener<RespT> wrappedListener = new ForwardingClientCallListener
                        .SimpleForwardingClientCallListener<>(responseListener) {
                    @Override
                    public void onClose(Status status, Metadata trailers) {
                        Map<String, String> responseTags = new HashMap<>();
                        responseTags.put("method", method.getFullMethodName());
                        responseTags.put("phase", "response");
                        responseTags.put("status", status.getCode().name());
                        try {
                            recorder.recordRpcReceive("remote", method.getFullMethodName(),
                                    status.getCode().name().getBytes(StandardCharsets.UTF_8),
                                    responseTags);
                        } catch (Exception e) {
                            log.debug("Failed to record rpc-response for traceId={}", traceId, e);
                        }
                        super.onClose(status, trailers);
                    }
                };

                super.start(wrappedListener, headers);
            }
        };
    }
}

