"use client";

import { useEffect, useRef } from "react";

const TOOLBAR = [
  [{ font: [] }, { size: ["small", false, "large", "huge"] }],
  ["bold", "italic", "underline", "strike"],
  [{ script: "sub" }, { script: "super" }],
  [{ color: [] }, { background: [] }],
  [{ header: [1, 2, 3, false] }],
  [{ list: "ordered" }, { list: "bullet" }, { indent: "-1" }, { indent: "+1" }],
  [{ align: [] }],
  ["blockquote", "link", "clean"],
];

export function Editor({ initial, readOnly, onChange }: { initial: string; readOnly?: boolean; onChange: (json: string) => void }) {
  const frame = useRef<HTMLDivElement>(null);
  const onChangeRef = useRef(onChange);
  const initialRef = useRef(initial);
  onChangeRef.current = onChange;

  useEffect(() => {
    const frameEl = frame.current;
    if (!frameEl) return;
    let cancelled = false;
    let editor: { setContents: (ops: unknown, source?: string) => void; on: (event: string, handler: () => void) => void; getContents: () => { ops: unknown } } | null = null;
    (async () => {
      const Quill = (await import("quill")).default;
      await import("quill/dist/quill.snow.css");
      if (cancelled || !frameEl) return;
      frameEl.replaceChildren();
      const el = document.createElement("div");
      frameEl.appendChild(el);
      editor = new Quill(el, {
        theme: "snow",
        readOnly: Boolean(readOnly),
        placeholder: readOnly ? "" : "Start the page…",
        modules: { toolbar: readOnly ? false : TOOLBAR },
      });
      try {
        const ops = JSON.parse(initialRef.current || "[{\"insert\":\"\\n\"}]");
        editor.setContents(ops, "silent");
      } catch {
        editor.setContents([{ insert: "\n" }], "silent");
      }
      if (!readOnly) {
        editor.on("text-change", () => {
          onChangeRef.current(JSON.stringify(editor?.getContents().ops ?? [{ insert: "\n" }]));
        });
      }
    })();
    return () => {
      cancelled = true;
      frameEl.replaceChildren();
    };
  }, [readOnly]);

  return <div ref={frame} />;
}
