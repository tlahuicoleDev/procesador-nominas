"use client";

import { useEffect, useState } from "react";
import { RequireAuth } from "../../components/RequireAuth";
import { useAuth } from "../../context/AuthContext";
import {
  UsuarioAdmin,
  listarUsuarios,
  crearUsuario,
  actualizarUsuario,
  resetPassword,
  desactivarUsuario,
} from "../../../lib/admin";

function AdminUsuariosInner() {
  const { logout, sesion } = useAuth();
  const [usuarios, setUsuarios] = useState<UsuarioAdmin[]>([]);
  const [error, setError] = useState<string | null>(null);
  const [success, setSuccess] = useState<string | null>(null);

  // Editar usuario
  const [editando, setEditando] = useState<UsuarioAdmin | null>(null);
  const [editForm, setEditForm] = useState({
    username: "",
    nombreCompleto: "",
    rol: "CONSULTA",
  });
  const esMiPropioUsuario = editando?.username === sesion?.username;

  // Formulario nuevo usuario
  const [nuevo, setNuevo] = useState({
    username: "",
    password: "",
    nombreCompleto: "",
    rol: "CONSULTA",
  });

  const cargar = async () => {
    try {
      setUsuarios(await listarUsuarios());
    } catch (e: any) {
      setError(e?.response?.data || "Error al cargar usuarios");
    }
  };

  useEffect(() => {
    cargar();
  }, []);

  const handleCrear = async (e: React.FormEvent) => {
    e.preventDefault();
    setError(null);
    setSuccess(null);
    try {
      await crearUsuario(nuevo);
      setSuccess("Usuario creado");
      setNuevo({ username: "", password: "", nombreCompleto: "", rol: "CONSULTA" });
      cargar();
    } catch (e: any) {
      setError(e?.response?.data || "Error al crear usuario");
    }
  };

  const handleToggleActivo = async (u: UsuarioAdmin) => {
    setError(null);
    setSuccess(null);
    try {
      if (u.activo) {
        await desactivarUsuario(u.id);
        setSuccess(`Usuario ${u.username} desactivado`);
      } else {
        await actualizarUsuario(u.id, { activo: true });
        setSuccess(`Usuario ${u.username} reactivado`);
      }
      cargar();
    } catch (e: any) {
      setError(e?.response?.data || "Error al actualizar");
    }
  };

  const handleReset = async (u: UsuarioAdmin) => {
    const nueva = prompt(`Nueva contraseña para ${u.username} (mín. 8 caracteres):`);
    if (!nueva) return;
    setError(null);
    setSuccess(null);
    try {
      await resetPassword(u.id, nueva);
      setSuccess(`Contraseña de ${u.username} actualizada`);
    } catch (e: any) {
      setError(e?.response?.data || "Error al resetear contraseña");
    }
  };

  const handleEditar = (u: UsuarioAdmin) => {
    setEditando(u);
    setEditForm({
      username: u.username,
      nombreCompleto: u.nombreCompleto,
      rol: u.rol,
    });
  };

  const handleGuardarEdicion = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!editando) return;
    setError(null);
    setSuccess(null);
    try {
      await actualizarUsuario(editando.id, editForm);
      setSuccess(`Usuario ${editForm.username} actualizado`);
      setEditando(null);
      cargar();
    } catch (e: any) {
      setError(e?.response?.data || "Error al actualizar usuario");
    }
  };

  return (
    <main className="min-h-screen bg-usebeq-fondo p-8">
      <div className="max-w-5xl mx-auto">
        {success && <p className="text-green-600 mb-3">{success}</p>}
        {error && <p className="text-red-600 mb-3">{error}</p>}

        {/* Alta de usuario */}
        <form
          onSubmit={handleCrear}
          className="bg-white p-4 rounded-lg shadow mb-6 grid grid-cols-1 md:grid-cols-5 gap-3 items-end"
        >
          <div>
            <label className="block text-xs font-medium text-gray-700 mb-1">Usuario</label>
            <input
              type="text"
              value={nuevo.username}
              onChange={(e) => setNuevo({ ...nuevo, username: e.target.value })}
              className="w-full px-2 py-1.5 border rounded text-sm"
              required
            />
          </div>
          <div>
            <label className="block text-xs font-medium text-gray-700 mb-1">Contraseña</label>
            <input
              type="password"
              value={nuevo.password}
              onChange={(e) => setNuevo({ ...nuevo, password: e.target.value })}
              className="w-full px-2 py-1.5 border rounded text-sm"
              minLength={8}
              required
            />
          </div>
          <div>
            <label className="block text-xs font-medium text-gray-700 mb-1">Nombre completo</label>
            <input
              type="text"
              value={nuevo.nombreCompleto}
              onChange={(e) => setNuevo({ ...nuevo, nombreCompleto: e.target.value })}
              className="w-full px-2 py-1.5 border rounded text-sm"
            />
          </div>
          <div>
            <label className="block text-xs font-medium text-gray-700 mb-1">Rol</label>
            <select
              value={nuevo.rol}
              onChange={(e) => setNuevo({ ...nuevo, rol: e.target.value })}
              className="w-full px-2 py-1.5 border rounded text-sm"
            >
              <option value="CONSULTA">CONSULTA</option>
              <option value="CARGA">CARGA</option>
              <option value="ADMIN">ADMIN</option>
            </select>
          </div>
          <button
            type="submit"
            className="px-4 py-1.5 bg-usebeq-marino text-white rounded hover:bg-usebeq-azul-medio text-sm transition-colors"
          >
            Crear
          </button>
        </form>

        {/* Tabla */}
        <div className="bg-white shadow rounded-lg overflow-hidden">
          <table className="w-full text-sm">
            <thead className="bg-gray-200 text-gray-600 uppercase text-xs">
              <tr>
                <th className="px-4 py-2 text-left">Usuario</th>
                <th className="px-4 py-2 text-left">Nombre</th>
                <th className="px-4 py-2 text-left">Rol</th>
                <th className="px-4 py-2 text-left">Activo</th>
                <th className="px-4 py-2 text-left">Creado</th>
                <th className="px-4 py-2 text-right">Acciones</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-gray-200">
              {usuarios.map((u) => (
                <tr key={u.id} className="hover:bg-gray-50">
                  <td className="px-4 py-2 font-medium">{u.username}</td>
                  <td className="px-4 py-2">{u.nombreCompleto}</td>
                  <td className="px-4 py-2">
                    <span className="px-2 py-0.5 bg-blue-100 text-blue-700 rounded text-xs font-bold">
                      {u.rol}
                    </span>
                  </td>
                  <td className="px-4 py-2">
                    {u.activo ? (
                      <span className="text-green-600 font-medium">Sí</span>
                    ) : (
                      <span className="text-red-600 font-medium">No</span>
                    )}
                  </td>
                  <td className="px-4 py-2 text-gray-500">
                    {new Date(u.fechaCreacion).toLocaleDateString()}
                  </td>
                  <td className="px-4 py-2 text-right space-x-2">
                    <button
                      onClick={() => handleReset(u)}
                      className="px-2 py-1 text-xs bg-yellow-500 text-white rounded hover:bg-yellow-600"
                    >
                      Reset pass
                    </button>
                    <button
                      onClick={() => handleToggleActivo(u)}
                      className={`px-2 py-1 text-xs rounded text-white ${
                        u.activo
                          ? "bg-red-600 hover:bg-red-700"
                          : "bg-green-600 hover:bg-green-700"
                      }`}
                    >
                      {u.activo ? "Desactivar" : "Reactivar"}
                    </button>
                    <button
                      onClick={() => handleEditar(u)}
                      className="px-2 py-1 text-xs bg-blue-500 text-white rounded hover:bg-blue-600"
                    >
                      Editar
                    </button>
                  </td>
                </tr>
              ))}
              {usuarios.length === 0 && (
                <tr>
                  <td colSpan={6} className="px-4 py-6 text-center text-gray-500">
                    No hay usuarios
                  </td>
                </tr>
              )}
            </tbody>
          </table>
        </div>
        
        {/* Modal de edición */}
        {editando && (
          <div className="fixed inset-0 bg-black bg-black/40 flex items-center justify-center z-50">
            <form
              onSubmit={handleGuardarEdicion}
              className="bg-white p-6 rounded-lg shadow-lg w-full max-w-md"
            >
              <h2 className="text-lg font-bold mb-4">Editar usuario</h2>

              <label className="block text-sm font-medium text-gray-700 mb-1">Usuario</label>
              <input
                type="text"
                value={editForm.username}
                onChange={(e) => setEditForm({ ...editForm, username: e.target.value })}
                className="w-full px-3 py-2 border rounded mb-3 disabled:bg-gray-100"
                disabled={esMiPropioUsuario}
                required
              />

              <label className="block text-sm font-medium text-gray-700 mb-1">Nombre completo</label>
              <input
                type="text"
                value={editForm.nombreCompleto}
                onChange={(e) => setEditForm({ ...editForm, nombreCompleto: e.target.value })}
                className="w-full px-3 py-2 border rounded mb-3"
              />

              <label className="block text-sm font-medium text-gray-700 mb-1">Rol</label>
              <select
                value={editForm.rol}
                onChange={(e) => setEditForm({ ...editForm, rol: e.target.value })}
                className="w-full px-3 py-2 border rounded mb-4"
              >
                <option value="CONSULTA">CONSULTA</option>
                <option value="CARGA">CARGA</option>
                <option value="ADMIN">ADMIN</option>
              </select>

              <div className="flex justify-end gap-2">
                <button
                  type="button"
                  onClick={() => setEditando(null)}
                  className="px-4 py-2 bg-gray-200 rounded hover:bg-gray-300"
                >
                  Cancelar
                </button>
                <button
                  type="submit"
                  className="px-4 py-2 bg-usebeq-marino text-white rounded hover:bg-usebeq-azul-medio transition-colors"
                >
                  Guardar
                </button>
              </div>
            </form>
          </div>
        )}
      </div>
    </main>
  );
}

export default function AdminUsuariosPage() {
  return (
    <RequireAuth roles={["ADMIN"]}>
      <AdminUsuariosInner />
    </RequireAuth>
  );
}