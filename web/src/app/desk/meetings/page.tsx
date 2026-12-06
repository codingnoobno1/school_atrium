"use client";

import { FormEvent, useMemo, useState } from "react";
import { Field, Modal, PageHead } from "@/components/ui";
import { api, messageOf, useLoad } from "@/lib/api";
import { formatWhen } from "@/lib/format";
import { useSession } from "@/lib/session";
import type { Meeting, User } from "@/lib/types";

function defaultWhen() {
  const date = new Date();
  date.setDate(date.getDate() + 1);
  date.setHours(16, 30, 0, 0);
  const pad = (value: number) => String(value).padStart(2, "0");
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())}T${pad(date.getHours())}:${pad(date.getMinutes())}`;
}

function MeetingCard({ meeting, onChange }: { meeting: Meeting; onChange: (meeting: Meeting) => void }) {
  const { user } = useSession();
  const [notes, setNotes] = useState(meeting.notes);
  const [parentNote, setParentNote] = useState(meeting.parentNote);
  const [error, setError] = useState("");
  if (!user) return null;

  async function patch(body: Record<string, unknown>) {
    setError("");
    try {
      const saved = await api<Meeting>(`/api/meetings/${meeting.id}`, { method: "PATCH", body: JSON.stringify(body) });
      onChange(saved);
      setNotes(saved.notes);
      setParentNote(saved.parentNote);
    } catch (err) {
      setError(messageOf(err));
    }
  }

  return (
    <article className="card meet">
      <div className="spread">
        <div>
          <strong>{meeting.studentName}</strong>
          <small>{meeting.teacherName} · {meeting.parentName || "Parent not linked"}</small>
        </div>
        <span className={`pill ${meeting.status}`}>{meeting.status === "SCHEDULED" ? "Scheduled" : meeting.status === "DONE" ? "Done" : "Cancelled"}</span>
      </div>
      <div>{formatWhen(meeting.startsAt)} · {meeting.durationMin} min · {meeting.room || "Room to be set"}</div>
      <p>{meeting.agenda}</p>
      {meeting.notes && user.role !== "TEACHER" && <p className="muted">Teacher: {meeting.notes}</p>}
      {meeting.parentNote && user.role === "STUDENT" && <p className="muted">Parent: {meeting.parentNote}</p>}
      {user.role === "TEACHER" && user.id === meeting.teacherId && (
        <>
          <Field label="After the meeting"><textarea value={notes} onChange={(event) => setNotes(event.target.value)} /></Field>
          <div className="row">
            <button type="button" className="btn small" onClick={() => patch({ notes })}>Save note</button>
            {meeting.status !== "DONE" && <button type="button" className="btn ghost small" onClick={() => patch({ status: "DONE", notes })}>Mark done</button>}
            {meeting.status !== "CANCELLED" && <button type="button" className="btn danger small" onClick={() => patch({ status: "CANCELLED" })}>Cancel</button>}
            {meeting.status !== "SCHEDULED" && <button type="button" className="btn ghost small" onClick={() => patch({ status: "SCHEDULED" })}>Reopen</button>}
          </div>
        </>
      )}
      {user.role === "PARENT" && (
        <>
          <Field label="What you want to raise"><textarea value={parentNote} onChange={(event) => setParentNote(event.target.value)} /></Field>
          <button type="button" className="btn small" onClick={() => patch({ parentNote })}>Save</button>
        </>
      )}
      {error && <div className="banner">{error}</div>}
    </article>
  );
}

export default function MeetingsPage() {
  const { user } = useSession();
  const meetings = useLoad<Meeting[]>("/api/meetings");
  const directory = useLoad<User[]>("/api/directory");
  const [open, setOpen] = useState(false);
  const [studentId, setStudentId] = useState<number | "">("");
  const [parentId, setParentId] = useState<number | "">("");
  const [parentName, setParentName] = useState("");
  const [startsAt, setStartsAt] = useState(defaultWhen);
  const [durationMin, setDurationMin] = useState(20);
  const [room, setRoom] = useState("Staff room 2");
  const [agenda, setAgenda] = useState("");
  const [error, setError] = useState("");

  const students = useMemo(() => (directory.data ?? []).filter((person) => person.role === "STUDENT"), [directory.data]);
  const parents = useMemo(
    () => (directory.data ?? []).filter((person) => person.role === "PARENT" && (studentId === "" || person.linkedStudentId === Number(studentId))),
    [directory.data, studentId],
  );

  async function book(event: FormEvent) {
    event.preventDefault();
    setError("");
    try {
      const saved = await api<Meeting>("/api/meetings", {
        method: "POST",
        body: JSON.stringify({
          studentId: Number(studentId),
          parentId: parentId === "" ? null : Number(parentId),
          parentName,
          startsAt,
          durationMin,
          room,
          agenda,
        }),
      });
      meetings.setData((prev) => [...(prev ?? []), saved].sort((a, b) => a.startsAt.localeCompare(b.startsAt)));
      setOpen(false);
      setAgenda("");
    } catch (err) {
      setError(messageOf(err));
    }
  }

  if (!user) return <div className="splash">Opening your desk…</div>;

  return (
    <main className="page">
      <PageHead
        kicker="Meetings"
        title="Parent meetings"
        lede="A time, a student, and the thing you actually need to talk about."
        action={user.role === "TEACHER" ? <button className="btn" onClick={() => setOpen(true)}>Book a meeting</button> : undefined}
      />
      {(meetings.error || error) && <div className="banner" role="alert">{error || meetings.error}</div>}
      <section className="grid-cards">
        {(meetings.data ?? []).map((meeting) => (
          <MeetingCard key={meeting.id} meeting={meeting} onChange={(saved) => meetings.setData((prev) => prev?.map((item) => (item.id === saved.id ? saved : item)) ?? [saved])} />
        ))}
      </section>
      {(meetings.data ?? []).length === 0 && !meetings.loading && <p className="muted">No meetings on your desk.</p>}
      {open && (
        <Modal title="Book a meeting" onClose={() => setOpen(false)}>
          <form onSubmit={book}>
            <Field label="Student">
              <select value={studentId} onChange={(event) => { setStudentId(event.target.value ? Number(event.target.value) : ""); setParentId(""); }} required>
                <option value="">Choose</option>
                {students.map((student) => <option key={student.id} value={student.id}>{student.name} · {student.className}</option>)}
              </select>
            </Field>
            <Field label="Parent account">
              <select value={parentId} onChange={(event) => setParentId(event.target.value ? Number(event.target.value) : "")}>
                <option value="">No parent account</option>
                {parents.map((parent) => <option key={parent.id} value={parent.id}>{parent.name}</option>)}
              </select>
            </Field>
            <Field label="Name on the slip"><input value={parentName} onChange={(event) => setParentName(event.target.value)} placeholder="Used when there is no account" /></Field>
            <Field label="When"><input type="datetime-local" value={startsAt} onChange={(event) => setStartsAt(event.target.value)} required /></Field>
            <div className="row">
              <Field label="Minutes"><input type="number" min={10} max={180} value={durationMin} onChange={(event) => setDurationMin(Number(event.target.value))} /></Field>
              <Field label="Room"><input value={room} onChange={(event) => setRoom(event.target.value)} /></Field>
            </div>
            <Field label="Agenda"><textarea value={agenda} onChange={(event) => setAgenda(event.target.value)} required /></Field>
            {error && <div className="banner">{error}</div>}
            <button className="btn">Book</button>
          </form>
        </Modal>
      )}
    </main>
  );
}
