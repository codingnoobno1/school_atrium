"use client";

import Link from "next/link";
import { usePathname, useRouter } from "next/navigation";
import { useEffect } from "react";
import { Mark } from "@/components/ui";
import { roleLabel } from "@/lib/format";
import { useSession } from "@/lib/session";

const NAV = [
  { href: "/desk", label: "Home", roles: ["TEACHER", "STUDENT", "PARENT"], paths: ["M4 10.5 12 4l8 6.5V20H4Z"] },
  { href: "/desk/subjects", label: "Subjects", roles: ["TEACHER", "STUDENT"], paths: ["M6 4h12v16H6z", "M9 8h6", "M9 12h6"] },
  { href: "/desk/notes", label: "Notes", roles: ["TEACHER", "STUDENT", "PARENT"], paths: ["M7 3.5h7l4 4V20H7z", "M14 3.5V8h4"] },
  { href: "/desk/discuss", label: "Discussion", roles: ["TEACHER", "STUDENT"], paths: ["M5 6h14v9H8l-3 3z"] },
  { href: "/desk/study", label: "Study table", roles: ["STUDENT"], paths: ["M4 7h16", "M4 12h16", "M4 17h10"] },
  { href: "/desk/timetable", label: "Timetable", roles: ["TEACHER", "STUDENT", "PARENT"], paths: ["M4 4h7v7H4z", "M13 4h7v7h-7z", "M4 13h7v7H4z", "M13 13h7v7h-7z"] },
  { href: "/desk/planner", label: "Period planner", roles: ["TEACHER"], paths: ["M12 7v5l3 2", "M12 21a9 9 0 1 0 0-18 9 9 0 0 0 0 18z"] },
  { href: "/desk/meetings", label: "Parent meetings", roles: ["TEACHER", "STUDENT", "PARENT"], paths: ["M8 11a3 3 0 1 0 0-6 3 3 0 0 0 0 6z", "M3.5 19c.8-2.6 2.6-4 4.5-4s3.7 1.4 4.5 4", "M16 10.5a2.4 2.4 0 1 0 0-4.8 2.4 2.4 0 0 0 0 4.8z"] },
];

function active(pathname: string, href: string) {
  if (href === "/desk") return pathname === "/desk";
  return pathname === href || pathname.startsWith(`${href}/`);
}

export function Shell({ children }: { children: React.ReactNode }) {
  const { user, ready, logout } = useSession();
  const pathname = usePathname();
  const router = useRouter();

  useEffect(() => {
    if (ready && !user) router.replace("/");
  }, [ready, user, router]);

  if (!ready || !user) return <div className="splash">Opening your desk…</div>;

  const items = NAV.filter((item) => item.roles.includes(user.role));
  const date = new Date().toLocaleDateString("en-IN", { weekday: "long", day: "numeric", month: "long" });
  const line = user.role === "PARENT"
    ? `Parent of ${user.linkedStudentName ?? "a student"}`
    : user.className
      ? `Class ${user.className}`
      : roleLabel(user.role);

  return (
    <div className="shell">
      <aside className="rail">
        <div className="brand">
          <Mark light />
          <div>
            <strong>Atrium</strong>
            <span>School desk</span>
          </div>
        </div>
        <nav>
          {items.map((item) => (
            <Link key={item.href} href={item.href} className={active(pathname, item.href) ? "nav-link active" : "nav-link"} aria-label={item.label} aria-current={active(pathname, item.href) ? "page" : undefined}>
              <svg viewBox="0 0 24 24" aria-hidden="true">
                {item.paths.map((d) => <path key={d} d={d} fill="none" stroke="currentColor" strokeWidth="1.7" strokeLinecap="round" strokeLinejoin="round" />)}
              </svg>
              <span>{item.label}</span>
            </Link>
          ))}
        </nav>
        <div className="who">
          <strong>{user.name}</strong>
          <span>{roleLabel(user.role)}{user.className ? ` · ${user.className}` : ""}</span>
        </div>
      </aside>
      <div className="main">
        <div className="topbar">
          <span>{date} · {line}</span>
          <button type="button" className="btn ghost small" onClick={() => { logout(); router.push("/"); }}>Sign out</button>
        </div>
        <div className="content">{children}</div>
      </div>
    </div>
  );
}
