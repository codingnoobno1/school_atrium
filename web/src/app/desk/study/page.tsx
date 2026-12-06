"use client";

import { FormEvent, useState } from "react";
import { Empty, Field, Modal, PageHead } from "@/components/ui";
import { api, messageOf, useLoad } from "@/lib/api";
import { WEEKDAYS } from "@/lib/constants";
import { dayLabel } from "@/lib/format";
import { useSession } from "@/lib/session";
import type { StudyBlock, Subject } from "@/lib/types";

export default function StudyPage() {
  const { user } = useSession();
  const blocks = useLoad<StudyBlock[]>("/api/study");
  const subjects = useLoad<Subject[]>("/api/subjects");
  const [open, setOpen] = useState(false);
  const [subjectId, setSubjectId] = useState<number | "">("");
  const [day, setDay] = useState("MONDAY");
  const [startTime, setStartTime] = useState("16:30");
  const [endTime, setEndTime] = useState("17:30");
  const [focus, setFocus] = useState("");
  const [error, setError] = useState("");

  async function toggle(block: StudyBlock) {
    setError("");
    try {
      const saved = await api<StudyBlock>(`/api/study/${block.id}`, {
        method: "PUT",
        body: JSON.stringify({
          subjectId: block.subjectId,
          subjectName: block.subjectName,
          day: block.day,
          startTime: block.startTime,
          endTime: block.endTime,
          focus: block.focus,
          color: block.color,
          done: !block.done,
        }),
      });
      blocks.setData((prev) => prev?.map((item) => (item.id === saved.id ? saved : item)) ?? [saved]);
    } catch (err) {
      setError(messageOf(err));
    }
  }

  async function remove(block: StudyBlock) {
    try {
      await api(`/api/study/${block.id}`, { method: "DELETE" });
      blocks.setData((prev) => (prev ?? []).filter((item) => item.id !== block.id));
    } catch (err) {
      setError(messageOf(err));
    }
  }

  async function create(event: FormEvent) {
    event.preventDefault();
    setError("");
    try {
      const saved = await api<StudyBlock>("/api/study", {
        method: "POST",
        body: JSON.stringify({ subjectId: subjectId === "" ? null : Number(subjectId), day, startTime, endTime, focus }),
      });
      blocks.setData((prev) => [...(prev ?? []), saved]);
      setOpen(false);
      setFocus("");
    } catch (err) {
      setError(messageOf(err));
    }
  }

  if (!user) return <div className="splash">Opening your desk…</div>;
  if (user.role !== "STUDENT") {
    return (
      <main className="page">
        <PageHead kicker="Study" title="Study table" />
        <Empty title="Study tables are kept by students.">The class timetable is on its own page.</Empty>
      </main>
    );
  }

  return (
    <main className="page">
      <PageHead kicker="Study" title="Study table" lede="Plan the work that happens after the bell. Tick a block when it is done." action={<button className="btn" onClick={() => setOpen(true)}>Add block</button>} />
      {(error || blocks.error) && <div className="banner" role="alert">{error || blocks.error}</div>}
      <section className="study-board">
        {WEEKDAYS.map((weekday) => (
          <div key={weekday} className="study-col">
            <h3>{dayLabel(weekday)}</h3>
            {(blocks.data ?? []).filter((block) => block.day === weekday).map((block) => (
              <article key={block.id} className={block.done ? "study-card done" : "study-card"} style={{ ["--c" as string]: block.color }}>
                <div className="spread">
                  <strong>{block.subjectName}</strong>
                  <button type="button" className={block.done ? "check on" : "check"} aria-label={block.done ? "Mark not done" : "Mark done"} onClick={() => toggle(block)} />
                </div>
                <div className="muted">{block.startTime}–{block.endTime}</div>
                <div className="focus">{block.focus}</div>
                <button type="button" className="btn ghost small" onClick={() => remove(block)}>Remove</button>
              </article>
            ))}
          </div>
        ))}
      </section>
      {open && (
        <Modal title="Study block" onClose={() => setOpen(false)}>
          <form onSubmit={create}>
            <Field label="Subject">
              <select value={subjectId} onChange={(event) => setSubjectId(event.target.value ? Number(event.target.value) : "")} required>
                <option value="">Choose</option>
                {(subjects.data ?? []).map((subject) => <option key={subject.id} value={subject.id}>{subject.name}</option>)}
              </select>
            </Field>
            <Field label="Day">
              <select value={day} onChange={(event) => setDay(event.target.value)}>
                {WEEKDAYS.map((weekday) => <option key={weekday} value={weekday}>{dayLabel(weekday)}</option>)}
              </select>
            </Field>
            <div className="row">
              <Field label="Start"><input type="time" value={startTime} onChange={(event) => setStartTime(event.target.value)} required /></Field>
              <Field label="End"><input type="time" value={endTime} onChange={(event) => setEndTime(event.target.value)} required /></Field>
            </div>
            <Field label="Focus"><textarea value={focus} onChange={(event) => setFocus(event.target.value)} placeholder="What will you finish?" /></Field>
            <button className="btn">Add to the table</button>
          </form>
        </Modal>
      )}
    </main>
  );
}
