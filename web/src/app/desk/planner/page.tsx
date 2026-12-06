"use client";

import { FormEvent, useState } from "react";
import { WeekGrid } from "@/components/WeekGrid";
import { Empty, Field, PageHead, Swatches } from "@/components/ui";
import { api, messageOf, useLoad } from "@/lib/api";
import { SCHOOL_DAYS } from "@/lib/constants";
import { dayLabel } from "@/lib/format";
import { useSession } from "@/lib/session";
import type { Period, SchoolClass, Subject } from "@/lib/types";

const BLANK = { classId: "" as number | "", subject: "", day: "MONDAY", startTime: "08:30", endTime: "09:15", room: "", color: "#1f6b4a" };

export default function PlannerPage() {
  const { user } = useSession();
  const periods = useLoad<Period[]>("/api/periods");
  const classes = useLoad<SchoolClass[]>("/api/classes");
  const subjects = useLoad<Subject[]>("/api/subjects");
  const [form, setForm] = useState(BLANK);
  const [editingId, setEditingId] = useState<number | null>(null);
  const [classFilter, setClassFilter] = useState("ALL");
  const [onlyMine, setOnlyMine] = useState(false);
  const [notice, setNotice] = useState("");
  const [error, setError] = useState("");
  const [className, setClassName] = useState("");

  function patch(partial: Partial<typeof form>) {
    setForm((current) => ({ ...current, ...partial }));
  }

  function select(period: Period) {
    if (!user || period.teacherId !== user.id) {
      setNotice(`${period.teacherName} teaches this ${period.subject} period. You can change your own.`);
      setEditingId(null);
      return;
    }
    setNotice("");
    setEditingId(period.id);
    setForm({
      classId: period.classId,
      subject: period.subject,
      day: period.day,
      startTime: period.startTime,
      endTime: period.endTime,
      room: period.room,
      color: period.color,
    });
  }

  async function onSubmit(event: FormEvent) {
    event.preventDefault();
    setError("");
    setNotice("");
    const body = JSON.stringify({ ...form, classId: Number(form.classId) });
    try {
      const saved = editingId
        ? await api<Period>(`/api/periods/${editingId}`, { method: "PUT", body })
        : await api<Period>("/api/periods", { method: "POST", body });
      periods.setData((prev) => {
        const list = prev ?? [];
        return editingId ? list.map((item) => (item.id === saved.id ? saved : item)) : [...list, saved];
      });
      setEditingId(saved.id);
      setNotice("Period saved.");
    } catch (err) {
      setError(messageOf(err));
    }
  }

  async function remove() {
    if (editingId == null) return;
    try {
      await api(`/api/periods/${editingId}`, { method: "DELETE" });
      periods.setData((prev) => (prev ?? []).filter((item) => item.id !== editingId));
      setEditingId(null);
      setForm(BLANK);
    } catch (err) {
      setError(messageOf(err));
    }
  }

  async function addClass() {
    if (!className.trim()) return;
    setError("");
    try {
      const created = await api<SchoolClass>("/api/classes", { method: "POST", body: JSON.stringify({ name: className }) });
      classes.setData((prev) => [...(prev ?? []), created].sort((a, b) => a.name.localeCompare(b.name)));
      setClassName("");
      patch({ classId: created.id });
    } catch (err) {
      setError(messageOf(err));
    }
  }

  if (!user) return <div className="splash">Opening your desk…</div>;
  if (user.role !== "TEACHER") {
    return (
      <main className="page">
        <PageHead kicker="Planner" title="Period planner" />
        <Empty title="Period planning is for teachers.">The timetable shows the week that has already been set.</Empty>
      </main>
    );
  }

  const all = periods.data ?? [];
  const shown = all.filter((period) => (classFilter === "ALL" || period.className === classFilter) && (!onlyMine || period.teacherId === user.id));
  const names = Array.from(new Set(all.map((period) => period.className)));

  return (
    <main className="page">
      <PageHead kicker="Planner" title="Period planner" lede="Assign a class, a subject, and a time. The timetable updates for that class. A white edge marks your own periods." />
      {(error || periods.error) && <div className="banner" role="alert">{error || periods.error}</div>}
      {notice && <div className="banner ok">{notice}</div>}
      <div className="planner">
        <form className="card" onSubmit={onSubmit}>
          <h2>{editingId ? "Edit period" : "New period"}</h2>
          <Field label="Class">
            <select value={form.classId} onChange={(event) => patch({ classId: Number(event.target.value) })} required>
              <option value="">Choose</option>
              {(classes.data ?? []).map((schoolClass) => <option key={schoolClass.id} value={schoolClass.id}>{schoolClass.name}</option>)}
            </select>
          </Field>
          <Field label="Subject">
            <input list="subject-names" value={form.subject} onChange={(event) => {
              const name = event.target.value;
              const match = (subjects.data ?? []).find((subject) => subject.name === name);
              patch({ subject: name, color: match?.color ?? form.color });
            }} required />
            <datalist id="subject-names">{(subjects.data ?? []).map((subject) => <option key={subject.id} value={subject.name} />)}</datalist>
          </Field>
          <Field label="Day">
            <select value={form.day} onChange={(event) => patch({ day: event.target.value })}>
              {SCHOOL_DAYS.map((day) => <option key={day} value={day}>{dayLabel(day)}</option>)}
            </select>
          </Field>
          <div className="row">
            <Field label="Start"><input type="time" value={form.startTime} onChange={(event) => patch({ startTime: event.target.value })} required /></Field>
            <Field label="End"><input type="time" value={form.endTime} onChange={(event) => patch({ endTime: event.target.value })} required /></Field>
          </div>
          <Field label="Room"><input value={form.room} onChange={(event) => patch({ room: event.target.value })} placeholder="Room 12" /></Field>
          <Field label="Colour"><Swatches value={form.color} onChange={(color) => patch({ color })} /></Field>
          <div className="row">
            <button className="btn">{editingId ? "Update period" : "Add period"}</button>
            {editingId && <button type="button" className="btn danger" onClick={() => remove()}>Remove</button>}
            {editingId && <button type="button" className="btn ghost" onClick={() => { setEditingId(null); setForm(BLANK); }}>Clear</button>}
          </div>
          <div style={{ marginTop: 18 }}>
            <Field label="New class"><input value={className} onChange={(event) => setClassName(event.target.value)} placeholder="10-C" /></Field>
            <button className="btn ghost" type="button" onClick={() => addClass()}>Add class</button>
          </div>
        </form>
        <section className="card">
          <div className="spread" style={{ marginBottom: 12 }}>
            <select value={classFilter} onChange={(event) => setClassFilter(event.target.value)} aria-label="Filter class">
              <option value="ALL">All classes</option>
              {names.map((name) => <option key={name} value={name}>{name}</option>)}
            </select>
            <label className="row"><input type="checkbox" checked={onlyMine} onChange={(event) => setOnlyMine(event.target.checked)} /> Only my periods</label>
          </div>
          <WeekGrid periods={shown} onSelect={select} mineId={user.id} />
        </section>
      </div>
    </main>
  );
}
