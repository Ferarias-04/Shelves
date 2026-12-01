package com.shelves.app

import android.content.res.ColorStateList
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.EditText
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.chip.ChipGroup
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import android.widget.ImageButton
import androidx.appcompat.widget.TooltipCompat
import androidx.core.content.ContextCompat
import androidx.core.widget.ImageViewCompat

/**
 * Pestaña Biblioteca: muestra los libros del usuario en un RecyclerView.
 *
 * Este Fragment NO guarda ni modifica datos: observa los LiveData de [BibliotecaViewModel]
 * (libros filtrados, lista actual y libro seleccionado) y le avisa de lo que hace el usuario.
 *
 * Los chips cambian la lista (Leyendo, Leídos, Quiero leer) y el buscador filtra por título
 * o autor. Al tocar un libro se abre [EditarLibroFragment]. Al mantenerlo pulsado se selecciona
 * y aparece la barra de edición, desde la que se puede añadir, mover o eliminar libros.
 */
class BibliotecaFragment : Fragment(R.layout.fragment_biblioteca) {

    private lateinit var viewModel: BibliotecaViewModel
    private lateinit var adapter: LibroAdapter
    private lateinit var rvLibros: RecyclerView
    private lateinit var etBuscar: EditText
    private lateinit var barraEdicion: View
    private lateinit var fabAnadir: View
    private lateinit var btnFiltros: ImageButton
    private lateinit var tvVacio: View

    /** Id del libro recién añadido, para hacer scroll hasta él cuando aparezca en la lista. */
    private var irAlLibroId: Int? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Ámbito de la Activity: EditarLibroFragment recibe el mismo ViewModel
        viewModel = ViewModelProvider(requireActivity())[BibliotecaViewModel::class.java]

        adapter = LibroAdapter(
            onClick = { libro ->
                // En modo selección, tocar otro libro cambia la selección
                if (viewModel.seleccionado.value != null) viewModel.alternarSeleccion(libro)
                else abrirEditar(libro)
            },
            onLongClick = { libro -> viewModel.alternarSeleccion(libro) }
        )
        rvLibros = view.findViewById(R.id.rvLibros)
        rvLibros.adapter = adapter // el LayoutManager está en el XML
        barraEdicion = view.findViewById(R.id.barraEdicion)
        etBuscar = view.findViewById(R.id.etBuscar)
        tvVacio = view.findViewById(R.id.tvVacio)

