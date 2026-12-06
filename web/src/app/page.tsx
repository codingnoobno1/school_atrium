"use client";

import { useRouter } from "next/navigation";
import { FormEvent, useEffect, useState } from "react";
import { Mark } from "@/components/ui";
import { api, messageOf } from "@/lib/api";
import { useSession } from "@/lib/session";
import type { Role, SchoolClass } from "@/lib/types";

const PEOPLE = [
  { name: "Meera Rao", detail: "Mathematics and physics teacher", email: "rao@atrium.school" },
  { name: "Aanya Shah", detail: "Student, class 10-A", email: "aanya@atrium.school" },
  { name: "Vikram Shah", detail: "Parent of Aanya", email: "vikram@atrium.school" },
];

export default function LoginPage() {
  const { user, ready, login, register } = useSession();
  const router = useRouter();
  const [email, setEmail] = useState("aanya@atrium.school");
  const [password, setPassword] = useState("atrium123");
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);
  const [online, setOnline] = useState<boolean | null>(null);
  const [classes, setClasses] = useState<SchoolClass[]>([]);
  const [role, setRole] = useState<Role>("STUDENT");
  const [name, setName] = useState("");
  const [classId, setClassId] = useState<number | "">("");
  const [studentEmail, setStudentEmail] = useState("");

  useEffect(() => {
    if (ready && user) router.replace("/desk");
  }, [ready, user, router]);

  useEffect(() => {
    api<{ ok: boolean; classes: SchoolClass[] }>("/api/auth/health", {}, false)
      .then((health) => {
        setOnline(true);
        setClasses(health.classes);
        if (health.classes[0]) setClassId(health.classes[0].id);
      })
      .catch(() => setOnline(false));
  }, []);

  async function openAs(nextEmail: string) {
    setError("");
    setBusy(true);
    try {
      await login(nextEmail, "atrium123");
      router.push("/desk");
    } catch (err) {
      setError(messageOf(err));
    } finally {
      setBusy(false);
    }
  }

  async function onLogin(event: FormEvent) {
    event.preventDefault();
    setError("");
    setBusy(true);
    try {
      await login(email, password);
      router.push("/desk");
    } catch (err) {
      setError(messageOf(err));
    } finally {
      setBusy(false);
    }
  }

  async function onRegister(event: FormEvent) {
    event.preventDefault();
    setError("");
    setBusy(true);
    try {
      await register({
        name,
        email,
        password,
        role,
        classId: role === "STUDENT" && classId !== "" ? Number(classId) : null,
        studentEmail: role === "PARENT" ? studentEmail : null,
      });
      router.push("/desk");
    } catch (err) {
      setError(messageOf(err));
    } finally {
      setBusy(false);
    }
  }

  if (!ready || user) return <div className="splash">Opening your desk…</div>;

  return (
    <main className="login">
      <section className="login-story">
        <div>
          <Mark light size={44} />
          <div className="kicker" style={{ color: "#e0a15a", marginTop: 22 }}>Atrium</div>
          <h1>The school day, kept in one place.</h1>
          <p>Teachers plan periods and share notes. Students keep subjects, a study table, and the class timetable. Parents come in for meetings.</p>
        </div>
        <div className="day-sheet" aria-hidden="true">
          <div className="sheet-top">Monday · Class 10-A</div>
          <div className="sheet-row"><b>08:30</b><span>Mathematics</span><em>Room 12</em></div>
          <div className="sheet-row"><b>09:20</b><span>English</span><em>Room 4</em></div>
          <div className="sheet-row"><b>10:25</b><span>Physics</span><em>Lab 1</em></div>
          <div className="sheet-row"><b>12:00</b><span>Mathematics · 10-B</span><em>Room 12</em></div>
        </div>
      </section>
      <section className="login-panel">
        <div className="panel-card">
          <h2>Open a desk</h2>
          <p className="fine">Password for every sample account is atrium123. Also on the timetable: Arun Iyer (iyer@atrium.school) and Kabir Menon (kabir@atrium.school).</p>
          <div className="people">
            {PEOPLE.map((person) => (
              <button key={person.email} type="button" className="person" disabled={busy} onClick={() => openAs(person.email)}>
                <strong>{person.name}</strong>
                <span>{person.detail}</span>
              </button>
            ))}
          </div>
          <form onSubmit={onLogin}>
            <label className="field"><span>Email</span><input type="email" autoComplete="username" value={email} onChange={(event) => setEmail(event.target.value)} required /></label>
            <label className="field"><span>Password</span><input type="password" autoComplete="current-password" value={password} onChange={(event) => setPassword(event.target.value)} required /></label>
            {error && <div className="banner" role="alert">{error}</div>}
            {online === false && <div className="banner" role="alert">Start the school server on port 8080, then refresh this page.</div>}
            <button className="btn block" disabled={busy}>{busy ? "Opening…" : "Sign in"}</button>
          </form>
          <details className="fold">
            <summary>Create an account</summary>
            <form onSubmit={onRegister}>
              <label className="field"><span>Name</span><input value={name} onChange={(event) => setName(event.target.value)} required /></label>
              <label className="field">
                <span>Role</span>
                <select value={role} onChange={(event) => setRole(event.target.value as Role)}>
                  <option value="STUDENT">Student</option>
                  <option value="TEACHER">Teacher</option>
                  <option value="PARENT">Parent</option>
                </select>
              </label>
              {role === "STUDENT" && (
                <label className="field">
                  <span>Class</span>
                  <select value={classId} onChange={(event) => setClassId(Number(event.target.value))} required>
                    {classes.map((schoolClass) => <option key={schoolClass.id} value={schoolClass.id}>{schoolClass.name}</option>)}
                  </select>
                </label>
              )}
              {role === "PARENT" && (
                <label className="field"><span>Student email</span><input type="email" value={studentEmail} onChange={(event) => setStudentEmail(event.target.value)} required /></label>
              )}
              <button className="btn block" disabled={busy}>Create and open</button>
            </form>
          </details>
        </div>
      </section>
    </main>
  );
}
