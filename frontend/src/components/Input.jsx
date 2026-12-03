import { useId } from 'react'
import { claseAyuda, claseCampo, claseError, claseEtiqueta } from './campoEstilos.js'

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
