import axios from "axios";
import { getToken } from "./session";

const BASE =
  (process.env.NEXT_PUBLIC_API_URL || "http://localhost:8080/api/nomina")
    .replace(/\/api\/nomina\/?$/, "") + "/api/admin/catalogos";

function headers() {
  const t = getToken();
  return t ? { Authorization: `Bearer ${t}` } : {};
}

export type TipoNomina = {
  tipoNominaKey: number;
  cveTipo: string;
  codPagoExcel: string;
  descTipoNom: string;
  ctaCxp: string;
  cveBeneficiario: string;
  nup: string;
  tipoff: string;
  cff: string;
};

export type Cct = {
  id: number;
  cveCct: string;
  descCct: string;
  nue: string;
  nup: string;
  seg01: string; seg02: string; seg03: string; seg04: string; seg05: string;
  seg06: string; seg07: string; seg08: string; seg09: string; seg10: string;
  seg11: string; seg12: string; seg13: string; seg14: string; seg15: string;
};

export type Percepcion = {
  id: number;
  cveConcepto: string;
  descConcepto: string;
  nue: string; nup: string;
  seg01: string; seg02: string; seg03: string; seg04: string; seg05: string;
};

export type Deduccion = {
  id: number;
  cveConcepto: string;
  descConcepto: string;
  ctaCtble: string;
  auxiliar: string;
};

function crud<T>(path: string) {
  return {
    listar: async (): Promise<T[]> =>
      (await axios.get(`${BASE}/${path}`, { headers: headers() })).data,
    crear: async (data: Partial<T>): Promise<T> =>
      (await axios.post(`${BASE}/${path}`, data, { headers: headers() })).data,
    actualizar: async (id: number, data: Partial<T>): Promise<T> =>
      (await axios.put(`${BASE}/${path}/${id}`, data, { headers: headers() })).data,
    eliminar: async (id: number): Promise<void> => {
      await axios.delete(`${BASE}/${path}/${id}`, { headers: headers() });
    },
  };
}

// Para tipos de nómina, la PK es tipoNominaKey, no id
export const tiposNominaApi = {
  listar: async (): Promise<TipoNomina[]> =>
    (await axios.get(`${BASE}/tipos-nomina`, { headers: headers() })).data,
  crear: async (data: Partial<TipoNomina>): Promise<TipoNomina> =>
    (await axios.post(`${BASE}/tipos-nomina`, data, { headers: headers() })).data,
  actualizar: async (id: number, data: Partial<TipoNomina>): Promise<TipoNomina> =>
    (await axios.put(`${BASE}/tipos-nomina/${id}`, data, { headers: headers() })).data,
  eliminar: async (id: number): Promise<void> => {
    await axios.delete(`${BASE}/tipos-nomina/${id}`, { headers: headers() });
  },
};

export const cctApi = crud<Cct>("cct");
export const percepcionesApi = crud<Percepcion>("percepciones");
export const deduccionesApi = crud<Deduccion>("deducciones");