package debug.replay.grpc;

import debug.platform.v1.*;
import debug.runtime.replay.ReplayEngine;
import debug.runtime.replay.ReplaySession;
import debug.runtime.storage.EventStore;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ReplayControlService extends ReplayControlGrpc.ReplayControlImplBase {

    private static final Logger log = LoggerFactory.getLogger(ReplayControlService.class);

    private final ReplayEngine replayEngine;
    private final EventStore eventStore;

    public ReplayControlService(ReplayEngine replayEngine, EventStore eventStore) {
        this.replayEngine = replayEngine;
        this.eventStore = eventStore;
    }

    @Override
    public void startReplay(StartReplayRequest request, StreamObserver<StartReplayResponse> responseObserver) {
        try {
            ReplaySession session = replayEngine.startReplay(request.getTraceId());
            StartReplayResponse response = StartReplayResponse.newBuilder()
                    .setSessionId(session.getSessionId())
                    .setStatus("OK")
                    .setMessage("Replay session started")
                    .build();
            responseObserver.onNext(response);
            responseObserver.onCompleted();
        } catch (Exception e) {
            log.error("Failed to start replay for traceId={}", request.getTraceId(), e);
            responseObserver.onError(Status.INTERNAL.withCause(e).asRuntimeException());
        }
    }

    @Override
    public void restoreToEvent(RestoreRequest request, StreamObserver<RestoreResponse> responseObserver) {
        try {
            replayEngine.restoreToEvent(request.getSessionId(), request.getEventId());
            RestoreResponse response = RestoreResponse.newBuilder()
                    .setSuccess(true)
                    .setMessage("Restored to event " + request.getEventId())
                    .build();
            responseObserver.onNext(response);
            responseObserver.onCompleted();
        } catch (Exception e) {
            log.error("Failed to restore sessionId={} to eventId={}", request.getSessionId(), request.getEventId(), e);
            responseObserver.onError(Status.INTERNAL.withCause(e).asRuntimeException());
        }
    }

    @Override
    public void step(StepRequest request, StreamObserver<StepResponse> responseObserver) {
        try {
            replayEngine.step(request.getSessionId());
            ReplaySession session = replayEngine.getSession(request.getSessionId());
            EventRecord current = session.getCurrentEvent();
            StepResponse response = StepResponse.newBuilder()
                    .setSuccess(true)
                    .setLastExecutedSlot(current != null ? current.getSchedulerSlot() : 0L)
                    .setLastEventId(current != null ? current.getEventId() : "")
                    .setMessage("Step executed")
                    .build();
            responseObserver.onNext(response);
            responseObserver.onCompleted();
        } catch (Exception e) {
            log.error("Failed to step replay for sessionId={}", request.getSessionId(), e);
            responseObserver.onError(Status.INTERNAL.withCause(e).asRuntimeException());
        }
    }

    @Override
    public void continue_(ContinueRequest request, StreamObserver<ContinueResponse> responseObserver) {
        try {
            replayEngine.continueReplay(request.getSessionId());
            ReplaySession session = replayEngine.getSession(request.getSessionId());
            EventRecord current = session.getCurrentEvent();
            ContinueResponse response = ContinueResponse.newBuilder()
                    .setSuccess(true)
                    .setLastExecutedSlot(current != null ? current.getSchedulerSlot() : 0L)
                    .setLastEventId(current != null ? current.getEventId() : "")
                    .setMessage("Replay continued to end")
                    .build();
            responseObserver.onNext(response);
            responseObserver.onCompleted();
        } catch (Exception e) {
            log.error("Failed to continue replay for sessionId={}", request.getSessionId(), e);
            responseObserver.onError(Status.INTERNAL.withCause(e).asRuntimeException());
        }
    }

    @Override
    public void listEvents(ListEventsRequest request, StreamObserver<ListEventsResponse> responseObserver) {
        try {
            List<EventRecord> events = eventStore.findByTraceIdOrdered(request.getTraceId());
            int pageSize = request.getPageSize() > 0 ? request.getPageSize() : events.size();
            int offset = 0;
            if (!request.getPageToken().isBlank()) {
                try {
                    offset = Integer.parseInt(request.getPageToken());
                } catch (NumberFormatException ignored) {
                }
            }
            int toIndex = Math.min(offset + pageSize, events.size());
            List<EventRecord> page = events.subList(offset, toIndex);
            String nextToken = toIndex < events.size() ? String.valueOf(toIndex) : "";

            ListEventsResponse response = ListEventsResponse.newBuilder()
                    .addAllEvents(page)
                    .setNextPageToken(nextToken)
                    .build();
            responseObserver.onNext(response);
            responseObserver.onCompleted();
        } catch (Exception e) {
            log.error("Failed to list events for traceId={}", request.getTraceId(), e);
            responseObserver.onError(Status.INTERNAL.withCause(e).asRuntimeException());
        }
    }
}

