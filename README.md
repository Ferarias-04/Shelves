<p align="center">
  <img src="docs/img/banner.svg" alt="Shelves: tu vida lectora, en una estantería" width="100%">
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Kotlin-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white" alt="Kotlin">
  <img src="https://img.shields.io/badge/Android-34A853?style=for-the-badge&logo=android&logoColor=white" alt="Android">
  <img src="https://img.shields.io/badge/Material%203-397367?style=for-the-badge&logo=materialdesign&logoColor=white" alt="Material 3">
  <img src="https://img.shields.io/badge/minSdk-24-3C222D?style=for-the-badge" alt="minSdk 24">
  <img src="https://img.shields.io/badge/Arquitectura-MVVM-397367?style=for-the-badge&labelColor=3C222D" alt="Arquitectura MVVM">
  <img src="https://img.shields.io/badge/Actividad-07.2-B0E0FD?style=for-the-badge&labelColor=3C222D" alt="Actividad 07.2">
</p>

# Shelves 📚

**Shelves** es una aplicación Android para llevar el registro de todos los libros que lees. Es una especie de *Letterboxd*, pero para libros: puedes apuntar lo que estás leyendo, lo que ya has terminado y lo que quieres leer, valorarlo y escribir una reseña.

Tiene una parte social sencilla y sin ruido: solo te puede seguir quien conoce tu nombre de usuario, y no hay muro ni publicaciones.

## 👩‍💻 Autoras

| | |
|---|--|
| **Adriana Vallespí** |
| **Fernanda Arias** |

Proyecto del ciclo de **Desarrollo de Aplicaciones Multiplataforma (DAM)** del Institut TIC de Barcelona.

## 📌 Estado del proyecto

| Actividad | Contenido | Estado |
|---|---|---|
| 04 | Prototipo de baja fidelidad | ✅ |
| 05 | Interfaz del prototipo en XML | ✅ |
| 06 | Menús, navegación y listas dinámicas | ✅ |
| 07.1 | ViewModel y observabilidad (MVVM) en Login y Registro | ✅ |
| **07.2** | **Eventos y filtros de la lista con ViewModel** | ✅ **Esta versión** |

En la Actividad 06 la app ya funcionaba: pantalla de inicio animada, navegación entre todas las pantallas, un menú propio y dos listas dinámicas con eventos. En la 07.1 reorganizamos el Login y el Registro con el patrón **MVVM**.

En esta versión hemos llevado **MVVM a la Biblioteca**:

- Toda la lógica de la lista (añadir, mover, editar, eliminar y filtrar) está en **`BibliotecaViewModel`**. Los fragments solo observan sus `LiveData` y le avisan de lo que hace el usuario.
- El RecyclerView usa un **`ListAdapter` con `DiffUtil`**, que anima solo las filas que cambian.
- Hay un **filtro con cuatro criterios** que se combinan: lista, texto, valoración mínima y orden.
- Hay un **botón flotante "+"** para añadir libros.
- El **registro** valida mejor el email y, al terminar, vuelve al login con un aviso.

Lo explicamos en la sección **📚 Biblioteca con MVVM y filtros (Actividad 07.2)**.


---

## 📱 Capturas

<table>
  <tr>
    <td align="center"><img src="docs/img/capturas/splash.png" width="200" alt="Splash"><br><b>Splash</b></td>
    <td align="center"><img src="docs/img/capturas/login.png" width="200" alt="Login"><br><b>Login</b></td>
    <td align="center"><img src="docs/img/capturas/inicio.png" width="200" alt="Inicio"><br><b>Inicio</b></td>
    <td align="center"><img src="docs/img/capturas/menu.png" width="200" alt="Menú"><br><b>Menú</b></td>
  </tr>
  <tr>
    <td align="center"><img src="docs/img/capturas/biblioteca.png" width="200" alt="Biblioteca"><br><b>Biblioteca</b></td>
    <td align="center"><img src="docs/img/capturas/seleccion.png" width="200" alt="Barra de edición"><br><b>Barra de edición</b></td>
    <td align="center"><img src="docs/img/capturas/editar.png" width="200" alt="Editar libro"><br><b>Editar libro</b></td>
    <td align="center"><img src="docs/img/capturas/modo_oscuro.png" width="200" alt="Modo oscuro"><br><b>Modo oscuro</b></td>
  </tr>
</table>

---

## 🧭 Navegación

