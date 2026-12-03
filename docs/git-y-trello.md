# Normas de Git, GitHub y Trello · Geo Adopt

## 1. Ramas

| Rama | Para qué | Quién escribe |
|---|---|---|
| `main` | Versión entregada al final de cada sprint | Solo por Pull Request desde `develop` |
| `develop` | Integración del sprint en curso | Solo por Pull Request desde `feature/*` |
| `feature/HU-XX-descripcion` | Una historia de usuario o tarea | Quien la tenga asignada en Trello |

Ejemplos: `feature/HU-04-verificar-refugio`, `feature/HU-05-reportar-animal`, `fix/check-foto`.

## 2. Commits con prefijo

Todos los commits empiezan con un prefijo ([Conventional Commits](https://www.conventionalcommits.org/es/)):

| Prefijo | Cuándo | Ejemplo |
|---|---|---|
| `feat:` | Funcionalidad nueva | `feat: crear endpoint GET /api/estado` |
| `fix:` | Corrección de un error | `fix: CHECK de foto compatible con FK en cascada` |
| `docs:` | Solo documentación | `docs: unificar stack a Spring Boot y PostgreSQL` |
| `style:` | Formato o estilos, sin cambiar lógica | `style: colores de Figma en el botón primario` |
| `refactor:` | Reorganizar código sin cambiar lo que hace | `refactor: renombrar api/ a backend/` |
| `test:` | Pruebas | `test: prueba de EstadoController` |
| `chore:` | Configuración, dependencias, .gitignore | `chore: añadir .env.example` |

Opcional: indicar la HU entre paréntesis → `feat(HU-05): formulario de reporte`.

## 3. Pull Requests

1. Quien termina una tarea abre la PR de `feature/...` hacia `develop`, con título con prefijo y descripción de qué hace y cómo probarlo.
2. **El compañero la revisa** (pestaña *Files changed*), deja comentarios si hace falta y pulsa **Approve**.
3. **La fusiona quien la revisa, nunca quien la abre.**
4. Se borra la rama `feature/...` después de fusionar.

## 4. Reglas de protección de ramas (GitHub)

El repositorio es de `jaijimmac`, así que tiene que configurarlo la cuenta propietaria:

**Settings → Branches → Add branch ruleset** (o *Add classic branch protection rule*), una regla para `main` y otra para `develop`:

- ☑ **Require a pull request before merging**
  - ☑ **Require approvals** → **1**
  - ☑ **Dismiss stale pull request approvals when new commits are pushed**
  - ☑ **Require approval of the most recent reviewable push** (impide que quien sube el último cambio se apruebe a sí mismo)
- ☑ **Block force pushes**
- ☑ **Restrict deletions**
- ☑ **Do not allow bypassing the above settings** (para que tampoco el administrador haga push directo)

Comprobación: intentar `git push origin main` desde local debe dar error (`protected branch`), y el botón *Merge* de una PR sin aprobar debe estar bloqueado. Haced una captura de las reglas para la documentación.

## 5. Trello

- **Columnas:** Product Backlog · Sprint Backlog · En curso · En revisión (PR abierta) · Hecho.
- **Cada tarjeta:** una HU o tarea, con su código (HU-04…), **responsable asignado**, etiqueta del sprint y checklist de criterios de aceptación.
- **Mover la tarjeta en el momento real:** al empezar → *En curso*; al abrir la PR → *En revisión* (pegar el enlace de la PR en la tarjeta); al fusionar → *Hecho*.
- **Sprint 2 planificado:** HU-04 (verificar refugio), HU-05 (reportar animal) y HU-06 (estado del reporte), más las tareas técnicas de esta lista de correcciones, todas en *Sprint Backlog* con responsable y fecha.
