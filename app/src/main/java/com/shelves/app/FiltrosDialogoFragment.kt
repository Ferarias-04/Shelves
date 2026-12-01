package com.shelves.app

import android.app.Dialog
import android.os.Bundle
import android.widget.RadioGroup
import android.widget.TextView
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.ViewModelProvider
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.slider.Slider

/**
 * Diálogo de filtros avanzados de la Biblioteca: valoración mínima y orden de la lista.
 *
 * Comparte [BibliotecaViewModel] con [BibliotecaFragment] (ámbito de la Activity), así que
 * los dos ven los mismos filtros. El diálogo NO filtra: al abrirse muestra los valores
 * actuales del ViewModel y, al pulsar Aplicar o Quitar filtros, se los pasa al ViewModel,
 * que recalcula la lista. Cancelar lo cierra sin cambiar nada.
 */
class FiltrosDialogFragment : DialogFragment() {

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val viewModel = ViewModelProvider(requireActivity())[BibliotecaViewModel::class.java]

        val vista = layoutInflater.inflate(R.layout.dialogo_filtros, null)
        val tvValoracion = vista.findViewById<TextView>(R.id.tvValoracionMinima)
        val slider = vista.findViewById<Slider>(R.id.sliderValoracion)
        val rgOrden = vista.findViewById<RadioGroup>(R.id.rgOrden)

        // El texto de encima del slider cambia mientras se arrastra
        fun mostrarValoracion(valor: Float) {
            tvValoracion.text =
                if (valor == 0f) getString(R.string.filtros_valoracion_todas)
                else getString(R.string.filtros_valoracion, valor.toInt())
        }
        slider.addOnChangeListener { _, valor, _ -> mostrarValoracion(valor) }

        // Al abrir, se muestran los filtros que hay ahora en el ViewModel
        slider.value = viewModel.valoracionMinima.value ?: 0f
        mostrarValoracion(slider.value)
        rgOrden.check(
            when (viewModel.orden.value) {
                Orden.AUTOR -> R.id.rbAutor
                Orden.PROGRESO -> R.id.rbProgreso
                else -> R.id.rbTitulo
            }
        )

        return MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.filtros_titulo)
            .setView(vista)
            .setPositiveButton(R.string.filtros_aplicar) { _, _ ->
                val orden = when (rgOrden.checkedRadioButtonId) {
                    R.id.rbAutor -> Orden.AUTOR
                    R.id.rbProgreso -> Orden.PROGRESO
                    else -> Orden.TITULO
                }
                viewModel.setFiltrosAvanzados(slider.value, orden)
            }
            .setNeutralButton(R.string.filtros_quitar) { _, _ -> viewModel.quitarFiltrosAvanzados() }
            .setNegativeButton(R.string.cancelar, null)
            .create()
    }

    companion object {
        const val TAG = "FiltrosDialog"
    }
}