```mermaid
flowchart LR
    S([Splash]) --> L[Login]
    L <--> R[Registro]
    L --> M

    subgraph M[MainActivity]
        direction TB
        BB{{Barra inferior}} --> H[Inicio]
        BB --> B[Biblioteca]
        BB --> P[Perfil]
        MN{{Menú ☰}} --> PR[Preferencias]
        MN --> AY[Ayuda]
        B --> E[Editar libro]
        B --> F[Filtros]
    end

    PR -. Cerrar sesión .-> L
```

La app tiene **una activity contenedora** (`MainActivity`) y casi todas las pantallas son **fragments** que se cargan dentro de ella. Solo son activities aparte el Splash, el Login y el Registro, porque se ven antes de entrar en la app.

### 🎬 Pantalla inicial (Splash)

`SplashActivity` es la primera pantalla que se abre (en el manifest es la activity `LAUNCHER`).

- El logo entra con una animación de **fundido y escala con un pequeño rebote** (`res/anim/splash_logo.xml`, con `overshoot_interpolator`).
- Cuando acaba, aparece el lema *"Tu vida lectora, en una estantería"* y, después de un momento, se abre el Login.
- Cuando se abre el Login, se llama a `finish()`, para que al pulsar "atrás" no se vuelva a ver el splash.
- Si en el móvil están **desactivadas las animaciones**, se salta la animación y se pasa directamente al Login.

### 🔐 Login y Registro

- Los datos de cada campo se validan (que no estén vacíos y que tengan el formato correcto). Si algo falla, se marca con un **error en rojo** en el propio campo.
- El Registro guarda el usuario nuevo y el Login comprueba que la cuenta exista.
- Al registrarse, sale un aviso (*"Usuario «…» dado de alta correctamente. Ya puedes iniciar sesión"*) y se vuelve al Login con el nombre de usuario ya escrito. Solo hace falta escribir la contraseña para entrar.
- Al entrar en la app se cierra el Login, así el botón "atrás" cierra la app en vez de volver al formulario.

Desde la Actividad 07.1 estas dos pantallas siguen el patrón **MVVM**. Se explica con detalle en la sección siguiente.

### ⬇️ Barra inferior

Tiene tres pestañas: **Inicio · Biblioteca · Perfil**. Al pulsar una, `MainActivity` sustituye el fragment del contenedor central (`replace`) con un fundido, y cambia el icono de la pestaña por su versión rellena (`*_active`).

### ☰ Menú hamburguesa

**No es un Navigation Drawer.** Es un fragment propio (`MenuFragment`) que aparece encima de toda la pantalla, siguiendo el diseño del prototipo:

1. Al pulsar ☰, `MainActivity` añade `MenuFragment` a `overlay_container` (un contenedor que está por encima de todo) con una animación que lo desliza desde la izquierda.
2. La transacción se guarda en el **back stack**, por eso el menú se cierra tanto con su botón como con el "atrás" del móvil.
3. Desde el menú se puede:
   - Abrir **Preferencias** o **Ayuda**. Se cierra el menú y la sección se abre en el contenedor central; con "atrás" se vuelve a la pestaña en la que estabas.
   - Cambiar entre **modo claro y oscuro**.
   - Pulsar los enlaces de **contacto** (Instagram, Threads y email). De momento solo muestran un aviso.

**Funciones de `MainActivity` que controlan la navegación:**

| Función | Qué hace |
|---|---|
| `navegarA(boton, fragment)` | Cambia de pestaña y marca el icono activo |
| `abrirMenu()` / `cerrarMenu()` | Muestra u oculta el menú con su animación |
| `abrirSeccion(fragment)` | Cierra el menú y abre Preferencias, Ayuda o Editar libro, guardándolo en el back stack |
| `mostrarBarraNavegacion(visible)` | Oculta la barra inferior mientras se ve la barra de edición de la Biblioteca |

---

## 🏛️ Arquitectura MVVM (Actividad 07.1)

### ¿Qué es MVVM?

MVVM (*Model – View – ViewModel*) es una forma de organizar el código de una pantalla en tres partes, cada una con una sola responsabilidad:

| Capa | Qué hace | En Shelves |
|---|---|---|
| **Model** | Los datos y dónde se guardan | `Usuario`, `UsuariosRepositorio` |
| **View** | Lo que ve el usuario. Muestra datos y recoge clics, pero no decide nada | `LoginActivity`, `RegistreActivity` |
| **ViewModel** | La lógica de la pantalla. Recibe lo que escribe el usuario, lo valida, habla con el repositorio y publica el resultado | `LoginViewModel`, `RegistreViewModel` |

