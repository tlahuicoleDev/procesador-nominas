"use client";

import { useEffect, useState } from "react";
import { RequireAuth } from "../../components/RequireAuth";
import { useAuth } from "../../context/AuthContext";
import {
  Cct,
  Deduccion,
  Percepcion,
  TipoNomina,
  cctApi,
  deduccionesApi,
  percepcionesApi,
  tiposNominaApi,
} from "../../../lib/catalogos";

type Tab = "tipos" | "cct" | "percepciones" | "deducciones";

function AdminCatalogosInner() {
  const { logout, sesion } = useAuth();
  const [tab, setTab] = useState<Tab>("tipos");
  const [error, setError] = useState<string | null>(null);
  const [success, setSuccess] = useState<string | null>(null);

  return (
    <main className="min-h-screen bg-usebeq-fondo p-8">
      <div className="max-w-6xl mx-auto">
        <div className="flex gap-2 mb-4">
          {(["tipos", "cct", "percepciones", "deducciones"] as Tab[]).map((t) => (
            <button
              key={t}
              onClick={() => { setTab(t); setError(null); setSuccess(null); }}
              className={`px-3 py-1.5 rounded text-sm font-medium ${
                tab === t ? "bg-blue-600 text-white" : "bg-white text-gray-700"
              }`}
            >
              {t === "tipos"
                ? "Tipos de nómina"
                : t === "cct"
                ? "CCT"
                : t === "percepciones"
                ? "Percepciones"
                : "Deducciones"}
            </button>
          ))}
        </div>

        {success && <p className="text-green-600 mb-3">{success}</p>}
        {error && <p className="text-red-600 mb-3">{error}</p>}

        {tab === "tipos" && (
          <TiposNominaTab onError={setError} onSuccess={setSuccess} />
        )}
        {tab === "cct" && <CctTab onError={setError} onSuccess={setSuccess} />}
        {tab === "percepciones" && (
          <PercepcionesTab onError={setError} onSuccess={setSuccess} />
        )}
        {tab === "deducciones" && (
          <DeduccionesTab onError={setError} onSuccess={setSuccess} />
        )}
      </div>
    </main>
  );
}

type TabProps = {
  onError: (m: string | null) => void;
  onSuccess: (m: string | null) => void;
};

