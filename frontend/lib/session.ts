export type Rol = "ADMIN" | "CARGA" | "CONSULTA";

export type Sesion = {
  token: string;
  username: string;
  nombreCompleto: string;
  rol: Rol;
};

const KEY = "nomina_sesion";

export function guardarSesion(s: Sesion) {
  localStorage.setItem(KEY, JSON.stringify(s));
}

export function leerSesion(): Sesion | null {
  if (typeof window === "undefined") return null;
  const raw = localStorage.getItem(KEY);
  if (!raw) return null;
  try {
    return JSON.parse(raw) as Sesion;
  } catch {
    return null;
  }
}

export function cerrarSesion() {
  localStorage.removeItem(KEY);
}

export function getToken(): string | null {
  return leerSesion()?.token ?? null;
}