Antes de esta práctica, las Activities hacían todo: leían los campos, comprobaban si estaban vacíos y decidían si se podía entrar. Ahora la Activity solo hace dos cosas: **pasar el texto al ViewModel** y **mostrar lo que el ViewModel le dice**.

```mermaid
flowchart LR
    U((Usuario)) -->|escribe y pulsa| V["View<br/>LoginActivity / RegistreActivity"]
    V -->|"login(...) / registrar(...)"| VM["ViewModel<br/>LoginViewModel / RegistreViewModel"]
    VM -->|usa| VAL[[Validaciones.kt<br/>funciones de extensión]]
    VM -->|consulta y guarda| R[(UsuariosRepositorio)]
    VM -.->|"LiveData (errores, correcto)"| V
    V -.->|"observe()"| VM
```

Las flechas continuas son llamadas directas y las discontinuas son la **observación**: el ViewModel no conoce a la Activity ni le da órdenes. Solo cambia el valor de sus LiveData, y la Activity, que está "escuchando", reacciona.

### ViewModel

Un `ViewModel` es una clase que guarda el estado y la lógica de una pantalla. Lo más importante es que **sobrevive a los cambios de configuración**. Cuando se gira el móvil, Android destruye la Activity y la vuelve a crear, pero el ViewModel no se destruye. Por eso, si hay un error en un campo y se gira el móvil, el error sigue ahí.

En la Activity lo obtenemos así:

```kotlin
private val viewModel: LoginViewModel by viewModels()
```

`by viewModels()` crea el ViewModel la primera vez y, si la Activity se recrea, devuelve el mismo objeto en vez de uno nuevo.

El ViewModel **nunca usa `Context`** (ni `getString`, ni vistas). Así no depende de la Activity y no hay riesgo de que se quede con una referencia a una pantalla que ya no existe.

### LiveData y observabilidad

`LiveData` es un contenedor de un valor que **avisa a quien lo observa cada vez que cambia**. Además, tiene en cuenta el ciclo de vida: solo avisa a la Activity cuando está visible, y deja de avisar sola cuando se destruye, así que no hay que desuscribirse a mano.

En cada ViewModel usamos siempre la misma estructura:

```kotlin
private val _errorUsuario = MutableLiveData<Int?>()   // privado: solo el ViewModel lo cambia
val errorUsuario: LiveData<Int?> = _errorUsuario      // público: la Activity solo puede leerlo
```

- `MutableLiveData` se puede modificar. Lo dejamos **privado** para que solo el ViewModel pueda cambiar el estado.
- `LiveData` es de solo lectura. Es lo que ve la Activity.

En la Activity nos suscribimos con `observe()`:

```kotlin
viewModel.errorUsuario.observe(this) { error ->
    etUsuario.error = error?.let { getString(it) }
}
```

**Qué guardan nuestros LiveData:**

| LiveData | Tipo | Significado |
|---|---|---|
| `errorUsuario`, `errorContrasena`… (uno por campo) | `Int?` | El id del texto de error (`R.string.error_...`), o `null` si el campo está bien. Guardamos el id y no el texto porque el ViewModel no debe usar `Context`; la Activity convierte el id en texto con `getString()` |
| `loginCorrecto` | `Boolean` | Pasa a `true` cuando el login es correcto. La Activity lo observa y abre `MainActivity` |
| `usuarioRegistrado` | `String?` | Nombre del usuario recién dado de alta, o `null`. Cuando tiene valor, `RegistreActivity` muestra el aviso y vuelve al Login (07.2) |

La navegación también se hace **dentro del observer**, no en el clic del botón: el botón solo avisa al ViewModel, y es el ViewModel quien decide si se puede entrar.

### Repositorio de usuarios (Model)

`UsuariosRepositorio` es **el único sitio de la app que guarda y consulta usuarios**. Los ViewModels no saben dónde están los datos; solo llaman a sus funciones:

| Función | Qué hace |
|---|---|
| `existeUsuario(nombre)` | Dice si ese nombre de usuario ya está registrado |
| `existeEmail(email)` | Dice si ya hay una cuenta con ese email (07.2) |
| `registrar(usuario)` | Guarda un usuario nuevo si el usuario y el email están libres |
| `comprobarLogin(nombre, contraseña)` | Dice si el usuario y la contraseña corresponden a una cuenta |

