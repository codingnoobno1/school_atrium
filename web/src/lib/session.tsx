"use client";

import { createContext, useCallback, useContext, useEffect, useMemo, useState } from "react";
import { api } from "@/lib/api";
import type { AuthResponse, RegisterBody, User } from "@/lib/types";

type SessionValue = {
  user: User | null;
  ready: boolean;
  login: (email: string, password: string) => Promise<void>;
  register: (body: RegisterBody) => Promise<void>;
  logout: () => void;
};

const SessionContext = createContext<SessionValue | null>(null);

function store(res: AuthResponse) {
  localStorage.setItem("atrium.token", res.token);
  localStorage.setItem("atrium.user", JSON.stringify(res.user));
}

export function SessionProvider({ children }: { children: React.ReactNode }) {
  const [user, setUser] = useState<User | null>(null);
  const [ready, setReady] = useState(false);

  useEffect(() => {
    const raw = localStorage.getItem("atrium.user");
    if (raw) {
      try {
        setUser(JSON.parse(raw) as User);
      } catch {
        localStorage.removeItem("atrium.user");
        localStorage.removeItem("atrium.token");
      }
    }
    setReady(true);
  }, []);

  const login = useCallback(async (email: string, password: string) => {
    const res = await api<AuthResponse>("/api/auth/login", {
      method: "POST",
      body: JSON.stringify({ email, password }),
    }, false);
    store(res);
    setUser(res.user);
  }, []);

  const register = useCallback(async (body: RegisterBody) => {
    const res = await api<AuthResponse>("/api/auth/register", {
      method: "POST",
      body: JSON.stringify(body),
    }, false);
    store(res);
    setUser(res.user);
  }, []);

  const logout = useCallback(() => {
    localStorage.removeItem("atrium.token");
    localStorage.removeItem("atrium.user");
    setUser(null);
  }, []);

  const value = useMemo(() => ({ user, ready, login, register, logout }), [user, ready, login, register, logout]);
  return <SessionContext.Provider value={value}>{children}</SessionContext.Provider>;
}

export function useSession() {
  const value = useContext(SessionContext);
  if (!value) throw new Error("Session missing");
  return value;
}
