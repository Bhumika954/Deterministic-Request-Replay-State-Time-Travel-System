import axios from "axios";

const API_BASE = "http://localhost:8080";

export interface TraceSummary {
  traceId: string;
  createdAt: string;
  eventCount: number;
}

export interface EventRecordDto {
  traceId: string;
  eventId: string;
  parentEventId: string;
  spanId: string;
  serviceName: string;
  eventType: string;
  logicalTimestamp: number;
  schedulerSlot: number;
  threadId: string;
  tags: Record<string, string>;
}

export async function fetchTraces(): Promise<TraceSummary[]> {
  const res = await axios.get<TraceSummary[]>(`${API_BASE}/api/traces`);
  return res.data;
}

export async function fetchEvents(traceId: string): Promise<EventRecordDto[]> {
  const res = await axios.get<EventRecordDto[]>(`${API_BASE}/api/traces/${traceId}/events`);
  return res.data;
}

export async function startReplay(traceId: string): Promise<string> {
  const res = await axios.post<{ sessionId: string }>(`${API_BASE}/api/replay/start`, { traceId });
  return res.data.sessionId;
}

export async function restoreReplay(sessionId: string, eventId: string): Promise<void> {
  await axios.post(`${API_BASE}/api/replay/${sessionId}/restore`, { eventId });
}

export async function stepReplay(sessionId: string) {
  const res = await axios.post(`${API_BASE}/api/replay/${sessionId}/step`);
  return res.data;
}

export async function continueReplay(sessionId: string) {
  const res = await axios.post(`${API_BASE}/api/replay/${sessionId}/continue`);
  return res.data;
}
