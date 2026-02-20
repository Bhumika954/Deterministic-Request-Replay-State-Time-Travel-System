package debug.runtime.storage;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import debug.platform.v1.RPCPayload;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.lob.DefaultLobHandler;
import org.springframework.jdbc.support.lob.LobHandler;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/**
 * Postgres-backed implementation of {@link RpcPayloadStore}.
 *
 * Expected table layout:
 *
 * rpc_payloads(
 *   id BIGSERIAL PK,
 *   trace_id VARCHAR NOT NULL,
 *   call_id VARCHAR NOT NULL,
 *   method VARCHAR NOT NULL,
 *   request_payload BYTEA,
 *   response_payload BYTEA,
 *   is_error BOOLEAN NOT NULL
 * );
 */
@Repository
public class PostgresRpcPayloadStore implements RpcPayloadStore {

    private static final Logger log = LoggerFactory.getLogger(PostgresRpcPayloadStore.class);

    private static final LobHandler LOB_HANDLER = new DefaultLobHandler();

    private final JdbcTemplate jdbcTemplate;

    public PostgresRpcPayloadStore(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    @Transactional
    public void save(RPCPayload payload) {
        if (payload == null) {
            throw new IllegalArgumentException("payload must not be null");
        }
        try {
            jdbcTemplate.update(con -> {
                var ps = con.prepareStatement(
                        "INSERT INTO rpc_payloads (" +
                                "trace_id, call_id, method, request_payload, response_payload, is_error" +
                                ") VALUES (?, ?, ?, ?, ?, ?)");
                ps.setString(1, payload.getTraceId());
                ps.setString(2, payload.getCallId());
                ps.setString(3, payload.getMethod());
                byte[] req = payload.getRequestPayload().toByteArray();
                byte[] resp = payload.getResponsePayload().toByteArray();
                LOB_HANDLER.getLobCreator().setBlobAsBytes(ps, 4, req == null ? new byte[0] : req);
                LOB_HANDLER.getLobCreator().setBlobAsBytes(ps, 5, resp == null ? new byte[0] : resp);
                ps.setBoolean(6, payload.getIsError());
                return ps;
            });
        } catch (DataAccessException e) {
            log.error("Failed to save RPCPayload for traceId={}, callId={}",
                    payload.getTraceId(), payload.getCallId(), e);
            throw e;
        }
    }

    @Override
    public List<RPCPayload> findByTraceId(String traceId) {
        if (traceId == null || traceId.isBlank()) {
            throw new IllegalArgumentException("traceId must not be null or blank");
        }
        try {
            return jdbcTemplate.query(
                    "SELECT trace_id, call_id, method, request_payload, response_payload, is_error " +
                            "FROM rpc_payloads WHERE trace_id = ?",
                    new Object[]{traceId},
                    new RpcPayloadRowMapper());
        } catch (DataAccessException e) {
            log.error("Failed to load RPC payloads for traceId={}", traceId, e);
            throw e;
        }
    }

    private static class RpcPayloadRowMapper implements RowMapper<RPCPayload> {
        @Override
        public RPCPayload mapRow(ResultSet rs, int rowNum) throws SQLException {
            byte[] req = LOB_HANDLER.getBlobAsBytes(rs, "request_payload");
            byte[] resp = LOB_HANDLER.getBlobAsBytes(rs, "response_payload");
            return RPCPayload.newBuilder()
                    .setTraceId(rs.getString("trace_id"))
                    .setCallId(rs.getString("call_id"))
                    .setMethod(rs.getString("method"))
                    .setRequestPayload(com.google.protobuf.ByteString.copyFrom(
                            req == null ? new byte[0] : req))
                    .setResponsePayload(com.google.protobuf.ByteString.copyFrom(
                            resp == null ? new byte[0] : resp))
                    .setIsError(rs.getBoolean("is_error"))
                    .build();
        }
    }
}

