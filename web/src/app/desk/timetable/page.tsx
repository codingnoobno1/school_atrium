"use client";

import { useState } from "react";
import { WeekGrid } from "@/components/WeekGrid";
import { PageHead } from "@/components/ui";
import { useLoad } from "@/lib/api";
import { useSession } from "@/lib/session";
import type { Period } from "@/lib/types";

export default function TimetablePage() {
  const { user } = useSession();
  const { data, error, loading } = useLoad<Period[]>("/api/periods");
  const [className, setClassName] = useState("ALL");
  if (!user) return <div className="splash">Opening your desk…</div>;
  const periods = data ?? [];
  const names = Array.from(new Set(periods.map((period) => period.className)));
  const shown = className === "ALL" ? periods : periods.filter((period) => period.className === className);

  return (
    <main className="page">
      <PageHead
        kicker="Timetable"
        title={user.className ? `Class ${user.className}` : "The week"}
        lede="Periods come from the teachers' planner. Monday to Friday, eight in the morning until four."
        action={names.length > 1 ? (
          <select value={className} onChange={(event) => setClassName(event.target.value)} aria-label="Class">
            <option value="ALL">All classes</option>
            {names.map((name) => <option key={name} value={name}>{name}</option>)}
          </select>
        ) : undefined}
      />
      {error && <div className="banner" role="alert">{error}</div>}
      {loading && !data && <p className="muted">Loading the week…</p>}
      <section className="card">
        <WeekGrid periods={shown} />
      </section>
    </main>
  );
}
