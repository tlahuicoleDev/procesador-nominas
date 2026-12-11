import axios from "axios";
import { getToken } from "./session";

const BASE =
  (process.env.NEXT_PUBLIC_API_URL || "http://localhost:8080/api/nomina")
    .replace(/\/api\/nomina\/?$/, "") + "/api/admin";

function headers() {
  const t = getToken();
  return t ? { Authorization: `Bearer ${t}` } : {};
}

export type UsuarioAdmin = {
  id: number;
  username: string;
  nombreCompleto: string;
  rol: "ADMIN" | "CARGA" | "CONSULTA";
  activo: boolean;
  fechaCreacion: string;
};

export async function listarUsuarios(): Promise<UsuarioAdmin[]> {
  const res = await axios.get(`${BASE}/usuarios`, { headers: headers() });
  return res.data;
}

export async function crearUsuario(data: {
  username: string;
  password: string;
  nombreCompleto: string;
  rol: string;
}) {
  const res = await axios.post(`${BASE}/usuarios`, data, { headers: headers() });
  return res.data;
}

export async function actualizarUsuario(
  id: number,
  data: { username?: string; nombreCompleto?: string; rol?: string; activo?: boolean }
) {
  const res = await axios.put(`${BASE}/usuarios/${id}`, data, { headers: headers() });
  return res.data;
}

export async function resetPassword(id: number, nuevaPassword: string) {
  const res = await axios.post(
    `${BASE}/usuarios/${id}/reset-password`,
    { nuevaPassword },
    { headers: headers() }
  );
  return res.data;
}

export async function desactivarUsuario(id: number) {
  const res = await axios.delete(`${BASE}/usuarios/${id}`, { headers: headers() });
  return res.data;
}