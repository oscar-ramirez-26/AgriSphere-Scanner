package com.example.agrisphere_scanner

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part

// ==========================================
// MODELOS DEL LOGIN
// ==========================================
data class Ubicacion(
    val latitud: Double,
    val longitud: Double
)

data class LoginRequest(
    val usuario: String,
    val password: String,
    val ui_device: String,
    val ubicacion: Ubicacion? = null
)

data class TokenDataResponse(
    val access_token: String,
    val usuario_id: Int,
    val rol: String
)

data class LoginResponse(
    val message: String,
    val data: TokenDataResponse
)

// ==========================================
// MODELOS DE EMPRESA
// ==========================================
data class EmpresaConfigRequest(
    val nombre: String,
    val geocerca_latitud: Double,
    val geocerca_longitud: Double,
    val geocerca_radio_metros: Int
)

data class EmpresaConfigResponse(
    val status: String,
    val message: String
)

// ==========================================
// MODELOS DE ASISTENCIA
// ==========================================
data class AsistenciaRequest(val worker_id: Int)

data class AsistenciaResponse(
    val status: String,
    val message: String
)

data class SolicitarCodigoRequest(
    val correo: String
)

data class VerificarCodigoRequest(
    val correo: String,
    val codigo_otp: String
)

data class ResetPasswordRequest(
    val correo: String,
    val reset_token: String,
    val nueva_password: String
)

// Respuesta genérica para cuando el server solo dice "Ok, correo enviado" o "Código correcto"
data class GenericMessageResponse(
    val message: String,
    val status: String? = null
)

data class VerificarCodigoResponse(
    val message: String? = null,
    val reset_token: String // Atrapa el token enviado por el backend
)

// ==========================================
// MODELOS TEMPORALES (Hasta confirmar backend)
// ==========================================
data class DashboardResponse(
    val message: String? = null
    // TODO: Agregar los campos reales cuando se revise el backend
)

data class FotosResponse(
    val status: String,
    val message: String,
    val urls: List<String>
)

// ==========================================
// MODELOS DE MONITOREO Y REPORTES
// ==========================================
data class ObservableRequest(
    val punto_visible: String,
    val cantidad: Int
)

data class ReporteMonitoreoRequest(
    val id_invernadero: Int,
    val id_usuario: Int,
    val zona: String,
    val seccion: String,
    val tipo_observacion: String,
    val especie_tipo: String,
    val nivel_infestacion: String,
    val notas: String?, // Opcional, puede ir null
    val observables: List<ObservableRequest>
)

data class ReporteMonitoreoResponse(
    val status: String,
    val message: String,
    val id_generado: Int
)

data class ReporteHistorialData(
    val id_reporte: Int,
    val id_invernadero: Int,
    val id_usuario: Int,
    val zona: String,
    val seccion: String,
    val plagas_detectadas: Int,    //
    val focos_enfermedad: Int,     //
    val insectos_beneficos: Int,   //
    val especie_tipo: String,
    val tipo_observacion: String,
    val nivel_infestacion: String,
    val notas: String?,
    val fecha_registro: String
)

data class HistorialResponse(
    val status: String,
    val message: String,
    val data: List<ReporteHistorialData>
)

// ==========================================
// LAS RUTAS (EL MENÚ)
// ==========================================
interface ApiService {

    // 1. ENDPOINT DE LOGIN
    @POST("api/auth/login")
    suspend fun iniciarSesion(
        @Body request: LoginRequest
    ): Response<LoginResponse>

    // 2. ENDPOINT DE EMPRESA
    @POST("api/auth/empresa/parametros")
    suspend fun configurarEmpresa(
        @Header("Authorization") token: String,
        @Body request: EmpresaConfigRequest
    ): Response<EmpresaConfigResponse>

    // 3. ENDPOINT DE ASISTENCIA
    @POST("api/auth/asistencia/registrar")
    suspend fun registrarAsistencia(
        @Body request: AsistenciaRequest
    ): Response<AsistenciaResponse>

    // 4. ENDPOINTS DE RECUPERACIÓN (INV-22)
    @POST("api/auth/recuperar-password")
    suspend fun solicitarCodigoRecuperacion(
        @Body request: com.example.agrisphere_scanner.SolicitarCodigoRequest
    ): Response<com.example.agrisphere_scanner.GenericMessageResponse>

    @POST("api/auth/verificar-codigo")
    suspend fun verificarCodigoOtp(
        @Body request: com.example.agrisphere_scanner.VerificarCodigoRequest
    ): Response<com.example.agrisphere_scanner.VerificarCodigoResponse>

    @POST("api/auth/reset-password")
    suspend fun cambiarPasswordFinal(
        @Body request: com.example.agrisphere_scanner.ResetPasswordRequest
    ): Response<com.example.agrisphere_scanner.GenericMessageResponse>

    @GET("api/dashboard/resumen")
    suspend fun obtenerDashboard(
        @Header("Authorization") token: String
    ): Response<DashboardResponse>

    // ENDPOINT PARA EL FORMULARIO
    @POST("api/monitoreo/reportes")
    suspend fun enviarReporteMonitoreo(
        @Header("Authorization") token: String,
        @Body request: ReporteMonitoreoRequest
    ): Response<ReporteMonitoreoResponse>

    // ENDPOINT PARA EL HISTORIAL
    @GET("api/monitoreo/reportes/historial")
    suspend fun obtenerHistorialMonitoreo(
        @Header("Authorization") token: String,
        @retrofit2.http.Query("fecha") fecha: String? = null,
        @retrofit2.http.Query("id_invernadero") idInvernadero: Int? = null,
        @retrofit2.http.Query("id_usuario") idUsuario: Int? = null
    ): Response<HistorialResponse>

    @Multipart
    @POST("api/monitoreo/subir-fotos")
    suspend fun subirFotosEvidencia(
        @Header("Authorization") token: String,
        @Part fotos: List<okhttp3.MultipartBody.Part> // Lista de imágenes
    ): Response<FotosResponse>

    @GET("api/monitoreo/catalogos/observables")
    suspend fun obtenerCatalogosObservables(
        @Header("Authorization") token: String // Solo si tu endpoint requiere token
    ): Response<List<CatalogoObservable>>

}