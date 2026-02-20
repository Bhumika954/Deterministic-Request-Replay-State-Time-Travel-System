package debug.runtime.replay;

import debug.platform.v1.RPCPayload;
import debug.runtime.storage.RpcPayloadStore;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Helper that, during replay, serves RPC responses from the previously recorded {@link RPCPayload}s.
 *
 * It keeps a per-trace, per-method cursor so that repeated calls to the same method for a given
 * trace are replayed in the original order.
 */
@Component
public class ReplayRpcLookup {

    private static final Logger log = LoggerFactory.getLogger(ReplayRpcLookup.class);

    private final RpcPayloadStore rpcPayloadStore;

    // traceId -> (method -> list of payloads in recorded order)
    private final Map<String, Map<String, List<RPCPayload>>> payloadsByTrace =
            new ConcurrentHashMap<>();

    // traceId|method -> current index (0-based)
    private final Map<String, Integer> cursorByTraceMethod =
            new ConcurrentHashMap<>();

    public ReplayRpcLookup(RpcPayloadStore rpcPayloadStore) {
        this.rpcPayloadStore = rpcPayloadStore;
    }

    /**
     * Return the next recorded {@link RPCPayload} for the given trace and method.
     *
     * @throws IllegalStateException if no matching payload is available.
     */
    public synchronized RPCPayload next(String traceId, String method) {
        if (traceId == null || traceId.isBlank()) {
            throw new IllegalArgumentException("traceId must not be null or blank");
        }
        if (method == null || method.isBlank()) {
            throw new IllegalArgumentException("method must not be null or blank");
        }

        Map<String, List<RPCPayload>> byMethod =
                payloadsByTrace.computeIfAbsent(traceId, this::loadForTrace);

        List<RPCPayload> list = byMethod.get(method);
        if (list == null || list.isEmpty()) {
            throw new IllegalStateException("No recorded RPCPayloads for traceId=" + traceId
                    + " method=" + method);
        }

        String key = traceId + "|" + method;
        int idx = cursorByTraceMethod.getOrDefault(key, 0);
        if (idx >= list.size()) {
            throw new IllegalStateException("No more recorded RPCPayloads for traceId=" + traceId
                    + " method=" + method + " (requested index " + idx + " but size is " + list.size() + ")");
        }

        RPCPayload payload = list.get(idx);
        cursorByTraceMethod.put(key, idx + 1);
        return payload;
    }

    private Map<String, List<RPCPayload>> loadForTrace(String traceId) {
        List<RPCPayload> payloads = rpcPayloadStore.findByTraceId(traceId);
        Map<String, List<RPCPayload>> byMethod = new HashMap<>();
        for (RPCPayload p : payloads) {
            byMethod.computeIfAbsent(p.getMethod(), m -> new ArrayList<>())
                    .add(p);
        }
        log.info("Loaded {} RPCPayloads for traceId={}", payloads.size(), traceId);
        return byMethod;
    }
}

