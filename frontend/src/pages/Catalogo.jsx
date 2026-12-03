import { useState } from 'react'
import AnimalCard from '../components/AnimalCard.jsx'
import Button from '../components/Button.jsx'
import Input from '../components/Input.jsx'
import Select from '../components/Select.jsx'

/**
 * Catálogo de componentes de GeoAdopt.
 * Muestra cada componente reutilizable con sus variantes y estados,
 * tal como se definieron en la guía de estilo de Figma.
 */

const ESPECIES = [
  { valor: 'perro', texto: 'Perro' },
  { valor: 'gato', texto: 'Gato' },
  { valor: 'conejo', texto: 'Conejo' },
  { valor: 'otro', texto: 'Otro' },
]

// Mismo formato que devolverá GET /api/animales (docs/api.md)
const ANIMALES_EJEMPLO = [
  { id: 1, nombre: 'Luna', especie: 'Gato', sexo: 'hembra', edadAprox: '2 años', tamano: 'pequeno', vacunado: true, estado: 'disponible', refugio: 'Refugio Patitas · Sevilla', fotos: ['/img/luna.svg'] },
  { id: 2, nombre: 'Rocky', especie: 'Perro', sexo: 'macho', edadAprox: '1 año', tamano: 'mediano', vacunado: true, estado: 'disponible', refugio: 'Refugio Huellas · Córdoba', fotos: ['/img/rocky.svg'] },
  { id: 4, nombre: 'Max', especie: 'Perro', sexo: 'macho', edadAprox: '4 años', tamano: 'grande', vacunado: true, estado: 'en_tramite', refugio: 'Refugio Patitas · Sevilla', fotos: ['/img/max.svg'] },
  { id: 7, nombre: '', especie: 'Conejo', sexo: 'desconocido', edadAprox: '6 meses', tamano: 'pequeno', vacunado: false, estado: 'adoptado', refugio: 'Refugio Amigos · Málaga', fotos: [] },
]

function Seccion({ titulo, descripcion, children }) {
  return (
    <section className="border-t border-gris-claro py-10 first:border-t-0 first:pt-0">
      <h2 className="text-3xl font-semibold">{titulo}</h2>
      {descripcion && <p className="mt-1 max-w-2xl text-sm text-gris">{descripcion}</p>}
      <div className="mt-6">{children}</div>
    </section>
  )
}

function Muestra({ nombre, children }) {
  return (
    <div className="flex flex-col items-start gap-2">
      <span className="text-xs uppercase tracking-wide text-gris">{nombre}</span>
      {children}
    </div>
  )
}

/** Mini formulario para comprobar que los campos validan de verdad. */
function FormularioDemo() {
  const [datos, setDatos] = useState({ email: '', especie: '' })
  const [errores, setErrores] = useState({})
  const [enviando, setEnviando] = useState(false)
  const [enviado, setEnviado] = useState(false)

  const cambiar = (campo) => (e) => {
    setDatos({ ...datos, [campo]: e.target.value })
    setErrores({ ...errores, [campo]: undefined })
    setEnviado(false)
  }

  const enviar = (e) => {
    e.preventDefault()
    const nuevos = {}
    if (!/^\S+@\S+\.\S+$/.test(datos.email)) nuevos.email = 'Introduce un email válido'
    if (!datos.especie) nuevos.especie = 'Elige la especie del animal'
    setErrores(nuevos)
    if (Object.keys(nuevos).length > 0) return

    setEnviando(true)
    setTimeout(() => {
      setEnviando(false)
      setEnviado(true)
    }, 1200)
  }

  return (
    <form onSubmit={enviar} noValidate className="grid max-w-xl gap-5 rounded-2xl border border-gris-claro p-6">
      <Input etiqueta="Email" type="email" placeholder="tu@email.com" requerido value={datos.email} onChange={cambiar('email')} error={errores.email} />
      <Select etiqueta="Especie" opciones={ESPECIES} requerido value={datos.especie} onChange={cambiar('especie')} error={errores.especie} />
      <div className="flex items-center gap-4">
        <Button type="submit" cargando={enviando}>
          {enviando ? 'Enviando' : 'Enviar'}
        </Button>
        {enviado && <p className="text-sm text-exito">Formulario correcto ✓</p>}
      </div>
    </form>
  )
}

