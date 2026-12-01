package com.shelves.app

import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

/**
 * ViewModel de la Biblioteca. Lo comparten [BibliotecaFragment] y [EditarLibroFragment]
 * (se crea con el ámbito de la Activity), así que las dos pantallas ven los mismos datos.
 *
 * Reparto de responsabilidades:
 * - [LibrosRepositorio] guarda los datos.
 * - Este ViewModel decide qué se puede hacer con ellos (añadir, mover, editar, eliminar),
 *   valida los datos y calcula qué libros se ven según los filtros.
 * - Los Fragments solo muestran lo que dicen los LiveData y avisan al ViewModel de lo que
 *   hace el usuario.
 *
 * Importante: se guarda SIEMPRE la lista completa ([_libros]) y la lista filtrada se calcula
 * a partir de ella. Así, añadir o borrar con un filtro activo no hace perder libros.
 */
class BibliotecaViewModel : ViewModel() {

    private val repositorio = LibrosRepositorio

    /** Todos los libros, sin filtrar. Se vuelve a leer del repositorio tras cada cambio. */
    private val _libros = MutableLiveData(repositorio.todos())

    /** Lista que se está viendo (chips Leyendo / Leídos / Quiero leer). */
    private val _lista = MutableLiveData(ListaLibro.LEYENDO)
    val lista: LiveData<ListaLibro> = _lista

    /** Texto del buscador. */
    private val _busqueda = MutableLiveData("")

    /** Valoración mínima del filtro avanzado (0 = sin filtro). */
    private val _valoracionMinima = MutableLiveData(0f)
    val valoracionMinima: LiveData<Float> = _valoracionMinima

    /** Orden de la lista (filtro avanzado). */
    private val _orden = MutableLiveData(Orden.TITULO)
    val orden: LiveData<Orden> = _orden

    /** true si el filtro avanzado no está en sus valores por defecto (para marcar el botón). */
    val filtrosActivos: LiveData<Boolean> = MediatorLiveData<Boolean>().apply {
        val recalcular = { value = (_valoracionMinima.value ?: 0f) > 0f || _orden.value != Orden.TITULO }
        addSource(_valoracionMinima) { recalcular() }
        addSource(_orden) { recalcular() }
    }

    /**
     * Libros que se muestran en el RecyclerView: la lista completa con los filtros aplicados.
     * Se recalcula sola cada vez que cambian los libros, la lista o la búsqueda.
     */
    val librosFiltrados: LiveData<List<Libro>> = MediatorLiveData<List<Libro>>().apply {
        val recalcular = { value = aplicarFiltros() }
        addSource(_libros) { recalcular() }
        addSource(_lista) { recalcular() }
        addSource(_busqueda) { recalcular() }
    }

    /** Libro marcado con pulsación larga (null = ninguno). Si hay uno, se ve la barra de edición. */
    private val _seleccionado = MutableLiveData<Libro?>(null)
    val seleccionado: LiveData<Libro?> = _seleccionado

    // Filtros

    /**
     * Cambia la lista que se ve. Quita la selección, porque el libro seleccionado
     * puede dejar de verse.
     *
     * @param lista lista elegida en los chips.
     */
    fun setLista(lista: ListaLibro) {
        if (_lista.value == lista) return
        _seleccionado.value = null
        _lista.value = lista
    }

    /**
     * Cambia el texto del buscador.
     *
     * @param texto lo que ha escrito el usuario.
     */
    fun setBusqueda(texto: String) {
        if (_busqueda.value == texto) return
        _seleccionado.value = null
        _busqueda.value = texto
    }

    /**
     * Aplica los filtros del diálogo de filtros avanzados. Quita la selección,
     * porque el libro seleccionado puede dejar de verse.
     *
     * @param minima valoración mínima (0-5); 0 muestra todos los libros.
     * @param orden cómo se ordena la lista.
     */
    fun setFiltrosAvanzados(minima: Float, orden: Orden) {
        _seleccionado.value = null
        _valoracionMinima.value = minima.coerceIn(0f, 5f)
        _orden.value = orden
    }

    /** Vuelve a los valores por defecto: sin valoración mínima y ordenado por título. */
    fun quitarFiltrosAvanzados() {
        setFiltrosAvanzados(0f, Orden.TITULO)
    }

