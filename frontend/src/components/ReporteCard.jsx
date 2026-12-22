import { useState } from 'react'

export const ESTADOS_REPORTE = {
  enviado: { texto: 'Enviado', clase: 'bg-gris-claro text-oscuro' },
  asignado: { texto: 'Asignado', clase: 'bg-primario-claro text-primario-oscuro' },
  en_rescate: { texto: 'En rescate', clase: 'bg-amber-100 text-amber-800' },
  rescatado: { texto: 'Rescatado', clase: 'bg-green-100 text-exito' },
  cerrado: { texto: 'Cerrado', clase: 'bg-oscuro text-white' },
}

const FORMATO_FECHA = new Intl.DateTimeFormat('es-ES', { dateStyle: 'long' })

export default function ReporteCard({ reporte }) {
  const { id, especie, descripcion, estado, fecha, nombreRefugio, fotos } = reporte
  const [fotoRota, setFotoRota] = useState(false)
  const estadoInfo = ESTADOS_REPORTE[estado] ?? { texto: estado, clase: 'bg-gris-claro text-oscuro' }

  return (
    <article className="flex flex-col overflow-hidden rounded-2xl border border-gris-claro bg-fondo shadow-sm">
      <div className="relative aspect-[4/3] bg-primario-claro">
        {fotos[0] && !fotoRota ? (
          <img
            src={fotos[0]}
            alt={`Foto del reporte ${id}: ${especie}`}
            loading="lazy"
            className="h-full w-full object-cover"
            onError={() => setFotoRota(true)}
          />
        ) : (
          <div className="flex h-full items-center justify-center font-titulo text-primario/60">Foto no disponible</div>
        )}
        <span className={`absolute left-3 top-3 rounded-full px-3 py-1 font-titulo text-xs font-medium uppercase tracking-wide ${estadoInfo.clase}`}>
          {estadoInfo.texto}
        </span>
      </div>

      <div className="flex flex-1 flex-col gap-3 p-5">
        <div>
          <h2 className="text-2xl font-semibold leading-tight">{especie}</h2>
          <p className="mt-0.5 text-sm text-gris">
            Reporte {id} · {FORMATO_FECHA.format(new Date(fecha))}
          </p>
        </div>
        {descripcion && <p className="text-sm">{descripcion}</p>}
        <p className="mt-auto border-t border-gris-claro pt-3 text-sm">
          {nombreRefugio ?? 'Sin refugio asignado'}
        </p>
      </div>
    </article>
  )
}