export default function Catalogo() {
  const [fichaAbierta, setFichaAbierta] = useState(null)

  return (
    <div>
      <header className="mb-12">
        <p className="font-titulo text-sm uppercase tracking-widest text-primario">Guía de componentes</p>
        <h1 className="mt-1 text-5xl font-bold">Catálogo</h1>
        <p className="mt-3 max-w-2xl text-gris">
          Componentes reutilizables de la interfaz de GeoAdopt, construidos con React y Tailwind CSS a partir de la guía de estilo de Figma.
        </p>
      </header>

      <Seccion titulo="Colores y tipografía" descripcion="Definidos una sola vez en src/index.css (bloque @theme).">
        <div className="flex flex-wrap gap-4">
          {[
            ['primario', 'bg-primario', '#E91E63'],
            ['oscuro', 'bg-oscuro', '#404040'],
            ['gris', 'bg-gris', '#9E9E9E'],
            ['fondo', 'bg-fondo border border-gris-claro', '#FFFFFF'],
          ].map(([nombre, clase, hex]) => (
            <div key={nombre} className="w-32">
              <div className={`h-20 rounded-xl ${clase}`} />
              <p className="mt-2 text-sm font-medium">{nombre}</p>
              <p className="text-xs text-gris">{hex}</p>
            </div>
          ))}
        </div>
        <div className="mt-6 grid gap-2">
          <p className="font-titulo text-3xl">Oswald · títulos</p>
          <p className="font-texto">Fira Mono · texto de la aplicación</p>
        </div>
      </Seccion>

      <Seccion titulo="Botones" descripcion="Tres estados: normal, hover (ratón encima o foco con teclado) y deshabilitado. Además, estado de carga.">
        <div className="grid gap-8">
          {['primario', 'secundario', 'contorno'].map((variante) => (
            <div key={variante}>
              <h3 className="mb-3 text-lg capitalize">{variante}</h3>
              <div className="flex flex-wrap items-end gap-6">
                <Muestra nombre="Normal">
                  <Button variante={variante}>Reportar animal</Button>
                </Muestra>
                <Muestra nombre="Hover">
                  <Button variante={variante} simularHover>
                    Reportar animal
                  </Button>
                </Muestra>
                <Muestra nombre="Deshabilitado">
                  <Button variante={variante} disabled>
                    Reportar animal
                  </Button>
                </Muestra>
                <Muestra nombre="Cargando">
                  <Button variante={variante} cargando>
                    Enviando
                  </Button>
                </Muestra>
              </div>
            </div>
          ))}
          <div>
            <h3 className="mb-3 text-lg">Tamaños</h3>
            <div className="flex flex-wrap items-end gap-4">
              <Button tamano="sm">Pequeño</Button>
              <Button tamano="md">Mediano</Button>
              <Button tamano="lg">Grande</Button>
            </div>
          </div>
        </div>
      </Seccion>

      <Seccion titulo="Campos de formulario" descripcion="Input y Select con etiqueta, texto de ayuda y mensaje de error accesible.">
        <div className="grid gap-6 md:grid-cols-2">
          <Input etiqueta="Nombre" placeholder="Tu nombre" ayuda="Como aparecerá en tu perfil" />
          <Input etiqueta="Email" type="email" defaultValue="correo-sin-arroba" requerido error="Introduce un email válido" />
          <Select etiqueta="Especie" opciones={ESPECIES} ayuda="Si no lo sabes, elige «Otro»" />
          <Select etiqueta="Tamaño" opciones={[]} requerido error="Elige un tamaño" />
          <Input etiqueta="CIF del refugio" defaultValue="B12345678" disabled ayuda="Campo deshabilitado" />
        </div>

        <h3 className="mb-3 mt-10 text-lg">Pruébalo</h3>
        <FormularioDemo />
      </Seccion>

      <Seccion titulo="Tarjeta de animal" descripcion="Se usa en el buscador (HU-10). Muestra foto, estado, datos principales y acceso a la ficha.">
        <div className="grid gap-6 sm:grid-cols-2 lg:grid-cols-4">
          {ANIMALES_EJEMPLO.map((animal) => (
            <AnimalCard key={animal.id} animal={animal} onVerFicha={setFichaAbierta} />
          ))}
        </div>
        {fichaAbierta && (
          <p className="mt-6 rounded-lg bg-primario-claro px-4 py-3 text-sm" role="status">
            Abrirías la ficha de <strong>{fichaAbierta.nombre || fichaAbierta.especie}</strong> (GET /api/animales/{fichaAbierta.id}).
          </p>
        )}
      </Seccion>
    </div>
  )
}
