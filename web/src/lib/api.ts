"use client";

import { useCallback, useEffect, useState } from "react";

export function messageOf(error: unknown) {
  return error instanceof Error ? error.message : "Something went wrong";
}

export async function api<T>(path: string, options: RequestInit = {}, redirect = true): Promise<T> {
  const headers = new Headers(options.headers);
  if (options.body && !headers.has("Content-Type")) headers.set("Content-Type", "application/json");
  if (typeof window !== "undefined") {
    const token = localStorage.getItem("atrium.token");
    if (token) headers.set("Authorization", `Bearer ${token}`);
  }
  let response: Response;
  try {
    response = await fetch(`/backend${path}`, { ...options, headers });
  } catch {
    throw new Error("The school server is not running. Start it on port 8080.");
  }
  const text = await response.text();
  let data: unknown = null;
  if (text) {
    try {
      data = JSON.parse(text);
    } catch {
      data = { error: text.slice(0, 180) };
    }
  }
  const errorText =
    data && typeof data === "object" && "error" in data && typeof (data as { error: unknown }).error === "string"
      ? (data as { error: string }).error
      : null;
  if (response.status === 401 && redirect && typeof window !== "undefined") {
    localStorage.removeItem("atrium.token");
    localStorage.removeItem("atrium.user");
    if (window.location.pathname !== "/") window.location.assign("/");
  }
  if (!response.ok) throw new Error(errorText || "Request failed");
  return data as T;
}

export function useLoad<T>(path: string) {
  const [data, setData] = useState<T | null>(null);
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(true);

  const reload = useCallback(async () => {
    setLoading(true);
    setError("");
    try {
      const next = await api<T>(path);
      setData(next);
      return next;
    } catch (error) {
      setError(messageOf(error));
      throw error;
    } finally {
      setLoading(false);
    }
  }, [path]);

  useEffect(() => {
    let live = true;
    setLoading(true);
    api<T>(path)
      .then((next) => {
        if (live) setData(next);
      })
      .catch((error: unknown) => {
        if (live) setError(messageOf(error));
      })
      .finally(() => {
        if (live) setLoading(false);
      });
    return () => {
      live = false;
    };
  }, [path]);

  return { data, error, loading, reload, setData };
}
