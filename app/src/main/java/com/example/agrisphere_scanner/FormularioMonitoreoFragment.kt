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
import android.widget.EditText
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import android.net.Uri
import android.webkit.MimeTypeMap
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import java.io.File

class FormularioMonitoreoFragment : Fragment() {

    // Lista global para guardar el catálogo que viene de FastAPI
    private var catalogoCompleto: List<CatalogoObservable> = emptyList()
    private var invernaderosAsignados: List<ZonaAsignada> = emptyList()

    private val fotosSeleccionadas = mutableListOf<Uri>()

    private lateinit var tvFotosSeleccionadas: TextView

    private val selectorFotos =
        registerForActivityResult(
            ActivityResultContracts.GetMultipleContents()
        ) { uris ->

            fotosSeleccionadas.clear()
            fotosSeleccionadas.addAll(uris)

            if (::tvFotosSeleccionadas.isInitialized) {
                tvFotosSeleccionadas.text =
                    if (fotosSeleccionadas.isEmpty()) {
                        "No se han seleccionado fotografías"
                    } else {
                        "${fotosSeleccionadas.size} fotografía(s) seleccionada(s)"
                    }
            }
        }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

        val view = inflater.inflate(
            R.layout.fragment_formulario_monitoreo,
            container,
            false
        )

        // Sesión actual
        val sharedPref =
            requireActivity().getSharedPreferences(
                "SesionUsuario",
                android.content.Context.MODE_PRIVATE
            )

        val tokenGuardado =
            sharedPref.getString(
                "TOKEN_JWT",
                ""
            ) ?: ""

        val tokenParaApi = "Bearer $tokenGuardado"

        // Referencias a la UI
        val spTipoObservacion = view.findViewById<Spinner>(R.id.spTipoObservacion)
        val spEspecieTipo = view.findViewById<Spinner>(R.id.spEspecieTipo)
        val spNivelUrgencia = view.findViewById<Spinner>(R.id.spNivelUrgencia)
        val layoutOtro = view.findViewById<LinearLayout>(R.id.layoutOtro)
        val btnEnviarReporte = view.findViewById<Button>(R.id.btnEnviarReporte)
        val btnSeleccionarFotos = view.findViewById<Button>(R.id.btnSeleccionarFotos)

        tvFotosSeleccionadas = view.findViewById(R.id.tvFotosSeleccionadas)

        btnSeleccionarFotos.setOnClickListener {
            selectorFotos.launch("image/*")
        }

        val contenedorObservables =
            view.findViewById<LinearLayout>(R.id.contenedorObservables)

        val btnAgregarObservable =
            view.findViewById<Button>(R.id.btnAgregarObservable)

        agregarFilaObservable(contenedorObservables)

        btnAgregarObservable.setOnClickListener {
            agregarFilaObservable(contenedorObservables)
        }

        // 1. Referencias de ubicación y campos generales
        val spInvernadero = view.findViewById<Spinner>(R.id.spInvernadero)
        val spZona = view.findViewById<Spinner>(R.id.spZona)
        val etSeccion = view.findViewById<EditText>(R.id.etSeccion)
        val etTemperatura = view.findViewById<EditText>(R.id.etTemperatura)
        val etNotas = view.findViewById<EditText>(R.id.etNotas)

        // =====================================================
        // CARGAR INVERNADEROS ASIGNADOS AL USUARIO
        // =====================================================

