"use client";

import { FormEvent, useEffect, useRef, useState } from "react";
import { Empty, Field, Modal, PageHead } from "@/components/ui";
import { api, messageOf, useLoad } from "@/lib/api";
import { roleLabel } from "@/lib/format";
import { useSession } from "@/lib/session";
import type { ChatMessage, Discussion, SchoolClass } from "@/lib/types";

export default function DiscussPage() {
  const { user } = useSession();
  const threads = useLoad<Discussion[]>("/api/discussions");
  const classes = useLoad<SchoolClass[]>("/api/classes");
  const [selected, setSelected] = useState<number | null>(null);
  const [messages, setMessages] = useState<ChatMessage[]>([]);
  const [text, setText] = useState("");
  const [error, setError] = useState("");
  const [open, setOpen] = useState(false);
  const [title, setTitle] = useState("");
  const [topic, setTopic] = useState("");
  const [classId, setClassId] = useState<number | "">("");
  const endRef = useRef<HTMLDivElement>(null);

  useEffect(() => {
    if (threads.data && threads.data.length > 0 && selected == null) setSelected(threads.data[0].id);
  }, [threads.data, selected]);

  useEffect(() => {
    if (selected == null) return;
    let live = true;
    api<ChatMessage[]>(`/api/discussions/${selected}/messages`)
      .then((rows) => { if (live) setMessages(rows); })
      .catch((err: unknown) => { if (live) setError(messageOf(err)); });
    return () => { live = false; };
  }, [selected]);

  useEffect(() => { endRef.current?.scrollIntoView({ block: "end" }); }, [messages]);

  async function send() {
    if (!text.trim() || selected == null) return;
    setError("");
    try {
      const message = await api<ChatMessage>(`/api/discussions/${selected}/messages`, {
        method: "POST",
        body: JSON.stringify({ body: text }),
      });
      setMessages((prev) => [...prev, message]);
      setText("");
      threads.setData((prev) => prev?.map((thread) => thread.id === selected ? { ...thread, messageCount: thread.messageCount + 1 } : thread) ?? prev);
    } catch (err) {
      setError(messageOf(err));
    }
  }

  async function createThread(event: FormEvent) {
    event.preventDefault();
    setError("");
    try {
      const created = await api<Discussion>("/api/discussions", {
        method: "POST",
        body: JSON.stringify({ title, topic, classId: classId === "" ? null : Number(classId) }),
      });
      threads.setData((prev) => [created, ...(prev ?? [])]);
      setSelected(created.id);
      setOpen(false);
      setTitle("");
      setTopic("");
    } catch (err) {
      setError(messageOf(err));
    }
  }

  if (!user) return <div className="splash">Opening your desk…</div>;
  if (user.role === "PARENT") {
    return (
      <main className="page">
        <PageHead kicker="Discussion" title="Class talk" />
        <Empty title="Discussions are for the class.">Teachers and students write here.</Empty>
      </main>
    );
  }
  const current = (threads.data ?? []).find((thread) => thread.id === selected);

  return (
    <main className="page">
      <PageHead kicker="Discussion" title="Class talk" lede="A thread for homework, labs, and the questions that should not get lost in a chat." action={<button className="btn" onClick={() => setOpen(true)}>New thread</button>} />
      {(error || threads.error) && <div className="banner" role="alert">{error || threads.error}</div>}
      <div className="discuss">
        <aside className="card list">
          {(threads.data ?? []).length === 0 && <Empty title="No threads yet." />}
          {(threads.data ?? []).map((thread) => (
            <button type="button" key={thread.id} className={thread.id === selected ? "row-btn on" : "row-btn"} onClick={() => setSelected(thread.id)}>
              <span>
                <strong>{thread.title}</strong>
                <small>{thread.className}{thread.topic ? ` · ${thread.topic}` : ""} · {thread.messageCount}</small>
              </span>
            </button>
          ))}
        </aside>
        <section className="card thread">
          {!current && <Empty title="Choose a thread." />}
          {current && (
            <>
              <div className="spread"><h2>{current.title}</h2><span className="muted">{current.className}</span></div>
              <div className="bubbles">
                {messages.map((message) => (
                  <div key={message.id} className={message.authorId === user.id ? "bubble mine" : "bubble"}>
                    <small>{message.authorName} · {roleLabel(message.authorRole)}</small>
                    {message.body}
                  </div>
                ))}
                <div ref={endRef} />
              </div>
              <div className="composer-row">
                <textarea value={text} onChange={(event) => setText(event.target.value)} placeholder="Write to the class" onKeyDown={(event) => { if (event.key === "Enter" && !event.shiftKey) { event.preventDefault(); void send(); } }} />
                <button type="button" className="btn" onClick={() => send()}>Send</button>
              </div>
            </>
          )}
        </section>
      </div>
      {open && (
        <Modal title="New thread" onClose={() => setOpen(false)}>
          <form onSubmit={createThread}>
            <Field label="Title"><input value={title} onChange={(event) => setTitle(event.target.value)} required autoFocus /></Field>
            <Field label="Topic"><input value={topic} onChange={(event) => setTopic(event.target.value)} placeholder="Homework" /></Field>
            {user.role === "TEACHER" && (
              <Field label="Class">
                <select value={classId} onChange={(event) => setClassId(event.target.value ? Number(event.target.value) : "")} required>
                  <option value="">Choose</option>
                  {(classes.data ?? []).map((schoolClass) => <option key={schoolClass.id} value={schoolClass.id}>{schoolClass.name}</option>)}
                </select>
              </Field>
            )}
            <button className="btn">Start thread</button>
          </form>
        </Modal>
      )}
    </main>
  );
}
