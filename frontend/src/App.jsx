import { useEffect, useState } from 'react'
import Button from './components/Button.jsx'
import EstadoServidor from './components/EstadoServidor.jsx'
import Catalogo from './pages/Catalogo.jsx'
import Login from './pages/Login.jsx'
import Reportes from './pages/Reportes.jsx'
import { EVENTO_SESION_CADUCADA } from './services/api.js'
import { borrarSesion, guardarSesion, leerSesion } from './services/sesion.js'

const esCatalogo = window.location.pathname === '/catalogo'

export default function App() {
  const [usuario, setUsuario] = useState(() => leerSesion()?.usuario ?? null)
  const [aviso, setAviso] = useState('')

  useEffect(() => {
    const alCaducar = () => {
      setUsuario(null)
      setAviso('Tu sesión ha caducado. Vuelve a iniciar sesión.')
    }
    window.addEventListener(EVENTO_SESION_CADUCADA, alCaducar)
    return () => window.removeEventListener(EVENTO_SESION_CADUCADA, alCaducar)
  }, [])

  const entrar = (sesion) => {
    guardarSesion(sesion)
    setAviso('')
    setUsuario(sesion.usuario)
  }

  const salir = () => {
    borrarSesion()
    setAviso('')
    setUsuario(null)
  }

  let pagina
  if (esCatalogo) pagina = <Catalogo />
  else if (usuario) pagina = <Reportes usuario={usuario} />
  else pagina = <Login aviso={aviso} onEntrar={entrar} />

  return (
    <div className="min-h-screen">
      <header className="border-b border-gris-claro">
        <div className="mx-auto flex max-w-6xl flex-wrap items-center justify-between gap-4 px-6 py-4">
          <a href="/" className="font-titulo text-2xl font-bold tracking-wide text-primario">
            GeoAdopt
          </a>
          <div className="flex flex-wrap items-center gap-4">
            <EstadoServidor />
            {usuario && !esCatalogo && (
              <>
                <span className="text-sm">{usuario.nombre}</span>
                <Button variante="contorno" tamano="sm" onClick={salir}>
                  Cerrar sesión
                </Button>
              </>
            )}
          </div>
        </div>
      </header>

      <main className="mx-auto max-w-6xl px-6 py-10">{pagina}</main>
    </div>
  )
}
