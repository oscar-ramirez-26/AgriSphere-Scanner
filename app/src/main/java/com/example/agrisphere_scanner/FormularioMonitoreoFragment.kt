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
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class FormularioMonitoreoFragment : Fragment() {

        // Lista global para guardar el catálogo que viene de FastAPI
    private var catalogoCompleto: List<CatalogoObservable> = emptyList()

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

        // LLAMADA A LA API PARA LLENAR LOS MENÚS
        lifecycleScope.launch {
            try {
                val sharedPref = requireActivity().getSharedPreferences("SesionUsuario", android.content.Context.MODE_PRIVATE)
                val tokenGuardado = sharedPref.getString("TOKEN_JWT", "") ?: ""
                val tokenParaApi = "Bearer $tokenGuardado"

                val response = RetrofitClient.apiService.obtenerCatalogosObservables(tokenParaApi)
                if (response.isSuccessful && response.body() != null) {
                    catalogoCompleto = response.body()!!

                    // Extraemos los tipos únicos (Plaga, Enfermedad, etc.) para el primer menú
                    val tiposUnicos = catalogoCompleto.map { it.tipo }.distinct().toMutableList()
                    tiposUnicos.add(0, "Seleccionar tipo...")
                    spTipoObservacion.adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, tiposUnicos)
                }
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "No se pudo cargar el catálogo", Toast.LENGTH_SHORT).show()
            }
        }

        // 3. Escuchar cambios en "Tipo de Observación" (NUEVO LISTENER)
        spTipoObservacion.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val seleccion = parent?.getItemAtPosition(position).toString()

                if (seleccion != "Seleccionar tipo...") {
                    // Cargar la sub-lista filtrada usando nuestra función
                    actualizarMenuEspecieTipo(seleccion, spEspecieTipo)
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
            val especieSeleccionada = if (spEspecieTipo.selectedItem.toString() == "Otro") {
                view.findViewById<android.widget.EditText>(R.id.etOtroEspecie)?.text.toString()
            } else {
                spEspecieTipo.selectedItem.toString()
            }

            // Recorrer el contenedor para armar la lista de observables
            val listaObservables = mutableListOf<ObservableRequest>()
            for (i in 0 until contenedorObservables.childCount) {
                val fila = contenedorObservables.getChildAt(i)
                val spPuntoVisible = fila.findViewById<Spinner>(R.id.spPuntoVisibleItem)

                val etCantidad = fila.findViewById<android.widget.EditText>(R.id.etCantidadItem)
                val cantidadText = etCantidad?.text?.toString() ?: "1"
                val cantidad = cantidadText.toIntOrNull() ?: 1

                val puntoSeleccionado = spPuntoVisible.selectedItem.toString()
                if (puntoSeleccionado != "Seleccionar...") {
                    listaObservables.add(ObservableRequest(punto_visible = puntoSeleccionado, cantidad = cantidad))
                }
            }

            // --- leer token y usuario ---
            val sharedPref = requireActivity().getSharedPreferences("SesionUsuario", android.content.Context.MODE_PRIVATE)
            val tokenGuardado = sharedPref.getString("TOKEN_JWT", "") ?: ""
            val tokenParaApi = "Bearer $tokenGuardado" // Formato obligatorio

            val idUsuarioLogueado = sharedPref.getInt("ID_USUARIO", 1)

            // Armar el objeto final para el backend
            val peticion = ReporteMonitoreoRequest(
                id_invernadero = 1,
                id_usuario = idUsuarioLogueado,
                zona = spZona.selectedItem.toString(),
                seccion = "Sección por defecto",
                tipo_observacion = spTipoObservacion.selectedItem.toString(),
                especie_tipo = especieSeleccionada,
                nivel_infestacion = spNivelUrgencia.selectedItem.toString(),
                notas = "Sin notas",
                observables = listaObservables
            )

            // Deshabilitar botón temporalmente para evitar dobles clics
            btnEnviarReporte.isEnabled = false

            // --- LLAMADA A LA API ---
            lifecycleScope.launch {
                try {
                    // Pasamos el token armado con el Bearer
                    val response = RetrofitClient.apiService.enviarReporteMonitoreo(tokenParaApi, peticion)

                    if (response.isSuccessful) {
                        Toast.makeText(requireContext(), "Reporte guardado con éxito", Toast.LENGTH_SHORT).show()
                        parentFragmentManager.popBackStack()
                    } else {
                        Toast.makeText(requireContext(), "Error al guardar: ${response.code()}", Toast.LENGTH_SHORT).show()
                        btnEnviarReporte.isEnabled = true
                    }
                } catch (e: Exception) {
                    Toast.makeText(requireContext(), "Falla de red: ${e.message}", Toast.LENGTH_SHORT).show()
                    btnEnviarReporte.isEnabled = true
                }
            }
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

    private fun actualizarMenuEspecieTipo(tipoSeleccionado: String, spEspecieTipo: Spinner) {
        // Filtramos por el tipo (Ej. "Plaga")
        val opcionesFiltradas = catalogoCompleto.filter { it.tipo == tipoSeleccionado }

        // Sacamos solo los nombres
        val nombresParaElMenu = opcionesFiltradas.map { it.nombre }.toMutableList()

        // Agregamos las opciones por defecto
        nombresParaElMenu.add(0, "Seleccionar...")
        nombresParaElMenu.add("Otro") // Para mantener tu lógica del LayoutOtro

        // Llenamos el menú
        spEspecieTipo.adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, nombresParaElMenu)
    }

}