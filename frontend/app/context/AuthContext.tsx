"use client";

import { createContext, useContext, useEffect, useState } from "react";
import { useRouter } from "next/navigation";
import { Sesion, leerSesion, guardarSesion, cerrarSesion as cerrarStorage } from "../../lib/session";
import { login as loginApi } from "../../lib/auth";

type AuthCtx = {
  sesion: Sesion | null;
  loading: boolean;
  login: (username: string, password: string) => Promise<Sesion>;
  logout: () => void;
};

const AuthContext = createContext<AuthCtx | null>(null);

export function AuthProvider({ children }: { children: React.ReactNode }) {
  const [sesion, setSesion] = useState<Sesion | null>(null);
  const [loading, setLoading] = useState(true);
  const router = useRouter();

  useEffect(() => {
    setSesion(leerSesion());
    setLoading(false);
  }, []);

  const login = async (username: string, password: string) => {
    const s = await loginApi(username, password);
    guardarSesion(s);
    setSesion(s);
    return s;
  };

  const logout = () => {
    cerrarStorage();
    setSesion(null);
    router.push("/login");
  };

  return (
    <AuthContext.Provider value={{ sesion, loading, login, logout }}>
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error("useAuth debe usarse dentro de AuthProvider");
  return ctx;
}