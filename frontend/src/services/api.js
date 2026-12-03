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
