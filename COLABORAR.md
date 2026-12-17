# Cómo trabajar en RuralTracker

No necesitas saber Git. Todo se hace con botones en [GitHub Desktop](https://desktop.github.com).

## Solo la primera vez

1. Acepta la invitación al proyecto que te llegará por correo.
2. Instala GitHub Desktop e inicia sesión.
3. **File → Clone repository → ruralTracker → Clone**.

## Cada vez que vayas a hacer algo

1. **Ponte al día.** Arriba, en *Current branch*, elige `main`. Pulsa **Fetch origin** y, si aparece, **Pull origin**.
2. **Crea tu rama.** *Current branch → New branch*. Ponle un nombre que diga qué vas a hacer, por ejemplo `boton-exportar`.
3. **Haz tus cambios** en el código.
4. **Guárdalos.** En GitHub Desktop, abajo a la izquierda, escribe qué has hecho y pulsa **Commit**.
5. **Súbelos.** Pulsa **Publish branch** (o **Push origin**).
6. **Pide la revisión.** Pulsa **Create Pull Request**. Se abre la web: explica qué has hecho y pulsa el botón verde **Create pull request**.

## ¿Y después?

- GitHub comprobará solo que el código funciona. Tarda unos minutos.
- ✅ Verde: espera a que te lo revisen.
- ❌ Rojo: algo falla. Avisa, no pasa nada.
- Si te piden cambios, hazlos **en la misma rama** y repite los pasos 4 y 5. La pull request se actualiza sola.

## Tres normas

1. **Nunca trabajes en `main`.** Siempre en una rama tuya.
2. **Nunca subas contraseñas ni el archivo `.env`.** El proyecto es público, lo vería cualquiera.
3. **Si tienes dudas, pregunta antes de pulsar.**

## Si quieres arrancar la app en tu ordenador

Crea tu propio proyecto gratis en Supabase, copia `.env.example` como `.env`, rellénalo con **tus** datos y sigue el `README.md`.