        viewLifecycleOwner.lifecycleScope.launch {
            try {

                val idUsuario = sharedPref.getInt(
                    "ID_USUARIO",
                    -1
                )

                if (idUsuario == -1) {

                    Toast.makeText(
                        requireContext(),
                        "No se encontró el usuario de la sesión",
                        Toast.LENGTH_SHORT
                    ).show()

                    spInvernadero.isEnabled = false
                    return@launch
                }

                val response =
                    RetrofitClient.apiService
                        .obtenerAsignaciones(
                            token = tokenParaApi,
                            usuarioId = idUsuario
                        )

                if (response.isSuccessful && response.body() != null) {

                    invernaderosAsignados =
                        response.body()!!.asignaciones

                    if (invernaderosAsignados.isEmpty()) {

                        spInvernadero.adapter = ArrayAdapter(
                            requireContext(),
                            android.R.layout.simple_spinner_dropdown_item,
                            arrayOf("Sin invernaderos asignados")
                        )

                        spInvernadero.isEnabled = false

                        Toast.makeText(
                            requireContext(),
                            "No tienes invernaderos asignados",
                            Toast.LENGTH_LONG
                        ).show()

                    } else {

                        // Primera opción genérica
                        val nombresInvernaderos =
                            mutableListOf("Seleccionar...")

                        // Agregar únicamente los invernaderos asignados
                        nombresInvernaderos.addAll(
                            invernaderosAsignados.map { invernadero ->
                                "${invernadero.nombre} - ${invernadero.cultivo ?: "Sin cultivo"}"
                            }
                        )

                        spInvernadero.adapter = ArrayAdapter(
                            requireContext(),
                            android.R.layout.simple_spinner_dropdown_item,
                            nombresInvernaderos
                        )

                        spInvernadero.isEnabled = true

                        // Si solamente tiene un invernadero,
                        // seleccionarlo automáticamente
                        if (invernaderosAsignados.size == 1) {
                            spInvernadero.setSelection(1)
                        }
                    }

                } else {

                    Toast.makeText(
                        requireContext(),
                        "No se pudieron cargar los invernaderos asignados",
                        Toast.LENGTH_LONG
                    ).show()

                    spInvernadero.isEnabled = false
                }

            } catch (e: Exception) {

                if (e is CancellationException) throw e

                Toast.makeText(
                    requireContext(),
                    "Error al cargar invernaderos: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()

                spInvernadero.isEnabled = false
            }
        }

        // =====================================================
        // ZONAS
        // =====================================================

        val opcionesZona = arrayOf(
            "Seleccionar...",
            "Zona A - Chile mini",
            "Zona B - Chile seedless"
        )

        spZona.adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_dropdown_item,
            opcionesZona
        )

        // =====================================================
        // NIVEL DE INFESTACIÓN / URGENCIA
        // =====================================================

        val opcionesUrgencia = arrayOf(
            "Seleccionar urgencia...",
            "Crítico",
            "Alerta / Warning",
            "Estable / Normal"
        )

