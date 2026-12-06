"use client";

import { FormEvent, useState } from "react";
import { Empty, Field, Modal, PageHead, Swatches } from "@/components/ui";
import { api, messageOf, useLoad } from "@/lib/api";
import { useSession } from "@/lib/session";
import type { Subject } from "@/lib/types";

export default function SubjectsPage() {
  const { user } = useSession();
  const { data, error, setData } = useLoad<Subject[]>("/api/subjects");
  const [open, setOpen] = useState(false);
  const [editing, setEditing] = useState<Subject | null>(null);
  const [name, setName] = useState("");
  const [code, setCode] = useState("");
  const [color, setColor] = useState("#1f6b4a");
  const [actionError, setActionError] = useState("");

  function startCreate() {
    setEditing(null);
    setName("");
    setCode("");
    setColor("#1f6b4a");
    setActionError("");
    setOpen(true);
  }

  function startEdit(subject: Subject) {
    setEditing(subject);
    setName(subject.name);
    setCode(subject.code);
    setColor(subject.color);
    setActionError("");
    setOpen(true);
  }

  async function onSubmit(event: FormEvent) {
    event.preventDefault();
    setActionError("");
    try {
      const body = JSON.stringify({ name, code, color });
      const saved = editing
        ? await api<Subject>(`/api/subjects/${editing.id}`, { method: "PUT", body })
        : await api<Subject>("/api/subjects", { method: "POST", body });
      setData((prev) => {
        const list = prev ?? [];
        return editing ? list.map((item) => (item.id === saved.id ? saved : item)) : [...list, saved].sort((a, b) => a.name.localeCompare(b.name));
      });
      setOpen(false);
    } catch (err) {
      setActionError(messageOf(err));
    }
  }

  async function remove(subject: Subject) {
    if (!window.confirm(`Remove ${subject.name}? Notes keep their text.`)) return;
    try {
      await api(`/api/subjects/${subject.id}`, { method: "DELETE" });
      setData((prev) => (prev ?? []).filter((item) => item.id !== subject.id));
    } catch (err) {
      setActionError(messageOf(err));
    }
  }

  if (!user) return <div className="splash">Opening your desk…</div>;
  const lede = user.role === "TEACHER"
    ? "Subjects you teach. They label the notes you write and share."
    : "Your subjects, for notes and the study table.";

  return (
    <main className="page">
      <PageHead kicker="Subjects" title={user.role === "TEACHER" ? "What you teach" : "Your subjects"} lede={lede} action={user.role !== "PARENT" ? <button className="btn" onClick={startCreate}>Add subject</button> : undefined} />
      {(error || actionError) && <div className="banner" role="alert">{actionError || error}</div>}
      {user.role === "PARENT" && <Empty title="Subjects stay with the student.">Shared class notes are on the notes desk.</Empty>}
      {user.role !== "PARENT" && (data ?? []).length === 0 && <Empty title="No subjects yet.">Add the ones you are studying or teaching.</Empty>}
      <section className="grid-cards">
        {(data ?? []).map((subject) => (
          <article key={subject.id} className="card subject-card" style={{ ["--c" as string]: subject.color }}>
            <div className="code">{subject.code || "SUBJECT"}</div>
            <h2>{subject.name}</h2>
            <div className="row" style={{ marginTop: "auto" }}>
              <button type="button" className="btn ghost small" onClick={() => startEdit(subject)}>Edit</button>
              <button type="button" className="btn danger small" onClick={() => remove(subject)}>Remove</button>
            </div>
          </article>
        ))}
      </section>
      {open && (
        <Modal title={editing ? "Edit subject" : "New subject"} onClose={() => setOpen(false)}>
          <form onSubmit={onSubmit}>
            <Field label="Name"><input value={name} onChange={(event) => setName(event.target.value)} required autoFocus /></Field>
            <Field label="Code"><input value={code} onChange={(event) => setCode(event.target.value)} placeholder="MATH" /></Field>
            <Field label="Colour"><Swatches value={color} onChange={setColor} /></Field>
            {actionError && <div className="banner">{actionError}</div>}
            <button className="btn">{editing ? "Save" : "Add subject"}</button>
          </form>
        </Modal>
      )}
    </main>
  );
}
