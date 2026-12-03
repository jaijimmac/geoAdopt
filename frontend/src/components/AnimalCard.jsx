import Button from './Button.jsx'

/**
 * Tarjeta de animal para el buscador y los listados (HU-10, HU-11).
 *
 * Recibe un objeto `animal` con los campos que devuelve GET /api/animales
 * (docs/api.md):
 *   { id, nombre, especie, sexo, edadAprox, tamano, vacunado, estado, refugio, fotos: [url] }
 *
 * Props:
 *   animal       datos del animal
 *   onVerFicha   función que se llama con el animal al pulsar "Ver ficha"
 */
const ESTADOS = {
  disponible: { texto: 'Disponible', clase: 'bg-exito/10 text-exito' },
  en_tramite: { texto: 'En trámite', clase: 'bg-primario-claro text-primario-oscuro' },
  adoptado: { texto: 'Adoptado', clase: 'bg-gris-claro text-oscuro' },
}

const SEXOS = { macho: 'Macho', hembra: 'Hembra', desconocido: 'Sexo desconocido' }
const TAMANOS = { pequeno: 'Pequeño', mediano: 'Mediano', grande: 'Grande' }

export default function AnimalCard({ animal, onVerFicha }) {
  const { nombre, especie, sexo, edadAprox, tamano, vacunado, estado = 'disponible', refugio, fotos = [] } = animal
  const estadoInfo = ESTADOS[estado] ?? ESTADOS.disponible
  const titulo = nombre || `${especie} sin nombre`
  const foto = fotos[0]

  const datos = [especie, SEXOS[sexo?.toLowerCase()], edadAprox, TAMANOS[tamano?.toLowerCase()]].filter(Boolean)

  return (
    <article className="flex flex-col overflow-hidden rounded-2xl border border-gris-claro bg-fondo shadow-sm transition-shadow duration-200 hover:shadow-lg">
      <div className="relative aspect-[4/3] bg-primario-claro">
        {foto ? (
          <img src={foto} alt={`Foto de ${titulo}`} loading="lazy" className="h-full w-full object-cover" />
        ) : (
          <div className="flex h-full items-center justify-center font-titulo text-primario/60">Sin foto</div>
        )}
        <span className={`absolute left-3 top-3 rounded-full px-3 py-1 font-titulo text-xs font-medium uppercase tracking-wide ${estadoInfo.clase}`}>
          {estadoInfo.texto}
        </span>
      </div>

      <div className="flex flex-1 flex-col gap-3 p-5">
        <div>
          <h3 className="text-2xl font-semibold leading-tight">{titulo}</h3>
          {refugio && <p className="mt-0.5 text-sm text-gris">{refugio}</p>}
        </div>

        <ul className="flex flex-wrap gap-2 text-xs">
          {datos.map((dato) => (
            <li key={dato} className="rounded-md bg-gris-claro px-2 py-1">
              {dato}
            </li>
          ))}
          {vacunado && <li className="rounded-md bg-exito/10 px-2 py-1 text-exito">Vacunado</li>}
        </ul>

        <Button
          className="mt-auto"
          variante={estado === 'disponible' ? 'primario' : 'contorno'}
          anchoCompleto
          onClick={() => onVerFicha?.(animal)}
        >
          Ver ficha
        </Button>
      </div>
    </article>
  )
}
