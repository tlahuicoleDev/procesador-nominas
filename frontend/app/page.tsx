"use client";

import { useState, useEffect } from "react";
import { useDropzone } from "react-dropzone";
import { api } from "../lib/api";
import { useAuth } from "./context/AuthContext";
import { RequireAuth } from "./components/RequireAuth";

type ResumenNomina = {
  descripcionNomina: string;
  anio: number;
  quincena: number;
  totalPercepciones: number;
  totalDeducciones: number;
  neto: number;
  extraordinaria?: string; // "S" o "N"
};

const formatCurrency = (value: number) => {
  return new Intl.NumberFormat("en-US", {
    minimumFractionDigits: 2,
    maximumFractionDigits: 2,
  }).format(value);
};

// Calcular quincena actual
const getCurrentQuincena = () => {
  const today = new Date();
  const mes = today.getMonth() + 1;
  const dia = today.getDate();

  if (dia <= 15) {
    return (mes - 1) * 2 + 1;
  } else {
    return (mes - 1) * 2 + 2;
  }
};

function HomeInner() {
  const [file, setFile] = useState<File | null>(null);
  const [anio, setAnio] = useState<string>("");
  const [quincena, setQuincena] = useState<string>("");
  const [tipoNomina, setTipoNomina] = useState<"O" | "E">("O");
  const [loading, setLoading] = useState(false);
  const [resumen, setResumen] = useState<ResumenNomina[] | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [success, setSuccess] = useState<string | null>(null);

  const [historico, setHistorico] = useState<ResumenNomina[] | null>(null);
  const [historicoLoading, setHistoricoLoading] = useState(false);

  const { sesion, logout } = useAuth();
  const puedeCargar = sesion?.rol === "ADMIN" || sesion?.rol === "CARGA";

  // Calcular automáticamente al montar
  useEffect(() => {
    const today = new Date();
    setAnio(today.getFullYear().toString());
    setQuincena(getCurrentQuincena().toString());
  }, []);

  // Dropzone
  const { getRootProps, getInputProps, isDragActive } = useDropzone({
    accept: {
      "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet": [".xlsx"],
    },
    maxFiles: 1,
    onDrop: (acceptedFiles) => {
      setFile(acceptedFiles[0]);
      setError(null);
      setSuccess(null);
      setResumen(null);
      setHistorico(null);
    },
  });

  // Limpiar todo
  const handleClear = () => {
    setFile(null);
    setResumen(null);
    setHistorico(null);
    setError(null);
    setSuccess(null);
    setTipoNomina("O");
    const today = new Date();
    setAnio(today.getFullYear().toString());
    setQuincena(getCurrentQuincena().toString());
  };

  // Enviar archivo al backend
  const handleUpload = async () => {
    if (!file) return;
    setLoading(true);
    setError(null);
    setSuccess(null);

    const formData = new FormData();
    formData.append("file", file);
    formData.append("anio", anio);
    formData.append("quincena", quincena);
    formData.append("tipoNomina", tipoNomina);

    try {
      const response = await api.post(
        `/procesar-y-guardar`,
        formData,
        { headers: { "Content-Type": "multipart/form-data" } }
      );

      setResumen(response.data);
      setSuccess("Nómina procesada correctamente");
      setHistorico(null);
    } catch (err) {
      setError("Error al procesar el archivo. Revisa la consola o los logs del backend.");
      console.error(err);
    } finally {
      setLoading(false);
    }
  };

  // Consultar nóminas por año y quincena
  const handleConsultar = async () => {
    setHistoricoLoading(true);
    setError(null);
    setSuccess(null);

    try {
      const response = await api.get(
        `/consultar-por-quincena?anio=${anio}&quincena=${quincena}`
      );
      setHistorico(response.data);
      if (response.data.length === 0) {
        setSuccess("No se encontraron nóminas para esa quincena.");
      } else {
        setSuccess(`Se encontraron ${response.data.length} nómina(s) para esa quincena.`);
      }
    } catch (err) {
      setError("Error al consultar nóminas. Revisa el backend.");
      console.error(err);
    } finally {
      setHistoricoLoading(false);
    }
  };

  // Descargar ZIP de la quincena seleccionada
  const handleDownloadZipQuincena = async () => {
    try {
      const response = await api.post(
        `/descargar-por-quincena?anio=${anio}&quincena=${quincena}`,
        null,
        { responseType: "blob" }
      );

      const blob = new Blob([response.data], { type: "application/zip" });
      const url = window.URL.createObjectURL(blob);
      const link = document.createElement("a");
      link.href = url;
      link.setAttribute("download", `archivos_nomina_qna${quincena}.zip`);
      document.body.appendChild(link);
      link.click();
      document.body.removeChild(link);
    } catch (err) {
      console.error(err);
      setError("Error al descargar el ZIP de la quincena.");
    }
  };

  return (
    <main className="min-h-screen bg-usebeq-fondo p-8 flex flex-col items-center">
      {/* Formulario de consulta y carga (Año y Quincena visibles para todos) */}
      <div className="flex flex-wrap gap-4 mb-6 items-end bg-white p-4 rounded-lg shadow-sm w-full max-w-4xl">
        <div>
          <label className="block text-sm font-medium text-gray-700 mb-1">Año</label>
          <input
            type="number"
            value={anio}
            onChange={(e) => setAnio(e.target.value)}
            className="w-24 px-3 py-2 border rounded-md"
            placeholder="2026"
          />
        </div>
        <div>
          <label className="block text-sm font-medium text-gray-700 mb-1">Quincena</label>
          <input
            type="number"
            value={quincena}
            onChange={(e) => setQuincena(e.target.value)}
            className="w-24 px-3 py-2 border rounded-md"
            placeholder="16"
          />
        </div>
        
        {/* Solo el admin y carga ven el tipo de nómina */}
        {puedeCargar && (
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">Tipo (Carga)</label>
            <select
              value={tipoNomina}
              onChange={(e) => setTipoNomina(e.target.value as "O" | "E")}
              className="px-3 py-2 border rounded-md"
            >
              <option value="O">Ordinaria</option>
              <option value="E">Extraordinaria</option>
            </select>
          </div>
        )}

        <div className="flex gap-2">
          <button
            onClick={handleConsultar}
            className="px-4 py-2 bg-usebeq-azul-medio text-white rounded hover:bg-usebeq-marino transition-colors"
          >
            Consultar
          </button>
          {puedeCargar && (
            <button
              onClick={handleClear}
              className="px-4 py-2 bg-usebeq-magenta text-white rounded hover:bg-pink-700 transition-colors"
            >
              Limpiar
            </button>
          )}
        </div>
      </div>

      {/* Dropzone (Solo Admin y Carga) */}
      {puedeCargar && (
        <>
          <div
            {...getRootProps()}
            className={`w-full max-w-2xl h-32 border-2 border-dashed rounded-lg flex items-center justify-center cursor-pointer transition-colors ${
              isDragActive ? "border-blue-500 bg-blue-50" : "border-gray-300 bg-white"
            }`}
          >
            <input {...getInputProps()} />
            {file ? (
              <p className="text-green-600 font-medium">Archivo listo: {file.name}</p>
            ) : (
              <p className="text-gray-500">Arrastra tu archivo Excel aquí o haz clic para seleccionarlo</p>
            )}
          </div>

          {file && (
            <button
              onClick={handleUpload}
              disabled={loading}
              className="mt-4 px-6 py-2 bg-usebeq-marino text-white rounded hover:bg-usebeq-azul-medio disabled:opacity-50 transition-colors"
            >
              {loading ? "Procesando..." : "Procesar y Guardar Nómina"}
            </button>
          )}
        </>
      )}

      {/* Mensajes */}
      {success && <p className="mt-4 text-green-600 font-medium">{success}</p>}
      {error && <p className="mt-4 text-red-600 font-medium">{error}</p>}

      {/* Tabla de Resumen (después de procesar) */}
      {resumen && resumen.length > 0 && (
        <div className="mt-8 w-full max-w-4xl bg-white shadow-md rounded-lg overflow-hidden">
          <h2 className="text-lg font-bold p-4 bg-gray-50 border-b">Resumen de Nóminas Procesadas</h2>
          <table className="w-full text-left text-sm text-gray-700">
            <thead className="bg-gray-200 text-gray-600 uppercase font-bold">
              <tr>
                <th className="px-6 py-3">Tipo de Nómina</th>
                <th className="px-6 py-3 text-right">Percepciones</th>
                <th className="px-6 py-3 text-right">Deducciones</th>
                <th className="px-6 py-3 text-right">Neto</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-gray-200">
              {resumen.map((item, index) => (
                <tr key={index} className="hover:bg-gray-50">
                  <td className="px-6 py-4 font-medium">{item.descripcionNomina}</td>
                  <td className="px-6 py-4 text-right font-mono">{formatCurrency(item.totalPercepciones)}</td>
                  <td className="px-6 py-4 text-right font-mono">{formatCurrency(item.totalDeducciones)}</td>
                  <td className={`px-6 py-4 text-right font-mono font-bold ${item.neto >= 0 ? "text-green-600" : "text-red-600"}`}>
                    {formatCurrency(item.neto)}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {/* Botón de descarga de ZIP (después de procesar) */}
      {resumen && resumen.length > 0 && (
        <div className="mt-6">
          <button
            onClick={handleDownloadZipQuincena}
            className="px-6 py-2 bg-usebeq-amarillo text-usebeq-marino font-medium rounded hover:bg-yellow-500 transition-colors"
          >
            Descargar ZIP de Quincena {quincena}
          </button>
        </div>
      )}

      {/* Tabla de Histórico (después de consultar) */}
      {historico && historico.length > 0 && (
        <div className="mt-8 w-full max-w-4xl bg-white shadow-md rounded-lg overflow-hidden">
          <h2 className="text-lg font-bold p-4 bg-gray-50 border-b">Nóminas Existentes en la Quincena {quincena}</h2>
          <table className="w-full text-left text-sm text-gray-700">
            <thead className="bg-gray-200 text-gray-600 uppercase font-bold">
              <tr>
                <th className="px-6 py-3">Tipo de Nómina</th>
                <th className="px-6 py-3 text-right">Percepciones</th>
                <th className="px-6 py-3 text-right">Deducciones</th>
                <th className="px-6 py-3 text-right">Neto</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-gray-200">
              {historico.map((item, index) => (
                <tr key={index} className="hover:bg-gray-50">
                  <td className="px-6 py-4 font-medium">{item.descripcionNomina}</td>
                  <td className="px-6 py-4 text-right font-mono">{formatCurrency(item.totalPercepciones)}</td>
                  <td className="px-6 py-4 text-right font-mono">{formatCurrency(item.totalDeducciones)}</td>
                  <td className={`px-6 py-4 text-right font-mono font-bold ${item.neto >= 0 ? "text-green-600" : "text-red-600"}`}>
                    {formatCurrency(item.neto)}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {/* Botón de descarga ZIP (después de consultar) */}
      {historico && historico.length > 0 && (
        <div className="mt-6">
          <button
            onClick={handleDownloadZipQuincena}
            className="px-6 py-2 bg-green-600 text-white rounded hover:bg-green-700"
          >
            Descargar ZIP de Quincena {quincena}
          </button>
        </div>
      )}
    </main>
  );
}

export default function Home() {
  return (
    <RequireAuth roles={["ADMIN", "CARGA", "CONSULTA"]}>
      <HomeInner />
    </RequireAuth>
  );
}