De momento los usuarios se guardan en una **lista en memoria**, así que se borran al cerrar la app. Más adelante la cambiaremos por una base de datos o una API, y solo habrá que modificar el repositorio: los ViewModels y las Activities seguirán igual. Es un `object`, así que el Login y el Registro comparten los mismos datos y no hace falta una Factory para pasárselo al ViewModel.

Para probar el login sin registrarse hay un usuario precargado: **`demo` / `shelves2026`**.

### Funciones de extensión (`Validaciones.kt`)

Las reglas de validación están en funciones de extensión de `String`. Una función de extensión añade un método a una clase que no es nuestra sin modificarla, así que se puede escribir `email.esEmailValido()` como si fuera una función propia de `String`. Las usan los dos ViewModels, y por eso el Login y el Registro validan exactamente igual.

| Función | Regla |
|---|---|
| `esUsuarioValido()` | De 3 a 20 caracteres: letras, números, `.` o `_` |
| `esNombreValido()` | Letras (también con tildes), espacios, `'` o `-`; de 2 a 40 caracteres |
| `esEmailValido()` | Formato `algo@dominio.ext`, por ejemplo `algo@gmail.com`. La extensión debe tener al menos 2 letras y no se permiten puntos al principio, al final ni seguidos. No usamos `Patterns.EMAIL_ADDRESS` de Android porque acepta cosas como `algo@gmail.c` |
| `esPasswordValida()` | Mínimo 8 caracteres, con al menos una letra y un número |

### Validaciones de cada pantalla

Cada campo se comprueba en este orden: **primero que no esté vacío y después el formato**. Así el usuario recibe el mensaje más útil en cada momento.

**Login**

| Campo | Comprobaciones |
|---|---|
| Usuario | Obligatorio → formato de usuario |
| Contraseña | Obligatoria → formato de contraseña → que la cuenta exista en el repositorio (*"Usuario o contraseña incorrectos"*) |

**Registro**

| Campo | Comprobaciones |
|---|---|
| Usuario | Obligatorio → formato de usuario → que no exista ya (*"Este nombre de usuario ya existe"*) |
| Nombre / Apellido | Obligatorio → formato de nombre |
| Email | Obligatorio → formato de email → que no exista ya (*"Ya hay una cuenta con este email"*) |
| Contraseña | Obligatoria → formato de contraseña |
| Confirmar contraseña | Obligatoria → que sea igual que la contraseña |

Si todo es correcto, el Registro guarda el usuario en el repositorio, muestra un **Toast** de alta correcta y **vuelve al Login**. El Login abre el Registro con `registerForActivityResult`, y así recibe el nombre del usuario nuevo y lo escribe en su campo.

---

## 📚 Biblioteca con MVVM y filtros (Actividad 07.2)

En la Actividad 06 la Biblioteca ya permitía añadir, mover, editar y eliminar libros, pero el `BibliotecaFragment` lo hacía todo: llamaba al repositorio, modificaba los libros y avisaba al Adapter de cada cambio. Ahora sigue el mismo patrón MVVM que el Login.

```mermaid
flowchart LR
    U((Usuario)) -->|toca, escribe, filtra| V["View<br/>BibliotecaFragment<br/>EditarLibroFragment<br/>FiltrosDialogFragment"]
    V -->|"anadirLibro() / moverLibro()<br/>guardarEdicion() / eliminarLibro()<br/>setLista() / setBusqueda()<br/>setFiltrosAvanzados()"| VM[BibliotecaViewModel]
    VM -->|lee y guarda| R[(LibrosRepositorio)]
    VM -.->|"LiveData: librosFiltrados,<br/>seleccionado, filtrosActivos…"| V
    V -->|"submitList()"| AD[LibroAdapter<br/>ListAdapter + DiffUtil]
    AD -->|crea y rellena| VH[LibroViewHolder]
```

### Reparto de responsabilidades

