import { borrarSesion, leerSesion } from './sesion.js'

const API = '/api'

export const EVENTO_SESION_CADUCADA = 'geoadopt:sesion-caducada'

async function peticion(ruta, { conSesion = false, ...opciones } = {}) {
  const headers = { 'Content-Type': 'application/json' }
  if (conSesion) headers.Authorization = `Bearer ${leerSesion()?.token}`

  let respuesta
  try {
    respuesta = await fetch(`${API}${ruta}`, { ...opciones, headers })
  } catch {
    throw new Error('No se puede conectar con el servidor')
  }

  if (!respuesta.ok) {
    const cuerpo = await respuesta.json().catch(() => ({}))
    if (conSesion && respuesta.status === 401) {
      borrarSesion()
      window.dispatchEvent(new Event(EVENTO_SESION_CADUCADA))
    }
    throw new Error(cuerpo.error || `Error ${respuesta.status} del servidor`)
  }
  return respuesta.json()
}

export function obtenerEstado() {
  return peticion('/estado')
}

export function iniciarSesion(email, password) {
  return peticion('/auth/login', { method: 'POST', body: JSON.stringify({ email, password }) })
}

export function listarReportes(estado) {
  const filtro = estado ? `?estado=${encodeURIComponent(estado)}` : ''
  return peticion(`/reportes${filtro}`, { conSesion: true })
}
