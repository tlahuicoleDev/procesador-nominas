"use client";

import { useAuth } from "../context/AuthContext";
import { useRouter } from "next/navigation";

export function AppHeader() {
  const { sesion, logout } = useAuth();
  const router = useRouter();

  // Si no hay sesión (ej. en la pantalla de login), no mostramos el header
  if (!sesion) return null;

  return (
    <header className="bg-usebeq-marino text-white shadow-md">
      <div className="max-w-6xl mx-auto px-4 h-16 flex items-center justify-between">
        <div className="flex items-center gap-6">
          <span className="text-xl font-bold tracking-widest text-white">
            USEBEQ
          </span>
          <nav className="hidden md:flex gap-4">
            <button onClick={() => router.push("/")} className="hover:text-usebeq-amarillo transition-colors">
              Nóminas
            </button>
            {sesion.rol === "ADMIN" && (
              <>
                <button onClick={() => router.push("/admin/usuarios")} className="hover:text-usebeq-amarillo transition-colors">
                  Usuarios
                </button>
                <button onClick={() => router.push("/admin/catalogos")} className="hover:text-usebeq-amarillo transition-colors">
                  Catálogos
                </button>
              </>
            )}
          </nav>
        </div>

        <div className="flex items-center gap-4">
          <div className="text-right hidden sm:block">
            <p className="text-sm font-medium">{sesion.nombreCompleto}</p>
            <p className="text-xs text-usebeq-azul-claro">{sesion.rol}</p>
          </div>
          <button
            onClick={logout}
            className="px-3 py-1.5 text-sm bg-usebeq-azul-medio hover:bg-usebeq-amarillo hover:text-usebeq-marino transition-colors rounded font-medium"
          >
            Salir
          </button>
        </div>
      </div>
    </header>
  );
}