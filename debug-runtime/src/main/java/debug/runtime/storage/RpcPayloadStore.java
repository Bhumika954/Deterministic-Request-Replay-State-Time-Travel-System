package debug.runtime.storage;

import debug.platform.v1.RPCPayload;

import java.util.List;

/**
 * Store for captured RPC request/response payloads.
 */
public interface RpcPayloadStore {

    void save(RPCPayload payload);

    List<RPCPayload> findByTraceId(String traceId);
}

