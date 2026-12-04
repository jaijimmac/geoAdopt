# Frontend · GeoAdopt

Interfaz web de GeoAdopt hecha con **React 19 + Vite** y estilada con **Tailwind CSS 4**.

## Qué contiene

```
frontend/
├── index.html              ← página base (carga las fuentes Oswald y Fira Mono)
├── package.json            ← dependencias y scripts
├── vite.config.js          ← plugins de React y Tailwind + proxy /api → backend
├── public/                 ← favicon e imágenes de ejemplo
└── src/
    ├── main.jsx            ← punto de entrada
    ├── App.jsx             ← cabecera + página actual
    ├── index.css           ← Tailwind configurado aquí (@theme con colores y fuentes de Figma)
    ├── components/         ← componentes reutilizables
    │   ├── Button.jsx          3 estados (normal, hover, deshabilitado) + cargando, 3 variantes
    │   ├── Input.jsx           con etiqueta, ayuda y error
    │   ├── Select.jsx          con etiqueta, ayuda y error
    │   ├── AnimalCard.jsx      tarjeta de animal (HU-10)
    │   └── EstadoServidor.jsx  llama a GET /api/estado
    ├── pages/
    │   └── Catalogo.jsx    ← catálogo de componentes
    └── services/
        └── api.js          ← llamadas al backend
```

## Cómo arrancarlo

Requisitos: **Node.js 20.19 o superior** (`node -v`).

```bash
cd frontend
npm install
npm run dev
```

Abre <http://localhost:5173>. Verás el catálogo de componentes y, arriba a la derecha, si el backend responde (`GET /api/estado`).

Para que el indicador salga en verde, arranca también el backend (ver `backend/README.md`). En desarrollo, Vite redirige las peticiones `/api/...` a `http://localhost:8080` (se puede cambiar con `VITE_API_URL` en el `.env` de la raíz).

## Otros comandos

| Comando | Qué hace |
|---|---|
| `npm run build` | Genera la versión de producción en `dist/` |
| `npm run preview` | Sirve la versión de `dist/` para probarla |

## Usar los componentes

```jsx
import Button from './components/Button.jsx'
import Input from './components/Input.jsx'

<Input etiqueta="Email" type="email" requerido error={errores.email} />
<Button variante="primario" cargando={enviando}>Reportar animal</Button>
```

Props principales: `Button` (`variante`, `tamano`, `cargando`, `anchoCompleto`, `disabled`), `Input` y `Select` (`etiqueta`, `error`, `ayuda`, `requerido`; `Select` además `opciones`) y `AnimalCard` (`animal`, `onVerFicha`).
