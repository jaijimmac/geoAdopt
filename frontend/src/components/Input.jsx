import { useId } from 'react'
import { claseAyuda, claseCampo, claseError, claseEtiqueta } from './campoEstilos.js'

/**
 * Campo de texto con etiqueta, ayuda y mensaje de error.
 *
 * Props:
 *   etiqueta   texto de la etiqueta (label)
 *   error      mensaje de error; si existe, el borde se pone rojo y se anuncia a lectores de pantalla
 *   ayuda      texto de ayuda bajo el campo (se oculta si hay error)
 *   requerido  añade * a la etiqueta y el atributo required
 *   ...resto   cualquier atributo de <input> (type, value, onChange, placeholder...)
 */
export default function Input({ etiqueta, error, ayuda, requerido = false, id, className = '', ...resto }) {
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

      <input
        id={idCampo}
        required={requerido}
        aria-invalid={Boolean(error)}
        aria-describedby={error || ayuda ? idMensaje : undefined}
        className={claseCampo(Boolean(error))}
        {...resto}
      />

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