| Clase | Capa | Qué hace | Qué **no** hace |
|---|---|---|---|
| `Libro` | Model | `data class` **inmutable** (todo `val`). Para cambiar un libro se crea una copia con `copy()` | No se modifica nunca directamente |
| `LibrosRepositorio` | Model | Guarda los libros: `anadir()`, `todos()`, `buscarPorId()`, `actualizar()` y `eliminar()` | No filtra ni valida |
| `BibliotecaViewModel` | ViewModel | Valida los datos, modifica los libros a través del repositorio, guarda los filtros y calcula qué libros se ven | No usa `Context` ni vistas |
| `BibliotecaFragment` | View | Observa los LiveData, pinta la lista y abre los diálogos. Le pasa al ViewModel lo que hace el usuario | No toca el repositorio ni filtra |
| `EditarLibroFragment` | View | Muestra los datos del libro y, al guardar, llama a `guardarEdicion()` | No modifica el libro |
| `FiltrosDialogFragment` | View | Muestra los filtros avanzados actuales y, al pulsar *Aplicar*, se los pasa al ViewModel | No filtra |
| `LibroAdapter` / `LibroViewHolder` | View | Muestran la lista que les llega | No deciden nada: los eventos salen como *lambdas* hacia el fragment |

**El ViewModel lo comparten tres pantallas.** `BibliotecaFragment`, `EditarLibroFragment` y `FiltrosDialogFragment` lo obtienen con el **ámbito de la Activity**:

```kotlin
viewModel = ViewModelProvider(requireActivity())[BibliotecaViewModel::class.java]
```

Así, cuando se guarda un libro en *Editar libro* o se aplica un filtro en el diálogo, la Biblioteca se actualiza sola, porque las tres observan el mismo objeto. Además, el ViewModel sobrevive al giro de pantalla, así que no se pierden ni los filtros ni el libro seleccionado.

### `BibliotecaViewModel`

**LiveData que publica:**

| LiveData | Tipo | Significado |
|---|---|---|
| `librosFiltrados` | `List<Libro>` | Los libros que se ven en el RecyclerView, ya filtrados y ordenados. Es un `MediatorLiveData` que se recalcula solo cuando cambian los libros o cualquier filtro |
| `lista` | `ListaLibro` | Lista elegida en los chips (*Leyendo*, *Leídos* o *Quiero leer*) |
| `valoracionMinima` / `orden` | `Float` / `Orden` | Filtros avanzados, que el diálogo lee al abrirse |
| `filtrosActivos` | `Boolean` | `true` si hay filtros avanzados aplicados; el botón de filtros cambia de color y de descripción |
| `seleccionado` | `Libro?` | Libro marcado con pulsación larga. Si tiene valor, se ve la barra de edición |

**Eventos que modifican la lista:**

| Función | Qué hace |
|---|---|
| `anadirLibro(titulo, autor, paginas)` | Valida que el título no esté vacío y crea el libro en la lista que se está viendo (si es *Leídos*, con todas las páginas leídas). Devuelve `null` si el título falta, y el fragment muestra el error |
| `moverLibro(libro, lista)` | Cambia el libro de lista con `copy()` |
| `guardarEdicion(id, pagina, valoracion, reseña, lista)` | Guarda los cambios de *Editar libro*. La página se ajusta para que esté entre 0 y el total |
| `eliminarLibro(libro)` | Borra el libro (el fragment pide confirmación antes) |

Después de cada cambio, el ViewModel vuelve a leer la lista completa del repositorio, y el `MediatorLiveData` recalcula la lista filtrada.

### `LibroAdapter` y `LibroViewHolder`

En la Actividad 06 el Adapter era un `RecyclerView.Adapter` normal, y el fragment tenía que llamar a mano a `notifyItemInserted()`, `notifyItemRemoved()`… en cada evento. Ahora es un **`ListAdapter`**:

```kotlin
viewModel.librosFiltrados.observe(viewLifecycleOwner) { libros ->
    adapter.submitList(libros)
}
```

- El fragment solo le pasa la lista nueva con `submitList()`.
- El **`DiffUtil`** compara la lista vieja con la nueva en segundo plano y anima solo las filas que han cambiado (inserciones, borrados, cambios y movimientos al reordenar):
   - `areItemsTheSame`: ¿es el mismo libro? Se compara por `id`.
   - `areContentsTheSame`: ¿tiene los mismos datos? Se compara con `==`. Funciona porque `Libro` es una `data class` inmutable; si se modificara el mismo objeto, el `DiffUtil` no podría ver la diferencia.
- `marcarSeleccionado(id)` redibuja solo las dos filas que cambian al seleccionar otro libro.

El `LibroViewHolder` no ha cambiado: guarda las vistas de la fila, las rellena en `bind()`, asigna los eventos (`onClick` / `onLongClick`) y prepara la descripción para TalkBack.

**Eventos de la lista:**