// ---------- Tipos de nómina ----------
function TiposNominaTab({ onError, onSuccess }: TabProps) {
  const [items, setItems] = useState<TipoNomina[]>([]);
  const [edit, setEdit] = useState<TipoNomina | null>(null);

  const cargar = async () => {
    try { setItems(await tiposNominaApi.listar()); }
    catch (e: any) { onError(e?.response?.data || "Error al cargar"); }
  };
  useEffect(() => { cargar(); }, []);

  const nuevo = () => {
    setEdit({
      tipoNominaKey: 0,
      cveTipo: "", codPagoExcel: "", descTipoNom: "", ctaCxp: "",
      cveBeneficiario: "", nup: "", tipoff: "", cff: "",
    });
  };

  const guardar = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!edit) return;
    try {
      if (edit.tipoNominaKey === 0) {
        const { tipoNominaKey, ...data } = edit;
        await tiposNominaApi.crear(data);
        onSuccess("Tipo creado");
      } else {
        await tiposNominaApi.actualizar(edit.tipoNominaKey, edit);
        onSuccess("Tipo actualizado");
      }
      setEdit(null);
      cargar();
    } catch (e: any) { onError(e?.response?.data || "Error al guardar"); }
  };

  const eliminar = async (id: number) => {
    if (!confirm("¿Eliminar? Puede romper procesamientos si está en uso.")) return;
    try { await tiposNominaApi.eliminar(id); cargar(); onSuccess("Eliminado"); }
    catch { onError("Error al eliminar"); }
  };

  return (
    <div className="bg-white shadow rounded-lg p-4">
      <button onClick={nuevo} className="mb-3 px-3 py-1.5 bg-usebeq-marino text-white text-sm rounded">
        + Nuevo tipo
      </button>
      <div className="overflow-x-auto">
        <table className="w-full text-xs">
          <thead className="bg-gray-200 uppercase text-gray-600">
            <tr>
              <th className="px-2 py-1 text-left">Cve</th>
              <th className="px-2 py-1 text-left">Cod pago</th>
              <th className="px-2 py-1 text-left">Descripción</th>
              <th className="px-2 py-1 text-left">Cta CxP</th>
              <th className="px-2 py-1 text-left">Benef</th>
              <th className="px-2 py-1 text-left">NUP</th>
              <th className="px-2 py-1 text-left">Tipo FF</th>
              <th className="px-2 py-1 text-left">CFF</th>
              <th className="px-2 py-1"></th>
            </tr>
          </thead>
          <tbody className="divide-y divide-gray-200">
            {items.map((t) => (
              <tr key={t.tipoNominaKey}>
                <td className="px-2 py-1">{t.cveTipo}</td>
                <td className="px-2 py-1">{t.codPagoExcel}</td>
                <td className="px-2 py-1">{t.descTipoNom}</td>
                <td className="px-2 py-1">{t.ctaCxp}</td>
                <td className="px-2 py-1">{t.cveBeneficiario}</td>
                <td className="px-2 py-1">{t.nup}</td>
                <td className="px-2 py-1">{t.tipoff}</td>
                <td className="px-2 py-1">{t.cff}</td>
                <td className="px-2 py-1 text-right space-x-1">
                  <button onClick={() => setEdit(t)} className="px-2 py-0.5 bg-blue-500 text-white rounded">Editar</button>
                  <button onClick={() => eliminar(t.tipoNominaKey)} className="px-2 py-0.5 bg-red-600 text-white rounded">Eliminar</button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      {edit && (
        <form onSubmit={guardar} className="mt-4 p-3 border-t grid grid-cols-2 md:grid-cols-4 gap-2">
          {[
            ["cveTipo", "Cve tipo"],
            ["codPagoExcel", "Cod pago Excel"],
            ["descTipoNom", "Descripción"],
            ["ctaCxp", "Cta CxP"],
            ["cveBeneficiario", "Cve beneficiario"],
            ["nup", "NUP"],
            ["tipoff", "Tipo FF"],
            ["cff", "CFF"],
          ].map(([k, label]) => (
            <div key={k}>
              <label className="block text-xs text-gray-600 mb-0.5">{label}</label>
              <input
                value={(edit as any)[k] ?? ""}
                onChange={(e) => setEdit({ ...edit, [k]: e.target.value } as TipoNomina)}
                className="w-full border rounded px-2 py-1 text-xs"
              />
            </div>
          ))}
          <div className="col-span-full flex justify-end gap-2 mt-2">
            <button type="button" onClick={() => setEdit(null)} className="px-3 py-1 bg-gray-200 rounded text-xs">Cancelar</button>
            <button type="submit" className="px-3 py-1 bg-usebeq-marino text-white rounded text-xs">Guardar</button>
          </div>
        </form>
      )}
    </div>
  );
}

// ---------- CCT ----------
function CctTab({ onError, onSuccess }: TabProps) {
  const [items, setItems] = useState<Cct[]>([]);
  const [edit, setEdit] = useState<Cct | null>(null);
  const [q, setQ] = useState("");

  const cargar = async () => {
    try { setItems(await cctApi.listar()); }
    catch (e: any) { onError(e?.response?.data || "Error al cargar"); }
  };
  useEffect(() => { cargar(); }, []);

  const vacio: Cct = {
    id: 0, cveCct: "", descCct: "", nue: "", nup: "",
    seg01: "", seg02: "", seg03: "", seg04: "", seg05: "",
    seg06: "", seg07: "", seg08: "", seg09: "", seg10: "",
    seg11: "", seg12: "", seg13: "", seg14: "", seg15: "",
  };

  const guardar = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!edit) return;
    try {
      if (edit.id === 0) {
        const { id, ...data } = edit;
        await cctApi.crear(data);
        onSuccess("CCT creado");
      } else {
        await cctApi.actualizar(edit.id, edit);
        onSuccess("CCT actualizado");
      }
      setEdit(null);
      cargar();
    } catch (e: any) { onError(e?.response?.data || "Error al guardar"); }
  };

  const eliminar = async (id: number) => {
    if (!confirm("¿Eliminar? Puede romper procesamientos si está en uso.")) return;
    try { await cctApi.eliminar(id); cargar(); onSuccess("Eliminado"); }
    catch { onError("Error al eliminar"); }
  };

  const filtrados = items.filter((c) =>
    [c.cveCct, c.descCct].some((v) => (v ?? "").toLowerCase().includes(q.toLowerCase()))
  );

  return (
    <div className="bg-white shadow rounded-lg p-4">
      <div className="flex justify-between mb-3 gap-2">
        <input
          value={q}
          onChange={(e) => setQ(e.target.value)}
          placeholder="Buscar..."
          className="border rounded px-2 py-1 text-sm w-64"
        />
        <button onClick={() => setEdit({ ...vacio })} className="px-3 py-1.5 bg-blue-600 text-white text-sm rounded">
          + Nuevo CCT
        </button>
      </div>
      <div className="overflow-x-auto">
        <table className="w-full text-xs">
          <thead className="bg-gray-200 uppercase text-gray-600">
            <tr>
              <th className="px-2 py-1 text-left">Cve CCT</th>
              <th className="px-2 py-1 text-left">Descripción</th>
              <th className="px-2 py-1 text-left">NUE</th>
              <th className="px-2 py-1 text-left">NUP</th>
              <th className="px-2 py-1"></th>
            </tr>
          </thead>
          <tbody className="divide-y divide-gray-200">
            {filtrados.map((c) => (
              <tr key={c.id}>
                <td className="px-2 py-1">{c.cveCct}</td>
                <td className="px-2 py-1">{c.descCct}</td>
                <td className="px-2 py-1">{c.nue}</td>
                <td className="px-2 py-1">{c.nup}</td>
                <td className="px-2 py-1 text-right space-x-1">
                  <button onClick={() => setEdit(c)} className="px-2 py-0.5 bg-blue-500 text-white rounded">Editar</button>
                  <button onClick={() => eliminar(c.id)} className="px-2 py-0.5 bg-red-600 text-white rounded">Eliminar</button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      {edit && (
        <form onSubmit={guardar} className="mt-4 p-3 border-t grid grid-cols-2 md:grid-cols-4 gap-2">
          {[
            ["cveCct", "Cve CCT"],
            ["descCct", "Descripción"],
            ["nue", "NUE"],
            ["nup", "NUP"],
            ["seg01","seg01"],["seg02","seg02"],["seg03","seg03"],["seg04","seg04"],
            ["seg05","seg05"],["seg06","seg06"],["seg07","seg07"],["seg08","seg08"],
            ["seg09","seg09"],["seg10","seg10"],["seg11","seg11"],["seg12","seg12"],
            ["seg13","seg13"],["seg14","seg14"],["seg15","seg15"],
          ].map(([k, label]) => (
            <div key={k}>
              <label className="block text-xs text-gray-600 mb-0.5">{label}</label>
              <input
                value={(edit as any)[k] ?? ""}
                onChange={(e) => setEdit({ ...edit, [k]: e.target.value } as Cct)}
                className="w-full border rounded px-2 py-1 text-xs"
              />
            </div>
          ))}
          <div className="col-span-full flex justify-end gap-2 mt-2">
            <button type="button" onClick={() => setEdit(null)} className="px-3 py-1 bg-gray-200 rounded text-xs">Cancelar</button>
            <button type="submit" className="px-3 py-1 bg-usebeq-marino text-white rounded text-xs">Guardar</button>
          </div>
        </form>
      )}
    </div>
  );
}

// ---------- Percepciones ----------
function PercepcionesTab({ onError, onSuccess }: TabProps) {
  const [items, setItems] = useState<Percepcion[]>([]);
  const [edit, setEdit] = useState<Percepcion | null>(null);
  const [q, setQ] = useState("");

  const cargar = async () => {
    try { setItems(await percepcionesApi.listar()); }
    catch (e: any) { onError(e?.response?.data || "Error al cargar"); }
  };
  useEffect(() => { cargar(); }, []);

  const vacio: Percepcion = {
    id: 0, cveConcepto: "", descConcepto: "", nue: "", nup: "",
    seg01: "", seg02: "", seg03: "", seg04: "", seg05: "",
  };

  const guardar = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!edit) return;
     try {
      if (edit.id === 0) {
        const { id, ...data } = edit;
        await percepcionesApi.crear(data);
        onSuccess("Percepción creada");
      } else {
        await percepcionesApi.actualizar(edit.id, edit);
        onSuccess("Percepción actualizada");
      }
      setEdit(null);
      cargar();
    } catch (e: any) { onError(e?.response?.data || "Error al guardar"); }
  };

  const eliminar = async (id: number) => {
    if (!confirm("¿Eliminar? Puede romper procesamientos si está en uso.")) return;
    try { await percepcionesApi.eliminar(id); cargar(); onSuccess("Eliminado"); }
    catch { onError("Error al eliminar"); }
  };

  const filtrados = items.filter((p) =>
    [p.cveConcepto, p.descConcepto].some((v) => (v ?? "").toLowerCase().includes(q.toLowerCase()))
  );

  return (
    <div className="bg-white shadow rounded-lg p-4">
      <div className="flex justify-between mb-3 gap-2">
        <input value={q} onChange={(e) => setQ(e.target.value)}
          placeholder="Buscar..." className="border rounded px-2 py-1 text-sm w-64" />
        <button onClick={() => setEdit({ ...vacio })} className="px-3 py-1.5 bg-blue-600 text-white text-sm rounded">
          + Nueva percepción
        </button>
      </div>
      <div className="overflow-x-auto">
        <table className="w-full text-xs">
          <thead className="bg-gray-200 uppercase text-gray-600">
            <tr>
              <th className="px-2 py-1 text-left">Cve concepto</th>
              <th className="px-2 py-1 text-left">Descripción</th>
              <th className="px-2 py-1"></th>
            </tr>
          </thead>
          <tbody className="divide-y divide-gray-200">
            {filtrados.map((p) => (
              <tr key={p.id}>
                <td className="px-2 py-1">{p.cveConcepto}</td>
                <td className="px-2 py-1">{p.descConcepto}</td>
                <td className="px-2 py-1 text-right space-x-1">
                  <button onClick={() => setEdit(p)} className="px-2 py-0.5 bg-blue-500 text-white rounded">Editar</button>
                  <button onClick={() => eliminar(p.id)} className="px-2 py-0.5 bg-red-600 text-white rounded">Eliminar</button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      {edit && (
        <form onSubmit={guardar} className="mt-4 p-3 border-t grid grid-cols-2 md:grid-cols-4 gap-2">
          {[
            ["cveConcepto","Cve concepto"],["descConcepto","Descripción"],
            ["nue","NUE"],["nup","NUP"],
            ["seg01","seg01"],["seg02","seg02"],["seg03","seg03"],["seg04","seg04"],["seg05","seg05"],
          ].map(([k, label]) => (
            <div key={k}>
              <label className="block text-xs text-gray-600 mb-0.5">{label}</label>
              <input
                value={(edit as any)[k] ?? ""}
                onChange={(e) => setEdit({ ...edit, [k]: e.target.value } as Percepcion)}
                className="w-full border rounded px-2 py-1 text-xs"
              />
            </div>
          ))}
          <div className="col-span-full flex justify-end gap-2 mt-2">
            <button type="button" onClick={() => setEdit(null)} className="px-3 py-1 bg-gray-200 rounded text-xs">Cancelar</button>
            <button type="submit" className="px-3 py-1 bg-usebeq-marino text-white rounded text-xs">Guardar</button>
          </div>
        </form>
      )}
    </div>
  );
}

// ---------- Deducciones ----------
function DeduccionesTab({ onError, onSuccess }: TabProps) {
  const [items, setItems] = useState<Deduccion[]>([]);
  const [edit, setEdit] = useState<Deduccion | null>(null);
  const [q, setQ] = useState("");

  const cargar = async () => {
    try { setItems(await deduccionesApi.listar()); }
    catch (e: any) { onError(e?.response?.data || "Error al cargar"); }
  };
  useEffect(() => { cargar(); }, []);

  const vacio: Deduccion = {
    id: 0, cveConcepto: "", descConcepto: "", ctaCtble: "", auxiliar: "",
  };

  const guardar = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!edit) return;
    try {
      if (edit.id === 0) {
        const { id, ...data } = edit;
        await deduccionesApi.crear(data);
        onSuccess("Deducción creada");
      } else {
        await deduccionesApi.actualizar(edit.id, edit);
        onSuccess("Deducción actualizada");
      }
      setEdit(null);
      cargar();
    } catch (e: any) { onError(e?.response?.data || "Error al guardar"); }
  };

  const eliminar = async (id: number) => {
    if (!confirm("¿Eliminar? Puede romper procesamientos si está en uso.")) return;
    try { await deduccionesApi.eliminar(id); cargar(); onSuccess("Eliminado"); }
    catch { onError("Error al eliminar"); }
  };

  const filtrados = items.filter((d) =>
    [d.cveConcepto, d.descConcepto, d.ctaCtble].some((v) => (v ?? "").toLowerCase().includes(q.toLowerCase()))
  );

  return (
    <div className="bg-white shadow rounded-lg p-4">
      <div className="flex justify-between mb-3 gap-2">
        <input value={q} onChange={(e) => setQ(e.target.value)}
          placeholder="Buscar..." className="border rounded px-2 py-1 text-sm w-64" />
        <button onClick={() => setEdit({ ...vacio })} className="px-3 py-1.5 bg-blue-600 text-white text-sm rounded">
          + Nueva deducción
        </button>
      </div>
      <div className="overflow-x-auto">
        <table className="w-full text-xs">
          <thead className="bg-gray-200 uppercase text-gray-600">
            <tr>
              <th className="px-2 py-1 text-left">Cve concepto</th>
              <th className="px-2 py-1 text-left">Descripción</th>
              <th className="px-2 py-1 text-left">Cta contable</th>
              <th className="px-2 py-1 text-left">Auxiliar</th>
              <th className="px-2 py-1"></th>
            </tr>
          </thead>
          <tbody className="divide-y divide-gray-200">
            {filtrados.map((d) => (
              <tr key={d.id}>
                <td className="px-2 py-1">{d.cveConcepto}</td>
                <td className="px-2 py-1">{d.descConcepto}</td>
                <td className="px-2 py-1">{d.ctaCtble}</td>
                <td className="px-2 py-1">{d.auxiliar}</td>
                <td className="px-2 py-1 text-right space-x-1">
                  <button onClick={() => setEdit(d)} className="px-2 py-0.5 bg-blue-500 text-white rounded">Editar</button>
                  <button onClick={() => eliminar(d.id)} className="px-2 py-0.5 bg-red-600 text-white rounded">Eliminar</button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      {edit && (
        <form onSubmit={guardar} className="mt-4 p-3 border-t grid grid-cols-2 md:grid-cols-4 gap-2">
          {[
            ["cveConcepto","Cve concepto"],["descConcepto","Descripción"],
            ["ctaCtble","Cta contable"],["auxiliar","Auxiliar"],
          ].map(([k, label]) => (
            <div key={k}>
              <label className="block text-xs text-gray-600 mb-0.5">{label}</label>
              <input
                value={(edit as any)[k] ?? ""}
                onChange={(e) => setEdit({ ...edit, [k]: e.target.value } as Deduccion)}
                className="w-full border rounded px-2 py-1 text-xs"
              />
            </div>
          ))}
          <div className="col-span-full flex justify-end gap-2 mt-2">
            <button type="button" onClick={() => setEdit(null)} className="px-3 py-1 bg-gray-200 rounded text-xs">Cancelar</button>
            <button type="submit" className="px-3 py-1 bg-usebeq-marino text-white rounded text-xs">Guardar</button>
          </div>
        </form>
      )}
    </div>
  );
}

export default function AdminCatalogosPage() {
  return (
    <RequireAuth roles={["ADMIN"]}>
      <AdminCatalogosInner />
    </RequireAuth>
  );
}