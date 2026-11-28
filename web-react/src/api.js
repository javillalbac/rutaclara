// Cliente de la API REST. La dirección se puede cambiar con la variable VITE_API_URL.
const BASE = import.meta.env.VITE_API_URL ?? 'http://localhost:8080/api';
const CLAVE_SESION = 'rutaclara.sesion';

export function leerSesion() {
  try {
    return JSON.parse(sessionStorage.getItem(CLAVE_SESION));
  } catch {
    return null;
  }
}

export function guardarSesion(sesion) {
  if (sesion) sessionStorage.setItem(CLAVE_SESION, JSON.stringify(sesion));
  else sessionStorage.removeItem(CLAVE_SESION);
}

/** Arma un texto legible con el error que devuelve la API. */
export function mensajeDeError(cuerpo, estado) {
  const campos = Object.entries(cuerpo?.campos ?? {}).map(([campo, texto]) => `${campo}: ${texto}`);
  const base = cuerpo?.error ?? `Error ${estado}`;
  return campos.length ? `${base}. ${campos.join(' · ')}` : base;
}

/** Hace una petición, adjunta el token y convierte los errores en excepciones. */
export async function api(ruta, { method = 'GET', body } = {}) {
  const token = leerSesion()?.token;
  let respuesta;
  try {
    respuesta = await fetch(BASE + ruta, {
      method,
      headers: {
        ...(body && { 'Content-Type': 'application/json' }),
        ...(token && { Authorization: `Bearer ${token}` }),
      },
      body: body && JSON.stringify(body),
    });
  } catch {
    throw new Error('No hay conexión con el servidor.');
  }
  if (respuesta.status === 204) return null;
  const cuerpo = await respuesta.json().catch(() => null);
  if (!respuesta.ok) {
    if (respuesta.status === 401 && token) window.dispatchEvent(new Event('sesion-vencida'));
    throw new Error(mensajeDeError(cuerpo, respuesta.status));
  }
  return cuerpo;
}