| Gesto | Qué pasa |
|---|---|
| Tocar un libro | Se abre *Editar libro* |
| Botón flotante **+** | Diálogo para **añadir** un libro a la lista actual. Se ve siempre, también con la lista vacía. Al añadir, la lista se desplaza hasta el libro nuevo |
| Mantener pulsado | Selecciona el libro y aparece la barra de edición (mover, añadir, eliminar) |
| ↔️ en la barra | **Mover** a otra lista |
| 🗑️ en la barra | **Eliminar**, con confirmación |

### 🔎 Filtros

La lista se filtra con **cuatro criterios que se combinan**: un libro solo se ve si cumple todos a la vez.

| Criterio | Dónde se elige | Regla |
|---|---|---|
| **Lista** | Chips *Leyendo / Leídos / Quiero leer* | El libro pertenece a esa lista |
| **Texto** | Buscador | El título **o** el autor contienen el texto (sin distinguir mayúsculas) |
| **Valoración mínima** | Diálogo de filtros (slider de 0 a 5) | `valoracion >= mínima`. Con 0 se ven todos |
| **Orden** | Diálogo de filtros | Título (A-Z), autor (A-Z) o progreso (de mayor a menor) |

Cada criterio se guarda en su propio `MutableLiveData` dentro del ViewModel, y todos se aplican en **un único sitio**, `aplicarFiltros()`:

```kotlin
private fun aplicarFiltros(): List<Libro> {
    val filtrados = _libros.value.orEmpty().filter { libro ->
        libro.lista == lista &&
            libro.valoracion >= minima &&
            (texto.isEmpty() || libro.titulo.contains(texto, true) || libro.autor.contains(texto, true))
    }
    return when (_orden.value) {
        Orden.AUTOR -> filtrados.sortedBy { it.autor.lowercase() }
        Orden.PROGRESO -> filtrados.sortedByDescending { it.porcentaje }
        else -> filtrados.sortedBy { it.titulo.lowercase() }
    }
}
```

`librosFiltrados` es un `MediatorLiveData` que observa la lista completa y los cuatro filtros (`addSource`). Cuando cambia cualquiera de ellos, vuelve a llamar a `aplicarFiltros()`.

**Siempre se filtra a partir de la lista completa** (`_libros`), nunca de la ya filtrada. Por eso, si se añade o se borra un libro con un filtro puesto y después se quita el filtro, no se pierde ningún libro.

**Diálogo de filtros (`FiltrosDialogFragment`).** Es un `DialogFragment` que comparte el ViewModel:

1. Al abrirse, lee `valoracionMinima` y `orden` del ViewModel para mostrar los filtros actuales.
2. **Aplicar** llama a `setFiltrosAvanzados(minima, orden)`; **Quitar filtros** llama a `quitarFiltrosAvanzados()`, que vuelve a los valores por defecto; **Cancelar** cierra sin cambiar nada.
3. El diálogo no toca la lista: es el ViewModel quien la recalcula, y la Biblioteca se actualiza porque la está observando.

Cuando hay filtros avanzados activos, el botón de filtros se pinta del color principal y su descripción cambia a *"Filtros (activos)"*. Si con los filtros no queda ningún libro, aparece el mensaje *"No hay libros con estos filtros"*.

### Documentación del código

Las clases ViewModel, cada LiveData, los repositorios, el Adapter y el Holder, el diálogo de filtros y las funciones de validación están comentados en formato **JavaDoc/KDoc** (`/** ... */`, con `@param`, `@return` y `@see`). Explican para qué sirve cada parte y por qué está hecha así.

---

## 📋 Listas dinámicas (RecyclerView)

La app tiene **dos listas dinámicas** con su propio diseño de fila.

### 1. Biblioteca (lista vertical)

Lista de los libros del usuario, con portada, autor y barra de progreso. Cada fila es una tarjeta (`item_libro.xml`). Desde la Actividad 07.2 funciona con `BibliotecaViewModel` y un `ListAdapter` con `DiffUtil`; las clases, los eventos y los filtros se explican en **📚 Biblioteca con MVVM y filtros**.

| Clase | Para qué sirve |
|---|---|
| `Libro` / `ListaLibro` | Datos de un libro (`data class` inmutable) y las tres listas (`enum`) |
| `LibrosRepositorio` | Libros de prueba. Al ser un `object`, toda la app comparte los mismos datos |
| `BibliotecaViewModel` | Lógica de la lista: eventos, filtros y selección |
| `LibroAdapter` | `ListAdapter` que muestra la lista que le llega con `submitList()` |
| `LibroViewHolder` | Guarda las vistas de una fila y las rellena en `bind()` |

