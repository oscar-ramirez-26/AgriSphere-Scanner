package com.example.agrisphere_scanner

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.Toast
import androidx.fragment.app.Fragment

class FormularioMonitoreoFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_formulario_monitoreo, container, false)

        // Referencias a la UI
        val spTipoObservacion = view.findViewById<Spinner>(R.id.spTipoObservacion)
        val spEspecieTipo = view.findViewById<Spinner>(R.id.spEspecieTipo)
        val spNivelUrgencia = view.findViewById<Spinner>(R.id.spNivelUrgencia)
        val layoutOtro = view.findViewById<LinearLayout>(R.id.layoutOtro)
        val btnEnviarReporte = view.findViewById<Button>(R.id.btnEnviarReporte)
        val contenedorObservables = view.findViewById<LinearLayout>(R.id.contenedorObservables)
        val btnAgregarObservable = view.findViewById<Button>(R.id.btnAgregarObservable)
        agregarFilaObservable(contenedorObservables)
        btnAgregarObservable.setOnClickListener {
            agregarFilaObservable(contenedorObservables)
        }

        // 1. Llenado de Spinners estáticos
        // Spinners de ubicación
        val spInvernadero = view.findViewById<Spinner>(R.id.spInvernadero)
        val spZona = view.findViewById<Spinner>(R.id.spZona)

        // Llenar Invernadero
        val opcionesInvernadero = arrayOf("Seleccionar...", "INV1 01", "INV2 02", "INV3 03", "INV4 04")
        spInvernadero.adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, opcionesInvernadero)

        // Llenar Zona
        val opcionesZona = arrayOf("Seleccionar...", "Zona A - Chile mini", "Zona B - Chile seedless")
        spZona.adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, opcionesZona)

        // Llenar Opciones de Urgencia
        val opcionesUrgencia = arrayOf("Seleccionar urgencia...", "Crítico", "Alerta / Warning", "Estable / Normal")
        spNivelUrgencia.adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, opcionesUrgencia)

        // Llenar Tipos de Observación
        val tiposObservacion = arrayOf("Seleccionar tipo...", "Plaga", "Insecto Benéfico", "Enfermedad")
        spTipoObservacion.adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, tiposObservacion)

        // 2. Diccionario de listas dependientes
        val opcionesEspecie = mapOf(
            "Plaga" to arrayOf("Seleccionar...", "Mosca Blanca", "Trips", "Pulgón", "Araña Roja", "Otro"),
            "Insecto Benéfico" to arrayOf("Seleccionar...", "Orius spp", "Crisopa", "Catarina", "Phytoseiulus persimilis", "Amblyseius cucumeris", "Amblyseius swirskii", "Encarsia formosa", "Eretmocerus eremicus", "Aphidius spp", "Otro"),
            "Enfermedad" to arrayOf("Seleccionar...", "Mildiu", "Didymella", "Cenicilla", "Alternaria solani", "Phytophthora insfestans", "Dampig off", "Oidio", "Botrytis", "INSV", "Marchitez manchada", "Otro")
        )

        // 3. Escuchar cambios en "Tipo de Observación"
        spTipoObservacion.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val seleccion = tiposObservacion[position]

                if (seleccion != "Seleccionar tipo...") {
                    // Cargar la sub-lista correspondiente
                    val listaParaEspecie = opcionesEspecie[seleccion] ?: arrayOf("Seleccionar...")
                    spEspecieTipo.adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, listaParaEspecie)
                    spEspecieTipo.isEnabled = true
                } else {
                    // Deshabilitar y limpiar si no se ha elegido el primer filtro
                    spEspecieTipo.adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, arrayOf("Primero seleccione un tipo..."))
                    spEspecieTipo.isEnabled = false
                    layoutOtro.visibility = View.GONE
                }
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        // 4. Mostrar/ocultar el campo "Otro"
        spEspecieTipo.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                // Obtiene el texto que seleccionó el usuario
                val especieSeleccionada = spEspecieTipo.selectedItem.toString()

                if (especieSeleccionada == "Otro") {
                    // Anima la aparición del campo oculto
                    layoutOtro.visibility = View.VISIBLE
                } else {
                    layoutOtro.visibility = View.GONE
                }
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        // 5. Acción del botón enviar
        btnEnviarReporte.setOnClickListener {
            Toast.makeText(requireContext(), "Reporte de monitoreo guardado", Toast.LENGTH_SHORT).show()
            // Regresa a la pantalla anterior automáticamente
            parentFragmentManager.popBackStack()
        }

        return view
    }

    private fun agregarFilaObservable(contenedor: LinearLayout) {
        val vistaFila = layoutInflater.inflate(R.layout.item_observable_row, contenedor, false)

        val spPuntoVisible = vistaFila.findViewById<Spinner>(R.id.spPuntoVisibleItem)
        val btnEliminar = vistaFila.findViewById<View>(R.id.btnEliminarObservable)

        val opcionesObservable = arrayOf("Seleccionar...", "Meristemo", "Flor", "Entre-nudo", "Hoja", "Brazo", "Raíz", "Todo")
        spPuntoVisible.adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, opcionesObservable)

        btnEliminar.setOnClickListener {
            // Evita que queden 0 filas
            if (contenedor.childCount > 1) {
                contenedor.removeView(vistaFila)
            } else {
                Toast.makeText(requireContext(), "Debe haber al menos un observable", Toast.LENGTH_SHORT).show()
            }
        }

        contenedor.addView(vistaFila)
    }

}