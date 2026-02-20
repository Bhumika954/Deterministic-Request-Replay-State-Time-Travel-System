import React, { useEffect, useMemo, useState } from "react";
import { useNavigate } from "react-router-dom";
import { fetchTraces, TraceSummary } from "../api";

export const TracesPage: React.FC = () => {

  const [traces, setTraces] = useState<TraceSummary[]>([]);
  const [query, setQuery] = useState("");
  const [loading, setLoading] = useState(false);

  const navigate = useNavigate();

  useEffect(() => {

    setLoading(true);

    fetchTraces()
      .then((data) => {

        console.log("API response:", data);

        if (Array.isArray(data)) {

          setTraces(data);

        } else if (data && Array.isArray((data as any).traces)) {

          setTraces((data as any).traces);

        } else {

          setTraces([]);

        }

      })
      .catch((err) => {

        console.error("Failed to fetch traces", err);
        setTraces([]);

      })
      .finally(() => {

        setLoading(false);

      });

  }, []);




  const filtered = useMemo(() => {

    return traces.filter((t) =>
      t.traceId.toLowerCase().includes(query.toLowerCase())
    );

  }, [traces, query]);




  return (

    <div className="min-h-screen flex flex-col">

      <header className="sticky top-0 z-10 bg-background/80 backdrop-blur border-b border-muted px-6 py-4 flex items-center justify-between">

        <h1 className="text-xl font-semibold">Traces</h1>

        <input
          className="px-3 py-1 rounded bg-muted text-sm outline-none"
          placeholder="Search trace id..."
          value={query}
          onChange={(e) => setQuery(e.target.value)}
        />

      </header>


      <main className="flex-1 p-6">

        {loading ? (

          <div className="text-muted-foreground">
            Loading traces...
          </div>

        ) : filtered.length === 0 ? (

          <div className="text-muted-foreground">
            No traces yet.
          </div>

        ) : (

          <div className="space-y-2">

            {filtered.map((t) => (

              <button
                key={t.traceId}
                onClick={() => navigate(`/traces/${t.traceId}`)}
                className="w-full text-left px-4 py-3 rounded-md bg-card hover:bg-muted transition flex items-center justify-between"
              >

                <div>

                  <div className="font-mono text-sm">
                    {t.traceId}
                  </div>

                  <div className="text-xs text-muted-foreground">
                    {new Date(t.createdAt).toLocaleString()}
                  </div>

                </div>


                <div className="text-xs text-muted-foreground">
                  {t.eventCount} events
                </div>


              </button>

            ))}

          </div>

        )}

      </main>

    </div>

  );

};
