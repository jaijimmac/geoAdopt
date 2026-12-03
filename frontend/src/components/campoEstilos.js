// Clases compartidas por Input y Select para que todos los campos se vean igual.

export const claseEtiqueta = 'mb-1.5 block font-titulo text-sm font-medium uppercase tracking-wide text-oscuro'

export function claseCampo(hayError) {
  return [
    'w-full rounded-lg border-2 bg-fondo px-4 py-2.5 font-texto text-oscuro',
    'placeholder:text-gris transition-colors duration-150',
    'focus:outline-none focus:ring-4',
    'disabled:cursor-not-allowed disabled:bg-gris-claro disabled:text-gris',
    hayError
      ? 'border-error focus:border-error focus:ring-error/20'
      : 'border-gris/50 hover:border-gris focus:border-primario focus:ring-primario/20',
  ].join(' ')
}

export const claseAyuda = 'mt-1.5 text-sm text-gris'
export const claseError = 'mt-1.5 flex items-center gap-1 text-sm text-error'
