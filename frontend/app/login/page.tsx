"use client";

import { useState } from "react";
import { useRouter } from "next/navigation";
import { useAuth } from "../context/AuthContext";

export default function LoginPage() {
  const { login } = useAuth();
  const router = useRouter();
  const [username, setUsername] = useState("");
  const [password, setPassword] = useState("");
  const [error, setError] = useState<string | null>(null);
  const [loading, setLoading] = useState(false);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError(null);
    setLoading(true);
    try {
      const sesion = await login(username, password);
      if (sesion.rol === "ADMIN") router.push("/admin/usuarios");
      else router.push("/");
    } catch (err: any) {
      const msg = err?.response?.data || "Credenciales inválidas";
      setError(typeof msg === "string" ? msg : "Credenciales inválidas");
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="min-h-screen flex items-center justify-center bg-usebeq-fondo p-4">
      <form
        onSubmit={handleSubmit}
        className="bg-white p-8 rounded-xl shadow-xl w-full max-w-sm border-t-8 border-usebeq-marino"
      >
        <div className="text-center mb-8">
          <h1 className="text-2xl font-bold text-usebeq-marino tracking-wider">
            USEBEQ
          </h1>
          <p className="text-sm text-gray-500 mt-1">Procesador de Nóminas</p>
        </div>

        <label className="block text-sm font-medium text-usebeq-marino mb-1">
          Usuario
        </label>
        <input
          type="text"
          value={username}
          onChange={(e) => setUsername(e.target.value)}
          className="w-full px-3 py-2 border border-gray-300 rounded-md mb-4 focus:outline-none focus:ring-2 focus:ring-usebeq-azul-medio"
          required
          autoFocus
        />

        <label className="block text-sm font-medium text-usebeq-marino mb-1">
          Contraseña
        </label>
        <input
          type="password"
          value={password}
          onChange={(e) => setPassword(e.target.value)}
          className="w-full px-3 py-2 border border-gray-300 rounded-md mb-6 focus:outline-none focus:ring-2 focus:ring-usebeq-azul-medio"
          required
        />

        {error && (
          <p className="text-usebeq-magenta text-sm mb-4 text-center font-medium bg-pink-50 py-2 rounded">
            {error}
          </p>
        )}

        <button
          type="submit"
          disabled={loading}
          className="w-full bg-usebeq-marino text-white py-2.5 rounded-md hover:bg-usebeq-azul-medio transition-colors disabled:opacity-50 font-medium"
        >
          {loading ? "Entrando..." : "Iniciar Sesión"}
        </button>
      </form>
    </div>
  );
}