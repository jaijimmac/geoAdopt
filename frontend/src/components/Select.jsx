import { useId } from 'react'
import { claseAyuda, claseCampo, claseError, claseEtiqueta } from './campoEstilos.js'

/**
 * Desplegable con etiqueta, ayuda y mensaje de error.
 *
 * Props:
 *   etiqueta     texto de la etiqueta
 *   opciones     [{ valor: 'perro', texto: 'Perro' }, ...]
 *   placeholder  primera opción vacía (por defecto "Selecciona una opción")
 *   error, ayuda, requerido  igual que en Input
 *   ...resto     cualquier atributo de <select> (value, onChange, disabled...)
 */
export default function Select({
  etiqueta,
  opciones = [],
  placeholder = 'Selecciona una opción',
  error,
  ayuda,
  requerido = false,
  id,
  className = '',
  ...resto
}) {
  const idGenerado = useId()
  const idCampo = id ?? idGenerado
  const idMensaje = `${idCampo}-mensaje`

  return (
    <div className={className}>
      {etiqueta && (
        <label htmlFor={idCampo} className={claseEtiqueta}>
          {etiqueta}
          {requerido && <span className="ml-0.5 text-primario">*</span>}
        </label>
      )}

      <div className="relative">
        <select
          id={idCampo}
          required={requerido}
          aria-invalid={Boolean(error)}
          aria-describedby={error || ayuda ? idMensaje : undefined}
          className={`${claseCampo(Boolean(error))} cursor-pointer appearance-none pr-10`}
          {...resto}
        >
          <option value="">{placeholder}</option>
          {opciones.map((opcion) => (
            <option key={opcion.valor} value={opcion.valor}>
              {opcion.texto}
            </option>
          ))}
        </select>
        <span className="pointer-events-none absolute inset-y-0 right-4 flex items-center text-gris" aria-hidden="true">
          ▾
        </span>
      </div>

      {error ? (
        <p id={idMensaje} role="alert" className={claseError}>
          <span aria-hidden="true">⚠</span> {error}
        </p>
      ) : (
        ayuda && (
          <p id={idMensaje} className={claseAyuda}>
            {ayuda}
          </p>
        )
      )}
    </div>
  )
}
