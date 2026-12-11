"use client";

import { useEffect } from "react";
import { useRouter } from "next/navigation";
import { useAuth } from "../context/AuthContext";

export function RequireAuth({
  children,
  roles,
}: {
  children: React.ReactNode;
  roles?: Array<"ADMIN" | "CARGA" | "CONSULTA">;
}) {
  const { sesion, loading } = useAuth();
  const router = useRouter();

  useEffect(() => {
    if (loading) return;
    if (!sesion) {
      router.push("/login");
      return;
    }
    if (roles && !roles.includes(sesion.rol)) {
      router.push("/");
    }
  }, [sesion, loading, roles, router]);

  if (loading || !sesion) return null;
  if (roles && !roles.includes(sesion.rol)) return null;

  return <>{children}</>;
}