    /**
     * Aplica todos los filtros a la lista completa y la ordena. Es el único sitio donde se
     * filtra: para añadir un criterio nuevo, se añade aquí (y un `MutableLiveData` + `addSource`
     * para guardarlo).
     *
     * Criterios:
     * - Lista (chips Leyendo / Leídos / Quiero leer).
     * - Texto en el título o el autor (buscador).
     * - Valoración mínima (diálogo de filtros avanzados).
     *
     * Después se ordena según [orden]: por título o autor (A-Z) o por progreso (de mayor a menor).
     * Se parte siempre de [_libros] (la lista completa), nunca de la ya filtrada.
     *
     * @return libros que cumplen todos los criterios, ya ordenados.
     */
    private fun aplicarFiltros(): List<Libro> {
        val todos = _libros.value.orEmpty()
        val lista = _lista.value
        val texto = _busqueda.value.orEmpty().trim()
        val minima = _valoracionMinima.value ?: 0f

        //el libro tiene que cumplir TODOS los criterios a la vez
        val filtrados = todos.filter { libro ->
            libro.lista == lista &&
                    libro.valoracion >= minima &&
                    (texto.isEmpty() ||
                            libro.titulo.contains(texto, ignoreCase = true) ||
                            libro.autor.contains(texto, ignoreCase = true))
        }

        //ordenamos resultado
        return when (_orden.value) {
            Orden.AUTOR -> filtrados.sortedBy { it.autor.lowercase() }
            Orden.PROGRESO -> filtrados.sortedByDescending { it.porcentaje }
            //titulo por defecto
            else -> filtrados.sortedBy { it.titulo.lowercase() }
        }
    }

    // Selección

    /**
     * Selecciona un libro. Si ya estaba seleccionado, quita la selección.
     *
     * @param libro libro mantenido pulsado.
     */
    fun alternarSeleccion(libro: Libro) {
        _seleccionado.value = if (_seleccionado.value?.id == libro.id) null else libro
    }

    /** Quita la selección (y con ella la barra de edición). */
    fun quitarSeleccion() {
        _seleccionado.value = null
    }

    // Eventos que modifican la lista

    /**
     * Crea un libro nuevo en la lista que se está viendo. Si se añade a Leídos,
     * se marcan todas sus páginas como leídas.
     *
     * @param titulo título (obligatorio).
     * @param autor autor o autora.
     * @param paginasTexto número de páginas tal como lo ha escrito el usuario.
     * @return el libro creado, o null si el título está vacío.
     */
    fun anadirLibro(titulo: String, autor: String, paginasTexto: String): Libro? {
        val tituloLimpio = titulo.trim()
        if (tituloLimpio.isEmpty()) return null

        val lista = _lista.value ?: ListaLibro.QUIERO_LEER
        val paginas = paginasTexto.toIntOrNull()?.coerceAtLeast(0) ?: 0
        val leidas = if (lista == ListaLibro.LEIDOS) paginas else 0

        val libro = repositorio.anadir(tituloLimpio, autor.trim(), paginas, leidas, lista)
        _busqueda.value = "" // así el libro nuevo se ve seguro
        refrescar()
        return libro
    }

    /**
     * Cambia un libro de lista. Si pasa a Leídos, se marcan todas sus páginas como leídas.
     *
     * @param libro libro que se mueve.
     * @param nueva lista de destino.
     */
    fun moverLibro(libro: Libro, nueva: ListaLibro) {
        if (libro.lista == nueva) return
        val pagina = if (nueva == ListaLibro.LEIDOS) libro.paginasTotales else libro.paginaActual
        repositorio.actualizar(libro.copy(lista = nueva, paginaActual = pagina))
        refrescar()
    }

    /**
     * Guarda los cambios de la pantalla Editar libro. La página se ajusta para que
     * esté entre 0 y el total de páginas.
     *
     * @param id libro que se edita.
     * @param paginaTexto página actual tal como la ha escrito el usuario.
     * @param valoracion estrellas (0-5).
     * @param resena reseña escrita.
     * @param lista lista elegida en los chips.
     */
    fun guardarEdicion(id: Int, paginaTexto: String, valoracion: Float, resena: String, lista: ListaLibro) {
        val libro = repositorio.buscarPorId(id) ?: return
        val pagina = (paginaTexto.toIntOrNull() ?: 0).coerceIn(0, libro.paginasTotales)
        repositorio.actualizar(
            libro.copy(paginaActual = pagina, valoracion = valoracion, resena = resena.trim(), lista = lista)
        )
        refrescar()
    }

    /**
     * Borra un libro.
     *
     * @param libro libro que se elimina.
     */
    fun eliminarLibro(libro: Libro) {
        repositorio.eliminar(libro)
        refrescar()
    }

    /**
     * Busca un libro por su id (lo usa la pantalla Editar libro).
     *
     * @param id identificador del libro.
     * @return el libro, o null si ya no existe.
     */
    fun buscarPorId(id: Int): Libro? = repositorio.buscarPorId(id)

    /** Vuelve a leer los libros del repositorio y quita la selección. */
    private fun refrescar() {
        _seleccionado.value = null
        _libros.value = repositorio.todos()
    }
}
