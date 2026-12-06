"use client";

import { FormEvent, useEffect, useRef, useState } from "react";
import { Editor } from "@/components/Editor";
import { Empty, Field, Modal, PageHead } from "@/components/ui";
import { api, messageOf, useLoad } from "@/lib/api";
import { useSession } from "@/lib/session";
import type { Note, SchoolClass, Subject } from "@/lib/types";

export default function NotesPage() {
  const { user } = useSession();
  const notes = useLoad<Note[]>("/api/notes");
  const subjects = useLoad<Subject[]>("/api/subjects");
  const classes = useLoad<SchoolClass[]>("/api/classes");
  const [activeId, setActiveId] = useState<number | null>(null);
  const [activeFor, setActiveFor] = useState<number | null>(null);
  const [title, setTitle] = useState("");
  const [subjectId, setSubjectId] = useState<number | null>(null);
  const [status, setStatus] = useState("");
  const [actionError, setActionError] = useState("");
  const [creating, setCreating] = useState(false);
  const [draftTitle, setDraftTitle] = useState("");
  const [draftSubject, setDraftSubject] = useState<number | "">("");
  const [shareClass, setShareClass] = useState<number | "">("");
  const contentRef = useRef("");
  const saveRef = useRef<() => void>(() => {});

  const data = notes.data ?? [];
  const active = data.find((note) => note.id === activeId) ?? null;
  if (active && activeFor !== active.id) {
    setActiveFor(active.id);
    setTitle(active.title);
    setSubjectId(active.subjectId);
    contentRef.current = active.content;
    setShareClass(active.classId ?? "");
    setStatus("");
  }

  useEffect(() => {
    if (notes.data && notes.data.length > 0 && activeId == null) setActiveId(notes.data[0].id);
  }, [notes.data, activeId]);

  useEffect(() => {
    function onKey(event: KeyboardEvent) {
      if ((event.ctrlKey || event.metaKey) && event.key.toLowerCase() === "s") {
        event.preventDefault();
        saveRef.current();
      }
    }
    window.addEventListener("keydown", onKey);
    return () => window.removeEventListener("keydown", onKey);
  }, []);

  async function save() {
    if (!user || !active || active.authorId !== user.id) return;
    setStatus("Saving…");
    setActionError("");
    try {
      const updated = await api<Note>(`/api/notes/${active.id}`, {
        method: "PUT",
        body: JSON.stringify({ title, content: contentRef.current, subjectId }),
      });
      notes.setData((prev) => prev?.map((note) => (note.id === updated.id ? updated : note)) ?? [updated]);
      setStatus("Saved");
    } catch (err) {
      setStatus("");
      setActionError(messageOf(err));
    }
  }
  saveRef.current = () => { void save(); };

  async function createNote(event: FormEvent) {
    event.preventDefault();
    setActionError("");
    try {
      const created = await api<Note>("/api/notes", {
        method: "POST",
        body: JSON.stringify({ title: draftTitle, subjectId: draftSubject === "" ? null : Number(draftSubject), content: "" }),
      });
      notes.setData((prev) => [created, ...(prev ?? [])]);
      setActiveId(created.id);
      setCreating(false);
      setDraftTitle("");
    } catch (err) {
      setActionError(messageOf(err));
    }
  }

  async function remove(note: Note) {
    if (!window.confirm(`Delete “${note.title}”?`)) return;
    try {
      await api(`/api/notes/${note.id}`, { method: "DELETE" });
      const rest = data.filter((item) => item.id !== note.id);
      notes.setData(rest);
      setActiveId(rest[0]?.id ?? null);
      setActiveFor(null);
    } catch (err) {
      setActionError(messageOf(err));
    }
  }

  async function share(stop: boolean) {
    if (!active) return;
    setActionError("");
    try {
      const updated = stop
        ? await api<Note>(`/api/notes/${active.id}/unshare`, { method: "POST" })
        : await api<Note>(`/api/notes/${active.id}/share`, { method: "POST", body: JSON.stringify({ classId: Number(shareClass) }) });
      notes.setData((prev) => prev?.map((note) => (note.id === updated.id ? updated : note)) ?? [updated]);
      setStatus(stop ? "Private again" : `Shared with ${updated.className}`);
    } catch (err) {
      setActionError(messageOf(err));
    }
  }

  if (!user) return <div className="splash">Opening your desk…</div>;
  const canEdit = Boolean(active && active.authorId === user.id);
  const problem = actionError || notes.error;

  return (
    <main className="page">
      <PageHead
        kicker="Notes"
        title="The page"
        lede="Bold, italics, headings, lists, colour, and alignment. Ctrl+S saves. The same document opens in the phone app."
        action={user.role !== "PARENT" ? <button className="btn" onClick={() => { setCreating(true); setActionError(""); }}>New note</button> : undefined}
      />
      {problem && <div className="banner" role="alert">{problem}</div>}
      <div className="split">
        <aside className="card list">
          {data.length === 0 && <Empty title="Nothing on paper yet." />}
          {data.map((note) => (
            <button type="button" key={note.id} className={note.id === activeId ? "row-btn on" : "row-btn"} onClick={() => setActiveId(note.id)}>
              <i style={{ background: note.subjectColor || "#1f6b4a" }} />
              <span>
                <strong>{note.title}</strong>
                <small>{note.shared ? `Shared · ${note.className}` : "Private"} · {note.authorName}</small>
              </span>
            </button>
          ))}
        </aside>
        <section className="card composer">
          {!active && <Empty title="Choose a note." />}
          {active && (
            <>
              <div className="doc-bar">
                <Field label="Subject">
                  {canEdit ? (
                    <select value={subjectId ?? ""} onChange={(event) => setSubjectId(event.target.value ? Number(event.target.value) : null)}>
                      <option value="">No subject</option>
                      {(subjects.data ?? []).map((subject) => <option key={subject.id} value={subject.id}>{subject.name}</option>)}
                    </select>
                  ) : <input value={active.subjectName ?? "No subject"} readOnly />}
                </Field>
                <div className="row">
                  {canEdit && user.role === "TEACHER" && (
                    <>
                      <select value={shareClass} onChange={(event) => setShareClass(event.target.value ? Number(event.target.value) : "")} aria-label="Class">
                        <option value="">Class</option>
                        {(classes.data ?? []).map((schoolClass) => <option key={schoolClass.id} value={schoolClass.id}>{schoolClass.name}</option>)}
                      </select>
                      <button type="button" className="btn small" disabled={shareClass === ""} onClick={() => share(false)}>Share with class</button>
                      {active.shared && <button type="button" className="btn ghost small" onClick={() => share(true)}>Stop sharing</button>}
                    </>
                  )}
                  {canEdit && <button type="button" className="btn small" onClick={() => save()}>Save</button>}
                  {canEdit && <button type="button" className="btn danger small" onClick={() => remove(active)}>Delete</button>}
                  <span className="status-line">{status}</span>
                </div>
              </div>
              <input className="doc-title" value={title} onChange={(event) => setTitle(event.target.value)} readOnly={!canEdit} aria-label="Title" />
              <div className="paper">
                <Editor key={`${active.id}-${canEdit ? "edit" : "read"}`} initial={active.content} readOnly={!canEdit} onChange={(json) => { contentRef.current = json; setStatus("Unsaved"); }} />
              </div>
            </>
          )}
        </section>
      </div>
      {creating && (
        <Modal title="New note" onClose={() => setCreating(false)}>
          <form onSubmit={createNote}>
            <Field label="Title"><input value={draftTitle} onChange={(event) => setDraftTitle(event.target.value)} required autoFocus /></Field>
            <Field label="Subject">
              <select value={draftSubject} onChange={(event) => setDraftSubject(event.target.value ? Number(event.target.value) : "")}>
                <option value="">No subject</option>
                {(subjects.data ?? []).map((subject) => <option key={subject.id} value={subject.id}>{subject.name}</option>)}
              </select>
            </Field>
            <button className="btn">Create</button>
          </form>
        </Modal>
      )}
    </main>
  );
}
