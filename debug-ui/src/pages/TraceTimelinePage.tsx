import React, { useEffect, useMemo, useState } from "react";
import { useNavigate, useParams } from "react-router-dom";
import {
  continueReplay,
  EventRecordDto,
  fetchEvents,
  restoreReplay,
  startReplay,
  stepReplay
} from "../api";

export const TraceTimelinePage: React.FC = () => {
  const { traceId } = useParams<{ traceId: string }>();
  const [events, setEvents] = useState<EventRecordDto[]>([]);
  const [selectedEventId, setSelectedEventId] = useState<string | null>(null);
  const [sessionId, setSessionId] = useState<string | null>(null);
  const [currentSlot, setCurrentSlot] = useState<number | null>(null);
  const [currentEventId, setCurrentEventId] = useState<string | null>(null);
  const [loading, setLoading] = useState(false);
  const navigate = useNavigate();

  useEffect(() => {
    if (!traceId) return;
    setLoading(true);
    fetchEvents(traceId)
      .then((evs) => {
        setEvents(evs);
        if (evs.length > 0) {
          setSelectedEventId(evs[0].eventId);
        }
      })
      .finally(() => setLoading(false));
  }, [traceId]);

  useEffect(() => {
    const handler = (e: KeyboardEvent) => {
      if (!sessionId) return;
      if (e.key.toLowerCase() === "s") {
        handleStep();
      } else if (e.key.toLowerCase() === "c") {
        handleContinue();
      }
    };
    window.addEventListener("keydown", handler);
    return () => window.removeEventListener("keydown", handler);
  });

  const serviceColor = (svc: string) => {
    if (svc.includes("gateway")) return "bg-blue-500";
    if (svc.includes("order")) return "bg-green-500";
    if (svc.includes("inventory")) return "bg-purple-500";
    return "bg-muted";
  };

  const selectedEvent = useMemo(
    () => events.find((e) => e.eventId === selectedEventId) ?? null,
    [events, selectedEventId]
  );

  async function handleStartReplay() {
    if (!traceId) return;
    const id = await startReplay(traceId);
    setSessionId(id);
    setCurrentSlot(null);
    setCurrentEventId(null);
  }

  async function handleRestore() {
    if (!sessionId || !selectedEventId) return;
    await restoreReplay(sessionId, selectedEventId);
  }

  async function handleStep() {
    if (!sessionId) return;
    const res = await stepReplay(sessionId);
    setCurrentSlot(res.currentSlot);
    setCurrentEventId(res.currentEventId);
  }

  async function handleContinue() {
    if (!sessionId) return;
    const res = await continueReplay(sessionId);
    setCurrentSlot(res.currentSlot);
    setCurrentEventId(res.currentEventId);
  }

  return (
    <div className="min-h-screen flex flex-col">
      <header className="sticky top-0 z-10 bg-background/80 backdrop-blur border-b border-muted px-4 py-3 flex items-center justify-between">
        <button
          onClick={() => navigate("/")}
          className="text-sm text-muted-foreground hover:text-foreground"
        >
          ← Back
        </button>
        <div className="flex flex-col items-end">
          <div className="text-xs text-muted-foreground">Trace</div>
          <div className="font-mono text-xs">{traceId}</div>
        </div>
      </header>
      <main className="flex-1 grid grid-cols-4 gap-4 p-4">
        {/* Timeline */}
        <section className="col-span-2 overflow-y-auto border border-muted rounded-md p-3 space-y-2">
          {loading ? (
            <div className="text-muted-foreground text-sm">Loading events...</div>
          ) : events.length === 0 ? (
            <div className="text-muted-foreground text-sm">No events.</div>
          ) : (
            events.map((e) => (
              <button
                key={e.eventId}
                onClick={() => setSelectedEventId(e.eventId)}
                className={`w-full flex items-center gap-3 px-3 py-2 rounded-md text-left transition ${
                  selectedEventId === e.eventId ? "bg-primary/20" : "hover:bg-muted"
                }`}
              >
                <div className={`w-2 h-8 rounded-full ${serviceColor(e.serviceName)}`} />
                <div className="flex-1">
                  <div className="flex items-center justify-between text-xs">
                    <span className="font-mono text-[10px]">{e.eventId}</span>
                    <span className="text-muted-foreground">
                      slot #{e.schedulerSlot}
                    </span>
                  </div>
                  <div className="text-xs">
                    <span className="font-semibold">{e.serviceName}</span>{" "}
                    <span className="text-muted-foreground">{e.eventType}</span>
                  </div>
                </div>
              </button>
            ))
          )}
        </section>

        {/* Replay control & status (sticky panel) */}
        <section className="col-span-2 flex flex-col gap-4">
          <div className="sticky top-4 bg-card border border-muted rounded-md p-4 space-y-3 shadow-sm">
            <div className="flex items-center justify-between">
              <h2 className="text-sm font-semibold">Replay control</h2>
              <div className="text-[10px] text-muted-foreground">
                Shortcuts: <span className="font-mono">S</span> = step,{" "}
                <span className="font-mono">C</span> = continue
              </div>
            </div>
            <div className="flex gap-2">
              <button
                onClick={handleStartReplay}
                className="px-3 py-1 rounded bg-primary text-primary-foreground text-xs"
              >
                Start
              </button>
              <button
                onClick={handleRestore}
                disabled={!sessionId || !selectedEventId}
                className="px-3 py-1 rounded bg-muted text-xs disabled:opacity-40"
              >
                Restore to selected
              </button>
              <button
                onClick={handleStep}
                disabled={!sessionId}
                className="px-3 py-1 rounded bg-muted text-xs disabled:opacity-40"
              >
                Step
              </button>
              <button
                onClick={handleContinue}
                disabled={!sessionId}
                className="px-3 py-1 rounded bg-muted text-xs disabled:opacity-40"
              >
                Continue
              </button>
            </div>
            <div className="text-xs text-muted-foreground">
              Session: <span className="font-mono">{sessionId ?? "-"}</span>
            </div>
          </div>

          {/* Live status */}
          <div className="bg-card border border-muted rounded-md p-4 space-y-2">
            <h2 className="text-sm font-semibold mb-2">Live replay status</h2>
            <div className="text-xs">
              <div>
                Current slot:{" "}
                <span className="font-mono">
                  {currentSlot != null ? currentSlot : "-"}
                </span>
              </div>
              <div>
                Current eventId:{" "}
                <span className="font-mono text-[10px]">
                  {currentEventId ?? "-"}
                </span>
              </div>
              <div className="mt-1">
                Divergence:{" "}
                <span className="text-green-400 font-semibold">none</span>
              </div>
            </div>
          </div>

          {/* Causal flow */}
          <div className="bg-card border border-muted rounded-md p-4">
            <h2 className="text-sm font-semibold mb-2">Causal flow</h2>
            <div className="flex items-center justify-center gap-4 text-xs">
              <span className="px-2 py-1 rounded bg-blue-500/30 border border-blue-500 text-blue-100">
                gateway
              </span>
              <span>→</span>
              <span className="px-2 py-1 rounded bg-green-500/30 border border-green-500 text-green-100">
                order
              </span>
              <span>→</span>
              <span className="px-2 py-1 rounded bg-purple-500/30 border border-purple-500 text-purple-100">
                inventory
              </span>
            </div>
          </div>

          {/* Selected event detail */}
          {selectedEvent && (
            <div className="bg-card border border-muted rounded-md p-4 text-xs space-y-1">
              <div className="font-semibold">Selected event</div>
              <div className="font-mono text-[10px]">{selectedEvent.eventId}</div>
              <div>Service: {selectedEvent.serviceName}</div>
              <div>Type: {selectedEvent.eventType}</div>
              <div>Slot: #{selectedEvent.schedulerSlot}</div>
            </div>
          )}
        </section>
      </main>
    </div>
  );
};

