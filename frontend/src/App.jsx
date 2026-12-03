import EstadoServidor from './components/EstadoServidor.jsx'
import Catalogo from './pages/Catalogo.jsx'

export default function App() {
  return (
    <div className="min-h-screen">
      <header className="border-b border-gris-claro">
        <div className="mx-auto flex max-w-6xl items-center justify-between gap-4 px-6 py-4">
          <a href="/" className="font-titulo text-2xl font-bold tracking-wide text-primario">
            GeoAdopt
          </a>
          <EstadoServidor />
        </div>
      </header>

      <main className="mx-auto max-w-6xl px-6 py-10">
        <Catalogo />
      </main>
    </div>
  )
}
