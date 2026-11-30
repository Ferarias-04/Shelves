package com.shelves.app

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.RatingBar
import android.widget.TextView
import android.widget.Toast
import androidx.core.os.bundleOf
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.google.android.material.chip.ChipGroup
import com.google.android.material.progressindicator.LinearProgressIndicator

/**
 * Pantalla para editar un libro: página actual, valoración, reseña y lista.
 *
 * Recibe el id del libro por `arguments` (ver [nuevo]) y usa el mismo [BibliotecaViewModel]
 * que la Biblioteca (ámbito de la Activity). Al guardar, solo le pasa lo que ha escrito el
 * usuario: el ViewModel valida los datos y actualiza el libro, y la lista de la Biblioteca
 * se refresca sola al volver. La barra de progreso se recalcula mientras se escribe la página.
 */
class EditarLibroFragment : Fragment(R.layout.fragment_editar_libro) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val viewModel = ViewModelProvider(requireActivity())[BibliotecaViewModel::class.java]
        val libro = viewModel.buscarPorId(requireArguments().getInt(ARG_ID))
        if (libro == null) { // por si acaso: libro que ya no existe
            parentFragmentManager.popBackStack()
            return
        }

        val etPagina = view.findViewById<EditText>(R.id.etPaginaActual)
        val progreso = view.findViewById<LinearProgressIndicator>(R.id.progresoEditar)
        val tvPorcentaje = view.findViewById<TextView>(R.id.tvPorcentajeEditar)
        val rating = view.findViewById<RatingBar>(R.id.ratingLibro)
        val etResena = view.findViewById<EditText>(R.id.etResena)
        val chips = view.findViewById<ChipGroup>(R.id.chipsListaEditar)

        // Rellenamos la pantalla con los datos actuales
        view.findViewById<ImageView>(R.id.imgPortadaEditar)
            .setImageResource(libro.portada ?: R.color.gris_portada)
        view.findViewById<TextView>(R.id.tvTituloEditar).text = libro.titulo
        view.findViewById<TextView>(R.id.tvAutorEditar).text = libro.autor
        view.findViewById<TextView>(R.id.tvPaginasTotales).text =
            getString(R.string.editar_de_paginas, libro.paginasTotales)
        etPagina.setText(libro.paginaActual.toString())
        rating.rating = libro.valoracion
        etResena.setText(libro.resena)
        chips.check(
            when (libro.lista) {
                ListaLibro.LEYENDO -> R.id.chipEditarLeyendo
                ListaLibro.LEIDOS -> R.id.chipEditarLeidos
                ListaLibro.QUIERO_LEER -> R.id.chipEditarQuieroLeer
            }
        )

        // La barra de progreso se actualiza mientras escribes la página
        fun actualizarProgreso() {
            val pagina = (etPagina.text.toString().toIntOrNull() ?: 0).coerceIn(0, libro.paginasTotales)
            val pct = if (libro.paginasTotales > 0) pagina * 100 / libro.paginasTotales else 0
            progreso.progress = pct
            tvPorcentaje.text = getString(R.string.libro_porcentaje, pct)
        }
        actualizarProgreso()
        etPagina.doAfterTextChanged { actualizarProgreso() }

        // Guardar: el ViewModel valida y actualiza el libro; volvemos a la Biblioteca
        view.findViewById<View>(R.id.btnGuardarLibro).setOnClickListener {
            val lista = when (chips.checkedChipId) {
                R.id.chipEditarLeidos -> ListaLibro.LEIDOS
                R.id.chipEditarQuieroLeer -> ListaLibro.QUIERO_LEER
                else -> ListaLibro.LEYENDO
            }
            viewModel.guardarEdicion(libro.id, etPagina.text.toString(), rating.rating, etResena.text.toString(), lista)
            Log.d(TAG, "Libro modificado: ${libro.titulo}")
            Toast.makeText(requireContext(), R.string.toast_guardado, Toast.LENGTH_SHORT).show()
            parentFragmentManager.popBackStack()
        }
    }

    companion object {
        private const val TAG = "EditarLibro"
        private const val ARG_ID = "id_libro"

        /**
         * Crea la pantalla para un libro concreto. Los fragments reciben sus datos por
         * `arguments` y no por el constructor, porque Android los recrea (por ejemplo, al girar
         * la pantalla) usando el constructor vacío, y los `arguments` sí se conservan.
         *
         * @param idLibro identificador del libro que se va a editar.
         * @return fragment listo para mostrarse.
         */
        fun nuevo(idLibro: Int) = EditarLibroFragment().apply {
            arguments = bundleOf(ARG_ID to idLibro)
        }
    }
}