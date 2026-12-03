import { useEffect, useState } from 'react'
import { obtenerEstado } from '../services/api.js'

/**
 * Indicador pequeño que llama a GET /api/estado y muestra si el
 * backend y la base de datos responden.
 */
export default function EstadoServidor() {
  const [estado, setEstado] = useState({ cargando: true })

  useEffect(() => {
    obtenerEstado()
      .then((datos) => setEstado({ ok: datos.ok, baseDatos: datos.baseDatos }))
      .catch(() => setEstado({ ok: false }))
  }, [])

  let texto = 'Comprobando servidor…'
  let color = 'bg-gris'
  if (!estado.cargando) {
    if (!estado.ok) {
      texto = 'API sin conexión'
      color = 'bg-error'
    } else if (estado.baseDatos !== 'conectada') {
      texto = 'API activa · BD sin conexión'
      color = 'bg-amber-500'
    } else {
      texto = 'API y BD activas'
      color = 'bg-exito'
    }
  }

  return (
    <p className="flex items-center gap-2 text-xs text-gris" role="status">
      <span className={`h-2.5 w-2.5 rounded-full ${color}`} aria-hidden="true" />
      {texto}
    </p>
  )
}
