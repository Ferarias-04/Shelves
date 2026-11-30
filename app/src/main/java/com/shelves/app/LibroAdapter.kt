package com.shelves.app

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter

/**
 * Adapter: conecta la lista de libros con el RecyclerView.
 *
 * Es un [ListAdapter]: el Fragment le pasa la lista nueva con `submitList()` cada vez que
 * cambia el LiveData del ViewModel, y el [DiffUtil] compara la lista vieja con la nueva
 * en segundo plano. Así solo se animan las filas que han cambiado (insertar, quitar,
 * modificar) sin tener que llamar a mano a `notifyItemInserted`, `notifyItemRemoved`...
 *
 * - onCreateViewHolder: crea una fila nueva (solo las que caben en pantalla + unas pocas).
 * - onBindViewHolder: pone los datos de un libro en una fila ya creada (se reutilizan).
 *
 * El Adapter no modifica datos: los eventos se pasan como funciones (lambdas) y es el
 * Fragment quien avisa al ViewModel.
 *
 * @param onClick acción al tocar un libro.
 * @param onLongClick acción al mantener pulsado un libro.
 * @param onMenuClick acción al pulsar el botón de menú de la fila (recibe la vista del botón
 * para poder anclar el popup menu). Si es null, la fila no tiene menú.
 */
class LibroAdapter(
    private val onClick: (Libro) -> Unit,
    private val onLongClick: (Libro) -> Unit,
    private val onMenuClick: ((Libro, View) -> Unit)? = null
) : ListAdapter<Libro, LibroViewHolder>(LibroDiff) {

    /** Id del libro seleccionado con pulsación larga (null = ninguno). */
    private var seleccionadoId: Int? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LibroViewHolder {
        val vista = LayoutInflater.from(parent.context).inflate(R.layout.item_libro, parent, false)
        return LibroViewHolder(vista)
    }

    override fun onBindViewHolder(holder: LibroViewHolder, position: Int) {
        val libro = getItem(position)
        holder.bind(libro, libro.id == seleccionadoId, onClick, onLongClick, onMenuClick)
    }

    /**
     * Marca qué libro está seleccionado y redibuja solo las dos filas afectadas
     * (la que se desmarca y la nueva), no toda la lista.
     *
     * @param id id del libro seleccionado, o null para quitar la selección.
     */
    fun marcarSeleccionado(id: Int?) {
        val anterior = seleccionadoId
        if (anterior == id) return
        seleccionadoId = id
        anterior?.let { refrescar(it) }
        id?.let { refrescar(it) }
    }

    /**
     * Posición de un libro en la lista que se está mostrando.
     *
     * @param id id del libro.
     * @return la posición, o -1 si no está visible.
     */
    fun posicionDe(id: Int) = currentList.indexOfFirst { it.id == id }

    private fun refrescar(id: Int) {
        val pos = posicionDe(id)
        if (pos >= 0) notifyItemChanged(pos)
    }

    /**
     * Cómo compara el DiffUtil dos libros:
     * - areItemsTheSame: ¿es el mismo libro? (mismo id), aunque haya cambiado algún dato.
     * - areContentsTheSame: ¿tiene los mismos datos? Si no, la fila se redibuja.
     *   Funciona porque [Libro] es una data class inmutable (el `==` compara todos los campos).
     */
    private object LibroDiff : DiffUtil.ItemCallback<Libro>() {
        override fun areItemsTheSame(viejo: Libro, nuevo: Libro) = viejo.id == nuevo.id
        override fun areContentsTheSame(viejo: Libro, nuevo: Libro) = viejo == nuevo
    }
}
