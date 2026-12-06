"use client";

import Link from "next/link";
import { PageHead } from "@/components/ui";
import { useLoad } from "@/lib/api";
import { dayLabel, formatWhen } from "@/lib/format";
import { useSession } from "@/lib/session";
import type { Dashboard } from "@/lib/types";

function hello(name: string) {
  const hour = new Date().getHours();
  const part = hour < 12 ? "Good morning" : hour < 17 ? "Good afternoon" : "Good evening";
  return `${part}, ${name.split(" ")[0]}`;
}

export default function HomePage() {
  const { user } = useSession();
  const { data, error, loading } = useLoad<Dashboard>("/api/dashboard");
  if (!user) return <div className="splash">Opening your desk…</div>;

  return (
    <main className="page">
      <PageHead
        kicker={data ? data.focusLabel : "Desk"}
        title={hello(user.name)}
        lede={data?.focusLabel === "Today" ? `Here is ${dayLabel(data.focusDay)} as it stands.` : "It is the weekend. Monday is already on the board."}
      />
      {error && <div className="banner" role="alert">{error}</div>}
      {loading && !data && <p className="muted">Loading the day…</p>}
      {data && (
        <>
          <section className="stat-row">
            <Link className="stat" href="/desk/timetable"><strong>{data.periods.length}</strong><span>{data.focusLabel === "Today" ? "classes today" : "Monday classes"}</span></Link>
            <Link className="stat" href="/desk/meetings"><strong>{data.meetings.length}</strong><span>meetings ahead</span></Link>
            <Link className="stat" href="/desk/notes"><strong>{data.notes.length}</strong><span>recent notes</span></Link>
            {user.role === "STUDENT" ? (
              <Link className="stat" href="/desk/study"><strong>{data.study.length}</strong><span>study blocks</span></Link>
            ) : user.role !== "PARENT" ? (
              <Link className="stat" href="/desk/discuss"><strong>{data.discussions}</strong><span>discussions</span></Link>
            ) : <div className="stat"><strong>{user.linkedStudentName?.split(" ")[0] ?? "—"}</strong><span>your student</span></div>}
          </section>
          <div className="home-grid">
            <section className="card">
              <h2>{data.focusLabel === "Today" ? "On the board" : "Monday"}</h2>
              {data.periods.length === 0 && <p className="muted">Nothing is scheduled.</p>}
              {data.periods.map((period) => (
                <div className="agenda" key={period.id}>
                  <i style={{ background: period.color }} />
                  <div>
                    <strong>{period.subject}</strong>
                    <span>{period.startTime}–{period.endTime} · {period.className} · {period.room}</span>
                  </div>
                  <em>{period.teacherName}</em>
                </div>
              ))}
              {user.role === "STUDENT" && data.study.length > 0 && (
                <>
                  <h2 style={{ marginTop: 18 }}>Study table</h2>
                  {data.study.map((block) => (
                    <div className="agenda" key={block.id}>
                      <i style={{ background: block.color }} />
                      <div>
                        <strong>{block.subjectName}</strong>
                        <span>{block.startTime}–{block.endTime} · {block.focus}</span>
                      </div>
                    </div>
                  ))}
                </>
              )}
            </section>
            <section className="card">
              <h2>Notes</h2>
              {data.notes.length === 0 && <p className="muted">No notes on the desk yet.</p>}
              {data.notes.map((note) => (
                <div className="agenda" key={note.id}>
                  <i style={{ background: note.subjectColor || "#1f6b4a" }} />
                  <div>
                    <strong>{note.title}</strong>
                    <span>{note.shared ? `Shared with ${note.className}` : "Private"} · {note.authorName}</span>
                  </div>
                </div>
              ))}
              <h2 style={{ marginTop: 18 }}>Meetings</h2>
              {data.meetings.length === 0 && <p className="muted">No meetings booked.</p>}
              {data.meetings.map((meeting) => (
                <div className="agenda" key={meeting.id}>
                  <i style={{ background: "#b85a32" }} />
                  <div>
                    <strong>{meeting.studentName} · {meeting.teacherName}</strong>
                    <span>{formatWhen(meeting.startsAt)} · {meeting.room}</span>
                  </div>
                </div>
              ))}
            </section>
          </div>
        </>
      )}
    </main>
  );
}
