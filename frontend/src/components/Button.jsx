/**
 * Botón reutilizable de GeoAdopt.
 *
 * Estados:
 *   1. Normal
 *   2. Hover / foco (ratón encima o navegación con teclado)
 *   3. Deshabilitado (disabled, o mientras `cargando` es true)
 *
 * Props:
 *   variante     'primario' | 'secundario' | 'contorno'   (por defecto 'primario')
 *   tamano       'sm' | 'md' | 'lg'                        (por defecto 'md')
 *   cargando     muestra un indicador y deshabilita el botón
 *   anchoCompleto ocupa todo el ancho del contenedor
 *   simularHover pinta el estado hover sin pasar el ratón (solo para el catálogo)
 *   ...resto     cualquier atributo de <button> (onClick, type, disabled...)
 */
const VARIANTES = {
  primario: {
    base: 'bg-primario text-white border-primario',
    hover: 'hover:bg-primario-oscuro hover:border-primario-oscuro',
    hoverForzado: 'bg-primario-oscuro border-primario-oscuro',
  },
  secundario: {
    base: 'bg-oscuro text-white border-oscuro',
    hover: 'hover:bg-black hover:border-black',
    hoverForzado: 'bg-black border-black',
  },
  contorno: {
    base: 'bg-transparent text-primario border-primario',
    hover: 'hover:bg-primario-claro',
    hoverForzado: 'bg-primario-claro',
  },
}

const TAMANOS = {
  sm: 'px-3 py-1.5 text-sm',
  md: 'px-5 py-2.5 text-base',
  lg: 'px-7 py-3 text-lg',
}

export default function Button({
  children,
  variante = 'primario',
  tamano = 'md',
  cargando = false,
  anchoCompleto = false,
  simularHover = false,
  disabled = false,
  type = 'button',
  className = '',
  ...resto
}) {
  const estilo = VARIANTES[variante] ?? VARIANTES.primario
  const deshabilitado = disabled || cargando

  const clases = [
    'inline-flex items-center justify-center gap-2 rounded-lg border-2',
    'font-titulo font-medium uppercase tracking-wide',
    'transition-colors duration-150 cursor-pointer',
    'focus-visible:outline-none focus-visible:ring-4 focus-visible:ring-primario/30',
    'disabled:cursor-not-allowed disabled:bg-gris-claro disabled:border-gris-claro disabled:text-gris',
    estilo.base,
    !deshabilitado && (simularHover ? estilo.hoverForzado : estilo.hover),
    TAMANOS[tamano] ?? TAMANOS.md,
    anchoCompleto && 'w-full',
    className,
  ]
    .filter(Boolean)
    .join(' ')

  return (
    <button type={type} className={clases} disabled={deshabilitado} aria-busy={cargando} {...resto}>
      {cargando && (
        <span
          className="h-4 w-4 animate-spin rounded-full border-2 border-current border-t-transparent"
          aria-hidden="true"
        />
      )}
      {children}
    </button>
  )
}