Todos los eventos escriben un **Log** (con el tag `Biblioteca`) y muestran un **Toast**.

### 2. Libros más leídos del mes (lista horizontal, en Inicio)

Es un carrusel de portadas que se filtra por género con los chips (*General, Terror, Romance, Fantasía, Distopía*). Al tocar una portada sale un Toast con el título y el autor.

| Clase | Para qué sirve |
|---|---|
| `LibroTop` / `Genero` | Modelo de cada libro del ranking y sus géneros |
| `TopLibros` | `object` con los datos de prueba y la función `porGenero()` |
| `PortadaViewHolder` | Guarda la portada y el título de `item_portada.xml` |
| `PortadaAdapter` | Rellena el carrusel y cambia los libros al elegir otro género |

---

## ♿ Accesibilidad y usabilidad

### Nuevo en la Actividad 07.2

| Acción | Por qué |
|---|---|
| **Botón flotante "+"** siempre visible para añadir libros | Antes solo se podía añadir desde la barra de edición, que aparece al mantener pulsado un libro. Era difícil de descubrir y, con una lista vacía, imposible |
| El "+" tiene `contentDescription` y tooltip (*"Añadir libro"*) y mide 56dp | TalkBack lo lee, y al mantenerlo pulsado se ve qué hace |
| Botón de filtros de **48dp**, con `contentDescription` y tooltip | Tamaño táctil mínimo y descripción para TalkBack |
| Si hay filtros activos, el botón cambia de color **y** de descripción (*"Filtros (activos)"*) | Se sabe que hay filtros puestos también sin ver el color |
| Mensaje *"No hay libros con estos filtros"* con `accessibilityLiveRegion="polite"` | No se queda la pantalla en blanco sin explicación, y TalkBack lo anuncia al aparecer |
| En el diálogo de filtros, el texto de la valoración está enlazado al slider (`labelFor`) y se actualiza mientras se arrastra (*"Valoración mínima: 3 de 5"*) | Se sabe en todo momento qué valor se está eligiendo |
| Diálogo de filtros con **Quitar filtros** y **Cancelar** | Se puede volver atrás sin tener que deshacer cada filtro a mano |
| Textos del diálogo en `sp` (16sp) | Respetan el tamaño de letra elegido en el móvil |
| Los filtros y la selección se guardan en el ViewModel | No se pierden al girar la pantalla |
| Email del registro con ejemplo en el error (*"ej: algo@gmail.com"*) | Se entiende qué formato se espera |
| Aviso al darse de alta y usuario ya escrito en el Login | Se confirma que el registro ha funcionado, y entrar cuesta un paso menos |

### De la Actividad 06

| Acción | Por qué |
|---|---|
| El splash se salta la animación si están desactivadas en el sistema | Hay personas a las que el movimiento les molesta o marea |
| Botón de menú ampliado de 32dp a **48dp** de zona táctil (el icono se sigue viendo igual) | Es el tamaño mínimo recomendado para poder tocarlo bien |
| La pestaña activa se marca con `isSelected` | TalkBack dice "seleccionado" en la pestaña actual |
| Cada fila de la lista tiene una sola descripción: *"Circe, de Madeline Miller. Leído un 34%"* | TalkBack lee la fila entera de una vez, en vez de cada texto por separado |
| Los gestos de las filas tienen nombre para TalkBack: *"Editar"* y *"Seleccionar"* | El usuario sabe qué pasará antes de tocar |
| El libro seleccionado se marca con un **borde más grueso**, no solo con otro color | Se distingue aunque no se vean bien los colores |
| El botón "atrás" cierra primero el menú y quita la selección | Se comporta como el usuario espera |
| **Confirmación** antes de eliminar un libro | Evita borrar por error |
| Errores de los formularios en el propio campo | Se ve enseguida qué falta |
| `contentDescription` en las tarjetas clicables del menú, e iconos decorativos con `importantForAccessibility="no"` | Que TalkBack no lea dos veces lo mismo |
| Inspect Code sin avisos de accesibilidad | Revisión final |

### De la Actividad 05

- Zonas táctiles de **48dp como mínimo** en botones y controles.
- `contentDescription` en todos los elementos interactivos.
- Títulos marcados como **encabezados** (`accessibilityHeading`).
- Colores de texto con **contraste suficiente**, también en modo oscuro.
- Teclados adecuados según el campo (numérico, texto multilínea…).

