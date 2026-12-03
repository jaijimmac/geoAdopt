# Elección del framework CSS · Geo Adopt

Frontend: **React 19 + Vite**. Framework CSS: **Tailwind CSS 4**. Todo lo que se describe aquí está instalado y funcionando en `frontend/`.

## 1. Comparativa

| Opción | Cómo funciona | A favor | En contra |
|---|---|---|---|
| Bootstrap | Componentes ya hechos que se usan con clases (`btn`, `card`, `form-control`) | Muy rápido para empezar. Mucha documentación. | Todas las webs se parecen. Personalizar colores y tamaños para que coincidan con Figma obliga a sobrescribir estilos. |
| **Tailwind CSS** | Clases pequeñas que se combinan (`bg-primario`, `px-4`, `rounded`) y que se configuran con los colores y tipografías propios | Fiel al diseño de Figma: los colores y fuentes de la guía de estilo se definen una vez y se usan en todo el proyecto. Encaja con los componentes reutilizables de React. Solo genera el CSS de las clases que se usan. | Más clases en el JSX. Hay que aprender los nombres de las clases. |
| CSS propio | Hojas de estilo escritas a mano | Control total. | Más lento, más código que mantener y más riesgo de que cada miembro escriba los estilos de forma distinta. |

## 2. Decisión: Tailwind CSS

1. **Fidelidad a la guía de estilo de Figma.** Los colores, tipografías y espacios de Figma se configuran como variables del proyecto, así que no hay que sobrescribir estilos de un framework ajeno.
2. **Componentes reutilizables.** Con React, un botón o una tarjeta se escribe una vez con sus clases y se reutiliza en toda la app (ver `frontend/src/components/`).
3. **Identidad propia.** A diferencia de Bootstrap, la app no se parece a otras webs que usan los componentes por defecto.
4. **Coherente con el stack.** La tabla 5.1 del documento principal indica React + Tailwind CSS para el frontend.
5. **Rapidez.** Permite maquetar sin salir del componente y sin escribir hojas de estilo a mano.

## 3. Instalación (ya hecha en el repositorio)

Tailwind 4 se integra en Vite con su plugin oficial y **no necesita `tailwind.config.js`**: la configuración va en el propio CSS.

```bash
cd frontend
npm install tailwindcss @tailwindcss/vite
```

`frontend/vite.config.js`:

```js
import react from '@vitejs/plugin-react'
import tailwindcss from '@tailwindcss/vite'

export default defineConfig({
  plugins: [react(), tailwindcss()],
})
```

`frontend/src/index.css` (se importa en `main.jsx`):

```css
@import "tailwindcss";

@theme {
  --color-primario: #E91E63;
  /* ...resto de colores y fuentes de la tabla del apartado 4 */
}
```

Las fuentes Oswald y Fira Mono se cargan desde Google Fonts en `frontend/index.html`.

Para comprobarlo: `npm install` y `npm run dev` dentro de `frontend/`, y abrir <http://localhost:5173>. Se ve el catálogo de componentes con los colores y fuentes de Figma.

## 4. Configuración con la guía de estilo de Figma

Valores definidos en `frontend/src/index.css`, dentro del bloque `@theme`. Cada variable `--color-X` genera las clases `bg-X`, `text-X`, `border-X`…, y cada `--font-X` la clase `font-X`.

| Elemento | Nombre en Tailwind | Valor | Origen |
|---|---|---|---|
| Color principal (rosa) | `primario` | `#E91E63` | Figma |
| Color de texto y títulos | `oscuro` | `#404040` | Figma |
| Color secundario (gris) | `gris` | `#9E9E9E` | Figma |
| Color de fondo | `fondo` | `#FFFFFF` | Figma |
| Hover del botón principal | `primario-oscuro` | `#C2185B` | Derivado del principal |
| Fondos suaves y etiquetas | `primario-claro` | `#FCE4EC` | Derivado del principal |
| Fondo de campos deshabilitados | `gris-claro` | `#EEEEEE` | Derivado del gris |
| Errores de formulario | `error` | `#D32F2F` | Añadido para los campos con error |
| Mensajes de éxito | `exito` | `#2E7D32` | Añadido para estados correctos |
| Tipografía de títulos | `font-titulo` | Oswald | Figma |
| Tipografía de texto | `font-texto` | Fira Mono | Figma |

> Los colores marcados como "derivado" o "añadido" no estaban en la guía de Figma; se han creado para los estados de los componentes y conviene añadirlos también a Figma para que diseño y código coincidan.

## 5. Componentes del catálogo

Están en `frontend/src/components/` y se muestran en la página `frontend/src/pages/Catalogo.jsx`.

| Componente | Qué incluye |
|---|---|
| `Button` | 3 estados (normal, hover/foco, deshabilitado) + estado de carga; variantes `primario`, `secundario` y `contorno`; tamaños `sm`, `md`, `lg` |
| `Input` | Etiqueta, campo obligatorio (*), texto de ayuda, estado de error (borde rojo + mensaje accesible) y deshabilitado |
| `Select` | Igual que `Input`, con lista de opciones |
| `AnimalCard` | Foto (o aviso "Sin foto"), estado del animal, refugio, datos principales y botón "Ver ficha" |

Ejemplo de uso:

```jsx
<Button variante="primario" cargando={enviando}>Reportar animal</Button>

<Input etiqueta="Email" type="email" requerido error="Introduce un email válido" />
```