        spNivelUrgencia.adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_dropdown_item,
            opcionesUrgencia
        )

        // =====================================================
        // CARGAR CATÁLOGO DE OBSERVABLES DESDE FASTAPI
        // =====================================================

        viewLifecycleOwner.lifecycleScope.launch {
            try {

                val response =
                    RetrofitClient.apiService
                        .obtenerCatalogosObservables(tokenParaApi)

                if (response.isSuccessful && response.body() != null) {

                    catalogoCompleto =
                        response.body()!!

                    // Extraer tipos únicos:
                    // Plaga, Enfermedad, Insecto benéfico, etc.
                    val tiposUnicos =
                        catalogoCompleto
                            .map { it.tipo }
                            .distinct()
                            .toMutableList()

                    tiposUnicos.add(
                        0,
                        "Seleccionar tipo..."
                    )

                    spTipoObservacion.adapter = ArrayAdapter(
                        requireContext(),
                        android.R.layout.simple_spinner_dropdown_item,
                        tiposUnicos
                    )
                }

            } catch (e: Exception) {

                if (e is CancellationException) throw e

                Toast.makeText(
                    requireContext(),
                    "No se pudo cargar el catálogo",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        // 3. Escuchar cambios en "Tipo de Observación"
        spTipoObservacion.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {

                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {

                    val seleccion =
                        parent?.getItemAtPosition(position).toString()

                    if (seleccion != "Seleccionar tipo...") {

                        // Cargar la sub-lista filtrada usando nuestra función
                        actualizarMenuEspecieTipo(
                            seleccion,
                            spEspecieTipo
                        )

                        spEspecieTipo.isEnabled = true

                    } else {

                        // Deshabilitar y limpiar si no se ha elegido el primer filtro
                        spEspecieTipo.adapter = ArrayAdapter(
                            requireContext(),
                            android.R.layout.simple_spinner_dropdown_item,
                            arrayOf("Primero seleccione un tipo...")
                        )

                        spEspecieTipo.isEnabled = false
                        layoutOtro.visibility = View.GONE
                    }
                }

                override fun onNothingSelected(
                    parent: AdapterView<*>?
                ) {
                }
            }

        // 4. Mostrar/ocultar el campo "Otro"
        spEspecieTipo.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {

                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {

                    // Obtiene el texto que seleccionó el usuario
                    val especieSeleccionada =
                        spEspecieTipo.selectedItem.toString()

                    if (especieSeleccionada == "Otro") {
                        // Anima la aparición del campo oculto
                        layoutOtro.visibility = View.VISIBLE
                    } else {
                        layoutOtro.visibility = View.GONE
                    }
                }

                override fun onNothingSelected(
                    parent: AdapterView<*>?
                ) {
                }
            }

        // 5. Acción del botón enviar
        btnEnviarReporte.setOnClickListener {

            // Validar selecciones principales
            if (spInvernadero.selectedItemPosition == 0) {

                Toast.makeText(
                    requireContext(),
                    "Selecciona un invernadero",
                    Toast.LENGTH_SHORT
                ).show()

                return@setOnClickListener
            }

            if (spZona.selectedItemPosition == 0) {

                Toast.makeText(
                    requireContext(),
                    "Selecciona una zona",
                    Toast.LENGTH_SHORT
                ).show()

                return@setOnClickListener
            }

            if (spTipoObservacion.selectedItemPosition == 0) {

                Toast.makeText(
                    requireContext(),
                    "Selecciona un tipo de observación",
                    Toast.LENGTH_SHORT
                ).show()

                return@setOnClickListener
            }

            if (
                spEspecieTipo.selectedItem == null ||
                spEspecieTipo.selectedItem.toString() == "Seleccionar..."
            ) {

                Toast.makeText(
                    requireContext(),
                    "Selecciona una especie o tipo",
                    Toast.LENGTH_SHORT
                ).show()

                return@setOnClickListener
            }

            if (spNivelUrgencia.selectedItemPosition == 0) {

                Toast.makeText(
                    requireContext(),
                    "Selecciona un nivel de infestación",
                    Toast.LENGTH_SHORT
                ).show()

                return@setOnClickListener
            }

            val seccion =
                etSeccion.text.toString().trim()

            if (seccion.isEmpty()) {
                etSeccion.error = "Ingresa la sección"
                return@setOnClickListener
            }

            // Temperatura es opcional en FastAPI
            val temperatura =
                etTemperatura.text
                    .toString()
                    .trim()
                    .toDoubleOrNull()

            // FastAPI permite que vaya null.
            val humedad: Double? = null

            val notasTexto =
                etNotas.text.toString().trim()

            val notas =
                notasTexto.ifEmpty { null }

            // Resolver especie seleccionada
            val especieSeleccionada =
                if (spEspecieTipo.selectedItem.toString() == "Otro") {

                    val otro =
                        view.findViewById<EditText>(
                            R.id.etOtroEspecie
                        ).text.toString().trim()

                    if (otro.isEmpty()) {

                        Toast.makeText(
                            requireContext(),
                            "Especifica la especie",
                            Toast.LENGTH_SHORT
                        ).show()

                        return@setOnClickListener
                    }

                    otro

                } else {

                    spEspecieTipo.selectedItem.toString()
                }

            // Armar lista de observables
            val listaObservables =
                mutableListOf<ObservableRequest>()

            for (i in 0 until contenedorObservables.childCount) {

                val fila =
                    contenedorObservables.getChildAt(i)

                val spPuntoVisible =
                    fila.findViewById<Spinner>(
                        R.id.spPuntoVisibleItem
                    )

                val etCantidad =
                    fila.findViewById<EditText>(
                        R.id.etCantidadItem
                    )

                val puntoSeleccionado =
                    spPuntoVisible.selectedItem.toString()

                val cantidad =
                    etCantidad.text
                        .toString()
                        .toIntOrNull()
                        ?.coerceAtLeast(1)
                        ?: 1

                if (puntoSeleccionado != "Seleccionar...") {

                    listaObservables.add(
                        ObservableRequest(
                            punto_visible = puntoSeleccionado,
                            cantidad = cantidad
                        )
                    )
                }
            }

            if (listaObservables.isEmpty()) {

                Toast.makeText(
                    requireContext(),
                    "Agrega al menos un observable",
                    Toast.LENGTH_SHORT
                ).show()

                return@setOnClickListener
            }

            // Obtener usuario
            val idUsuarioLogueado =
                sharedPref.getInt(
                    "ID_USUARIO",
                    -1
                )

            if (idUsuarioLogueado == -1) {

                Toast.makeText(
                    requireContext(),
                    "No se encontró el usuario de la sesión",
                    Toast.LENGTH_SHORT
                ).show()

                return@setOnClickListener
            }

            val posicionInvernadero =
                spInvernadero.selectedItemPosition

            if (
                posicionInvernadero <= 0 ||
                invernaderosAsignados.isEmpty()
            ) {

                Toast.makeText(
                    requireContext(),
                    "Selecciona un invernadero",
                    Toast.LENGTH_SHORT
                ).show()

                return@setOnClickListener
            }

            val invernaderoSeleccionado =
                invernaderosAsignados[
                    posicionInvernadero - 1
                ]

            val idInvernadero =
                invernaderoSeleccionado.invernadero_id

            // Construir JSON
            val peticion =
                ReporteMonitoreoRequest(
                    id_invernadero = idInvernadero,
                    id_usuario = idUsuarioLogueado,
                    zona = spZona.selectedItem.toString(),
                    seccion = seccion,
                    temperatura = temperatura,
                    humedad = humedad,
                    tipo_observacion =
                        spTipoObservacion.selectedItem.toString(),
                    especie_tipo = especieSeleccionada,
                    nivel_infestacion =
                        spNivelUrgencia.selectedItem.toString(),
                    notas = notas,
                    observables = listaObservables
                )

            btnEnviarReporte.isEnabled = false

            viewLifecycleOwner.lifecycleScope.launch {
                try {

                    val response =
                        RetrofitClient.apiService
                            .enviarReporteMonitoreo(
                                token = tokenParaApi,
                                request = peticion
                            )

                    if (response.isSuccessful) {

                        val reporte = response.body()

                        if (reporte != null) {

                            // Si el usuario seleccionó fotos,
                            // se suben después de crear el reporte.
                            if (fotosSeleccionadas.isNotEmpty()) {

                                val fotosOk =
                                    subirFotosDelReporte(
                                        reporte.id_reporte,
                                        tokenParaApi
                                    )

                                if (fotosOk) {

                                    Toast.makeText(
                                        requireContext(),
                                        "Reporte #${reporte.id_reporte} y evidencias guardados correctamente",
                                        Toast.LENGTH_SHORT
                                    ).show()

                                } else {

                                    Toast.makeText(
                                        requireContext(),
                                        "El reporte #${reporte.id_reporte} se guardó, pero hubo un problema al subir las fotografías",
                                        Toast.LENGTH_LONG
                                    ).show()
                                }

                            } else {

                                // El reporte puede guardarse aunque
                                // no se hayan seleccionado fotografías.
                                Toast.makeText(
                                    requireContext(),
                                    "Reporte #${reporte.id_reporte} guardado correctamente",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }

                        } else {

                            Toast.makeText(
                                requireContext(),
                                "Reporte guardado correctamente",
                                Toast.LENGTH_SHORT
                            ).show()
                        }

                        // Volver a la pantalla anterior
                        parentFragmentManager.popBackStack()

                    } else {

                        val error =
                            response.errorBody()?.string()

                        Toast.makeText(
                            requireContext(),
                            "Error ${response.code()}: $error",
                            Toast.LENGTH_LONG
                        ).show()

                        btnEnviarReporte.isEnabled = true
                    }

                } catch (e: Exception) {

                    if (e is CancellationException) throw e

                    Toast.makeText(
                        requireContext(),
                        "Falla de red: ${e.message}",
                        Toast.LENGTH_LONG
                    ).show()

                    btnEnviarReporte.isEnabled = true
                }
            }
        }

        return view
    }

    private fun agregarFilaObservable(
        contenedor: LinearLayout
    ) {

        val vistaFila =
            layoutInflater.inflate(
                R.layout.item_observable_row,
                contenedor,
                false
            )

        val spPuntoVisible =
            vistaFila.findViewById<Spinner>(
                R.id.spPuntoVisibleItem
            )

        val btnEliminar =
            vistaFila.findViewById<View>(
                R.id.btnEliminarObservable
            )

        val opcionesObservable =
            arrayOf(
                "Seleccionar...",
                "Meristemo",
                "Flor",
                "Entre-nudo",
                "Hoja",
                "Brazo",
                "Raíz",
                "Todo"
            )

        spPuntoVisible.adapter =
            ArrayAdapter(
                requireContext(),
                android.R.layout.simple_spinner_dropdown_item,
                opcionesObservable
            )

        btnEliminar.setOnClickListener {

            // Evita que queden 0 filas
            if (contenedor.childCount > 1) {

                contenedor.removeView(vistaFila)

            } else {

                Toast.makeText(
                    requireContext(),
                    "Debe haber al menos un observable",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        contenedor.addView(vistaFila)
    }

    private fun actualizarMenuEspecieTipo(
        tipoSeleccionado: String,
        spEspecieTipo: Spinner
    ) {

        // Filtramos por el tipo (Ej. "Plaga")
        val opcionesFiltradas =
            catalogoCompleto.filter {
                it.tipo == tipoSeleccionado
            }

        // Sacamos solo los nombres
        val nombresParaElMenu =
            opcionesFiltradas
                .map { it.nombre }
                .toMutableList()

        // Agregamos las opciones por defecto
        nombresParaElMenu.add(
            0,
            "Seleccionar..."
        )

        nombresParaElMenu.add(
            "Otro"
        )

        // Llenamos el menú
        spEspecieTipo.adapter =
            ArrayAdapter(
                requireContext(),
                android.R.layout.simple_spinner_dropdown_item,
                nombresParaElMenu
            )
    }

    private suspend fun subirFotosDelReporte(
        idReporte: Int,
        tokenParaApi: String
    ): Boolean = withContext(Dispatchers.IO) {

        val archivosTemporales =
            mutableListOf<File>()

        try {

            val contentResolver =
                requireContext().contentResolver

            val partesFotos =
                fotosSeleccionadas.mapIndexed { indice, uri ->

                    val mimeType =
                        contentResolver.getType(uri)
                            ?: "image/jpeg"

                    val extension =
                        MimeTypeMap.getSingleton()
                            .getExtensionFromMimeType(mimeType)
                            ?: "jpg"

                    val archivoTemporal =
                        File.createTempFile(
                            "evidencia_${indice}_",
                            ".$extension",
                            requireContext().cacheDir
                        )

                    contentResolver
                        .openInputStream(uri)
                        ?.use { input ->

                            archivoTemporal
                                .outputStream()
                                .use { output ->

                                    input.copyTo(output)
                                }
                        }
                        ?: throw Exception(
                            "No se pudo leer una fotografía"
                        )

                    archivosTemporales.add(
                        archivoTemporal
                    )

                    val cuerpoFoto =
                        RequestBody.create(
                            MediaType.parse(mimeType),
                            archivoTemporal
                        )

                    MultipartBody.Part.createFormData(
                        "fotos",
                        archivoTemporal.name,
                        cuerpoFoto
                    )
                }

            val idReporteBody =
                RequestBody.create(
                    MediaType.parse("text/plain"),
                    idReporte.toString()
                )

            val response =
                RetrofitClient.apiService
                    .subirFotosEvidencia(
                        token = tokenParaApi,
                        idReporte = idReporteBody,
                        fotos = partesFotos
                    )

            response.isSuccessful

        } catch (e: Exception) {

            if (e is CancellationException) throw e

            android.util.Log.e(
                "API_AGRISPHERE",
                "Error subiendo fotografías: ${e.message}"
            )

            false

        } finally {

            archivosTemporales.forEach { archivo ->

                if (archivo.exists()) {
                    archivo.delete()
                }
            }
        }
    }
}