---

## 🎨 Diseño

### Prototipo en Figma

El diseño visual de la app es de **Adriana Vallespí**, que lo hizo en Figma a partir del prototipo de baja fidelidad de la Actividad 04.

🎨 **[Ver el diseño de Shelves en Figma](https://www.figma.com/design/OnKBkMrcMR1xTcMjwMCeNa/shelves?node-id=0-1&p=f)**

### Paleta

| | Color | Uso |
|---|---|---|
| ![](https://img.shields.io/badge/%20-%20-3C222D?style=flat-square) | **Midnight violet** `#3C222D` | Texto y bordes |
| ![](https://img.shields.io/badge/%20-%20-397367?style=flat-square) | **Verde** `#397367` | Color principal: botones, progreso y selección |
| ![](https://img.shields.io/badge/%20-%20-B0E0FD?style=flat-square) | **Icy blue** `#B0E0FD` | Acentos y fondo del menú |
| ![](https://img.shields.io/badge/%20-%20-FFF6E3?style=flat-square) | **Crema** `#FFF6E3` | Fondo |

### Recursos

- **Tema propio** basado en Material 3 (`Theme.Shelves`), con **modo claro y oscuro** (`values/colors.xml` y `values-night/colors.xml`).
- **Estilos reutilizables** en `styles.xml`: tarjetas con borde, botones, campos de texto y títulos en serif.
- **Animaciones** en `res/anim`: entrada del splash, y entrada y salida del menú.
- **Drawables** propios: iconos vectoriales, logo y portadas de los libros de prueba.
- **Textos** separados en un archivo de strings por pantalla.

---

## 🗂️ Estructura del código

```
app/src/main/java/com/shelves/app/
├── SplashActivity.kt        Pantalla inicial animada
├── LoginActivity.kt         Inicio de sesión (View)
├── LoginViewModel.kt        Lógica y LiveData del login (ViewModel)
├── RegistreActivity.kt      Registro (View)
├── RegistreViewModel.kt     Lógica y LiveData del registro (ViewModel)
├── Usuario.kt               Modelo: datos de un usuario
├── UsuariosRepositorio.kt   Repositorio de usuarios (Model)
├── Validaciones.kt          Funciones de extensión para validar campos
├── MainActivity.kt          Contenedor: barra inferior + menú + fragments
├── MenuFragment.kt          Menú hamburguesa
├── HomeFragment.kt          Inicio (carrusel de más leídos)
├── BibliotecaFragment.kt    Biblioteca (View: lista, selección y diálogos)
├── BibliotecaViewModel.kt   Lógica de la Biblioteca: eventos y filtros (ViewModel)
├── FiltrosDialogoFragment.kt  Diálogo de filtros avanzados (FiltrosDialogFragment)
├── Orden.kt                 Orden de la lista: título, autor o progreso
├── EditarLibroFragment.kt   Editar un libro
├── PerfilFragment.kt        Perfil
├── PreferenciasFragment.kt  Preferencias
├── AyudaFragment.kt         Ayuda
├── Libro.kt                 Modelo: Libro + ListaLibro
├── LibrosRepositorio.kt     Datos de prueba de la Biblioteca
├── LibroAdapter.kt          Adapter de la Biblioteca (ListAdapter + DiffUtil)
├── LibroViewHolder.kt       Holder de la Biblioteca
├── TopLibros.kt             Modelo y datos del carrusel
├── PortadaAdapter.kt        Adapter del carrusel
└── PortadaViewHolder.kt     Holder del carrusel
```

Las clases y funciones principales están documentadas con comentarios en formato **JavaDoc** (en Kotlin se llama KDoc).

---

## 🚀 Cómo abrir el proyecto

1. Clonar el repositorio:
   ```bash
   git clone https://github.com/Ferarias-04/Shelves.git
   ```
2. Abrir la carpeta `Shelves` en **Android Studio** y esperar a que sincronice Gradle.
3. Ejecutar la app (▶) en un emulador o en un móvil.
4. Para entrar, usa el usuario de prueba **`demo` / `shelves2026`**, o crea una cuenta desde *Sign Up*. Las cuentas nuevas se guardan solo mientras la app está abierta.

**Requisitos:** Android Studio reciente · `minSdk` 24 (Android 7.0) · Kotlin.