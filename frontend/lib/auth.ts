import axios from "axios";
import { Sesion } from "./session";

const AUTH_BASE =
  (process.env.NEXT_PUBLIC_API_URL || "http://localhost:8080/api/nomina")
    .replace(/\/api\/nomina\/?$/, "") + "/api/auth";

export async function login(
  username: string,
  password: string
): Promise<Sesion> {
  const res = await axios.post(`${AUTH_BASE}/login`, { username, password });
  return res.data as Sesion;
}