        configurarFiltros(view)
        configurarBarraEdicion(view)
        observarViewModel()

        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, atrasConSeleccion)
    }

    /** Chips y buscador: solo pasan al ViewModel lo que ha elegido el usuario. */
    private fun configurarFiltros(view: View) {
        val chips = view.findViewById<ChipGroup>(R.id.chipsListas)
        // Al volver a la pantalla (o girar el móvil), los chips muestran la lista del ViewModel
        chips.check(
            when (viewModel.lista.value) {
                ListaLibro.LEIDOS -> R.id.chipLeidos
                ListaLibro.QUIERO_LEER -> R.id.chipQuieroLeer
                else -> R.id.chipLeyendo
            }
        )
        chips.setOnCheckedStateChangeListener { _, ids ->
            viewModel.setLista(
                when (ids.firstOrNull()) {
                    R.id.chipLeidos -> ListaLibro.LEIDOS
                    R.id.chipQuieroLeer -> ListaLibro.QUIERO_LEER
                    else -> ListaLibro.LEYENDO
                }
            )
        }
        etBuscar.doAfterTextChanged { viewModel.setBusqueda(it.toString()) }
        // Filtros avanzados: se abre el diálogo, que habla directamente con el ViewModel
        btnFiltros = view.findViewById(R.id.btnFiltros)
        btnFiltros.setOnClickListener {
            FiltrosDialogFragment().show(parentFragmentManager, FiltrosDialogFragment.TAG)
        }
    }

    private fun configurarBarraEdicion(view: View) {
        // Botón flotante: la forma principal de añadir (funciona aunque la lista esté vacía)
        fabAnadir = view.findViewById(R.id.fabAnadir)
        fabAnadir.setOnClickListener { dialogoAnadir() }
        view.findViewById<View>(R.id.btnAnadir).setOnClickListener { dialogoAnadir() }
        view.findViewById<View>(R.id.btnMover).setOnClickListener {
            viewModel.seleccionado.value?.let { dialogoMover(it) }
        }
        view.findViewById<View>(R.id.btnEliminar).setOnClickListener {
            viewModel.seleccionado.value?.let { dialogoEliminar(it) }
        }
    }

    /** Todo lo que se ve en pantalla sale de aquí: cuando cambia un LiveData, se actualiza la vista. */
    private fun observarViewModel() {
        viewModel.librosFiltrados.observe(viewLifecycleOwner) { libros ->
            // submitList compara con la lista anterior (DiffUtil) y anima solo los cambios.
            // El bloque se ejecuta cuando la lista nueva ya está puesta.
            adapter.submitList(libros) {
                irAlLibroId?.let { id ->
                    val pos = adapter.posicionDe(id)
                    if (pos >= 0) rvLibros.scrollToPosition(pos)
                    irAlLibroId = null
                }
            }
            tvVacio.isVisible = libros.isEmpty()
        }
        viewModel.seleccionado.observe(viewLifecycleOwner) { libro ->
            adapter.marcarSeleccionado(libro?.id)
            mostrarBarraEdicion(libro != null)
        }
        viewModel.filtrosActivos.observe(viewLifecycleOwner) { activos ->
            val color = if (activos) R.color.shelves_primary else R.color.shelves_on_surface
            ImageViewCompat.setImageTintList(
                btnFiltros, ColorStateList.valueOf(ContextCompat.getColor(requireContext(), color))
            )
            val desc = getString(if (activos) R.string.filtros_desc_activos else R.string.filtros_desc)
            btnFiltros.contentDescription = desc
            TooltipCompat.setTooltipText(btnFiltros, desc)
        }
    }

    private fun abrirEditar(libro: Libro) {
        Log.d(TAG, "Editar: ${libro.titulo}")
        (requireActivity() as MainActivity).abrirSeccion(EditarLibroFragment.nuevo(libro.id))
    }

    /** "Atrás" con un libro seleccionado: cierra el menú si está abierto o quita la selección. */
    private val atrasConSeleccion = object : OnBackPressedCallback(false) {
        override fun handleOnBackPressed() {
            val main = requireActivity() as MainActivity
            if (main.menuAbierto()) main.cerrarMenu() else viewModel.quitarSeleccion()
        }
    }

    override fun onDestroyView() {
        // Si se sale de la pantalla en modo selección, se devuelve la barra de navegación
        (requireActivity() as MainActivity).mostrarBarraNavegacion(true)
        atrasConSeleccion.isEnabled = false
        super.onDestroyView()
    }

    private fun mostrarBarraEdicion(visible: Boolean) {
        barraEdicion.isVisible = visible
        fabAnadir.isVisible = !visible // en modo selección ya está "Añadir" en la barra
        (requireActivity() as MainActivity).mostrarBarraNavegacion(!visible)
        atrasConSeleccion.isEnabled = visible
    }

    /**
     * Evento AÑADIR: abre un diálogo para crear un libro nuevo. La validación (título
     * obligatorio) la hace el ViewModel; el libro se crea en la lista que se está viendo.
     */
    private fun dialogoAnadir() {
        val vista = layoutInflater.inflate(R.layout.anadir_libro, null)
        val etTitulo = vista.findViewById<EditText>(R.id.etNuevoTitulo)
        val etAutor = vista.findViewById<EditText>(R.id.etNuevoAutor)
        val etPaginas = vista.findViewById<EditText>(R.id.etNuevoPaginas)

        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.edicion_anadir)
            .setView(vista)
            .setNegativeButton(R.string.cancelar, null)
            .setPositiveButton(R.string.anadir) { _, _ ->
                val libro = viewModel.anadirLibro(
                    etTitulo.text.toString(), etAutor.text.toString(), etPaginas.text.toString()
                )
                if (libro == null) {
                    avisar(getString(R.string.error_titulo_obligatorio))
                    return@setPositiveButton
                }
                etBuscar.text?.clear() // el ViewModel ya ha borrado la búsqueda; el campo también
                irAlLibroId = libro.id
                Log.d(TAG, "Añadido: $libro")
                avisar(getString(R.string.toast_anadido, libro.titulo, getString(libro.lista.nombre)))
            }
            .show()
    }

    /**
     * Evento MODIFICAR: cambia el libro de lista. Como deja de pertenecer a la lista visible,
     * desaparece del RecyclerView (lo calcula el filtro del ViewModel).
     *
     * @param libro libro seleccionado.
     */
    private fun dialogoMover(libro: Libro) {
        val listas = ListaLibro.entries
        val nombres = listas.map { getString(it.nombre) }.toTypedArray()

        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.edicion_mover)
            .setSingleChoiceItems(nombres, listas.indexOf(libro.lista)) { dialogo, posicion ->
                val nueva = listas[posicion]
                if (nueva != libro.lista) {
                    viewModel.moverLibro(libro, nueva)
                    Log.d(TAG, "Movido: ${libro.titulo} -> $nueva")
                    avisar(getString(R.string.toast_movido, libro.titulo, getString(nueva.nombre)))
                }
                dialogo.dismiss()
            }
            .setNegativeButton(R.string.cancelar, null)
            .show()
    }

    /**
     * Evento ELIMINAR: pide confirmación y, si se acepta, el ViewModel borra el libro.
     *
     * @param libro libro seleccionado.
     */
    private fun dialogoEliminar(libro: Libro) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.eliminar_titulo)
            .setMessage(getString(R.string.eliminar_mensaje, libro.titulo))
            .setNegativeButton(R.string.cancelar, null)
            .setPositiveButton(R.string.eliminar) { _, _ ->
                viewModel.eliminarLibro(libro)
                Log.d(TAG, "Eliminado: $libro")
                avisar(getString(R.string.toast_eliminado, libro.titulo))
            }
            .show()
    }

    private fun avisar(mensaje: String) {
        Toast.makeText(requireContext(), mensaje, Toast.LENGTH_SHORT).show()
    }

    companion object {
        private const val TAG = "Biblioteca"
    }
}
