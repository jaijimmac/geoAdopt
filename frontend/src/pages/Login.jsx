import { useState } from 'react'
import Button from '../components/Button.jsx'
import Input from '../components/Input.jsx'
import { iniciarSesion } from '../services/api.js'

export default function Login({ aviso, onEntrar }) {
  const [datos, setDatos] = useState({ email: '', password: '' })
  const [errores, setErrores] = useState({})
  const [errorApi, setErrorApi] = useState('')
  const [enviando, setEnviando] = useState(false)

  const cambiar = (campo) => (e) => {
    setDatos({ ...datos, [campo]: e.target.value })
    setErrores({ ...errores, [campo]: undefined })
    setErrorApi('')
  }

  const enviar = async (e) => {
    e.preventDefault()
    const nuevos = {}
    if (!datos.email.trim()) nuevos.email = 'Escribe tu email'
    if (!datos.password) nuevos.password = 'Escribe tu contraseña'
    setErrores(nuevos)
    if (Object.keys(nuevos).length > 0) return

    setErrorApi('')
    setEnviando(true)
    try {
      onEntrar(await iniciarSesion(datos.email, datos.password))
    } catch (error) {
      setErrorApi(error.message)
      setEnviando(false)
    }
  }

  return (
    <section className="mx-auto max-w-md">
      <h1 className="text-4xl font-bold">Iniciar sesión</h1>
      <p className="mt-2 text-sm text-gris">Entra para consultar tus reportes de animales.</p>

      {aviso && (
        <p className="mt-6 rounded-lg bg-primario-claro px-4 py-3 text-sm" role="status">
          {aviso}
        </p>
      )}

      <form onSubmit={enviar} noValidate className="mt-6 grid gap-5 rounded-2xl border border-gris-claro p-6">
        <Input
          etiqueta="Email"
          type="email"
          name="email"
          autoComplete="username"
          requerido
          value={datos.email}
          onChange={cambiar('email')}
          error={errores.email}
        />
        <Input
          etiqueta="Contraseña"
          type="password"
          name="password"
          autoComplete="current-password"
          requerido
          value={datos.password}
          onChange={cambiar('password')}
          error={errores.password}
        />
        {errorApi && (
          <p className="rounded-lg bg-error/10 px-4 py-3 text-sm text-error" role="alert">
            {errorApi}
          </p>
        )}
        <Button type="submit" cargando={enviando} anchoCompleto>
          {enviando ? 'Entrando' : 'Entrar'}
        </Button>
      </form>
    </section>
  )
}
