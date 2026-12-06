"use client";

import { useEffect } from "react";
import { SWATCHES } from "@/lib/constants";

export function Mark({ size = 36, light = false }: { size?: number; light?: boolean }) {
  return (
    <svg width={size} height={size} viewBox="0 0 32 32" aria-hidden="true">
      <rect width="32" height="32" rx="8" fill={light ? "#f4efe4" : "#143f2e"} />
      <path d="M7 23V15a9 9 0 0 1 18 0v8" fill="none" stroke={light ? "#143f2e" : "#f4efe4"} strokeWidth="2.2" />
      <path d="M16 14v6" stroke="#e0a15a" strokeWidth="2.2" strokeLinecap="round" />
    </svg>
  );
}

export function PageHead({ kicker, title, lede, action }: { kicker?: string; title: string; lede?: string; action?: React.ReactNode }) {
  return (
    <header className="page-head">
      <div>
        {kicker && <div className="kicker">{kicker}</div>}
        <h1>{title}</h1>
        {lede && <p className="muted">{lede}</p>}
      </div>
      {action}
    </header>
  );
}

export function Field({ label, children }: { label: string; children: React.ReactNode }) {
  return (
    <label className="field">
      <span>{label}</span>
      {children}
    </label>
  );
}

export function Swatches({ value, onChange }: { value: string; onChange: (color: string) => void }) {
  return (
    <div className="swatches">
      {SWATCHES.map((color) => (
        <button type="button" key={color} className={color === value ? "swatch on" : "swatch"} style={{ background: color }} aria-label={color} onClick={() => onChange(color)} />
      ))}
    </div>
  );
}

export function Empty({ title, children }: { title: string; children?: React.ReactNode }) {
  return (
    <div className="empty">
      <strong>{title}</strong>
      {children && <p>{children}</p>}
    </div>
  );
}

export function Modal({ title, onClose, children }: { title: string; onClose: () => void; children: React.ReactNode }) {
  useEffect(() => {
    function onKey(event: KeyboardEvent) {
      if (event.key === "Escape") onClose();
    }
    window.addEventListener("keydown", onKey);
    return () => window.removeEventListener("keydown", onKey);
  }, [onClose]);
  return (
    <div className="modal-back" onMouseDown={onClose}>
      <div className="modal" role="dialog" aria-modal="true" aria-label={title} onMouseDown={(event) => event.stopPropagation()}>
        <header>
          <h2>{title}</h2>
          <button type="button" className="icon-btn" onClick={onClose} aria-label="Close">×</button>
        </header>
        {children}
      </div>
    </div>
  );
}
