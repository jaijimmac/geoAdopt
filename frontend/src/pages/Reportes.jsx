import { useEffect, useState } from 'react'
import Button from '../components/Button.jsx'
import ReporteCard, { ESTADOS_REPORTE } from '../components/ReporteCard.jsx'
import Select from '../components/Select.jsx'
import { listarReportes } from '../services/api.js'

const TITULOS = {
  usuario: 'Mis reportes',
  refugio: 'Reportes de mi refugio',
  admin: 'Todos los reportes',
}

const OPCIONES_ESTADO = Object.entries(ESTADOS_REPORTE).map(([valor, { texto }]) => ({ valor, texto }))

export default function Reportes({ usuario }) {
  const [estado, setEstado] = useState('')
  const [intento, setIntento] = useState(0)
  const [resultado, setResultado] = useState({ cargando: true })

  useEffect(() => {
    let vigente = true
    setResultado({ cargando: true })
    listarReportes(estado)
      .then((reportes) => vigente && setResultado({ reportes }))
      .catch((error) => vigente && setResultado({ error: error.message }))
    return () => {
      vigente = false
    }
  }, [estado, intento])

  const { cargando, error, reportes } = resultado

  return (
    <section>
      <div className="flex flex-wrap items-end justify-between gap-6">
        <h1 className="text-4xl font-bold">{TITULOS[usuario.rol] ?? 'Reportes'}</h1>
        <Select
          className="w-full sm:w-64"
          etiqueta="Estado"
          placeholder="Todos"
          opciones={OPCIONES_ESTADO}
          value={estado}
          onChange={(e) => setEstado(e.target.value)}
        />
      </div>

      <div className="mt-8" aria-live="polite" aria-busy={Boolean(cargando)}>
        {cargando && <p className="text-gris">Cargando reportes…</p>}

        {error && (
          <div className="flex flex-col items-start gap-4 rounded-lg bg-error/10 px-4 py-4 text-sm text-error" role="alert">
            {error}
            <Button variante="contorno" tamano="sm" onClick={() => setIntento(intento + 1)}>
              Reintentar
            </Button>
          </div>
        )}

        {reportes?.length === 0 && (
          <p className="text-gris">{estado ? 'No hay reportes en ese estado.' : 'Todavía no hay reportes.'}</p>
        )}

        {reportes?.length > 0 && (
          <div className="grid gap-6 sm:grid-cols-2 lg:grid-cols-3">
            {reportes.map((reporte) => (
              <ReporteCard key={reporte.id} reporte={reporte} />
            ))}
          </div>
        )}
      </div>
    </section>
  )
}
