// Funciones para llamar al backend. En desarrollo, Vite redirige /api al
// servidor Spring Boot (ver vite.config.js), así que basta con rutas relativas.

async function peticion(ruta, opciones = {}) {
  const respuesta = await fetch(`/api${ruta}`, {
    headers: { 'Content-Type': 'application/json', ...opciones.headers },
    ...opciones,
  })
  if (!respuesta.ok) {
    const error = await respuesta.json().catch(() => ({}))
    throw new Error(error.mensaje || `Error ${respuesta.status}`)
  }
  return respuesta.json()
}

export function obtenerEstado() {
  return peticion('/estado')
}
