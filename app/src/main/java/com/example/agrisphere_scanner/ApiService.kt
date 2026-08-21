package com.example.agrisphere_scanner

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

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
data class AsistenciaRequest(
    val worker_id: Int
)

data class AsistenciaData(
    val worker_id: Int,
    val event: String,
    val status: String,
    val timestamp: String
)

data class AsistenciaResponse(
    val status: String,
    val message: String,
    val data: AsistenciaData
)

data class SolicitarCodigoRequest(
    val correo: String
)

data class VerificarCodigoRequest(
    val correo: String,
    val codigo_otp: String
)

data class ResetPasswordRequest(
    val reset_token: String,
    val nueva_password: String
)

data class GenericMessageResponse(
    val message: String,
    val status: String? = null
)

data class VerificarCodigoResponse(
    val message: String? = null,
    val reset_token: String // Atrapa el token enviado por el backend
)

data class InvernaderoResumen(
    val nombre: String,
    val cultivo: String?,
    val estado: String,
    val ultima_revision: String?,
    val responsable: String?
)

data class PlantaRetiradaResumen(
    val tipo_problema: String,
    val cantidad: Int
)

data class DashboardResponse(
    val status: String,
    val usuario: String,
    val fecha_hora_servidor: String,
    val plagas_detectadas: Int,
    val insectos_beneficos: Int,
    val focos_enfermedad: Int,
    val nivel_alerta: String,
    val invernaderos: List<InvernaderoResumen>,
    val plantas_retiradas: List<PlantaRetiradaResumen>
)

data class CatalogoObservable(
    val id_observable: Int,
    val tipo: String,
    val nombre: String,
    val descripcion: String? = null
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
    val temperatura: Double? = null,
    val humedad: Double? = null,
    val tipo_observacion: String,
    val especie_tipo: String,
    val nivel_infestacion: String,
    val notas: String?,
    val observables: List<ObservableRequest>
)

data class ReporteMonitoreoResponse(
    val id_reporte: Int,
    val fecha_registro: String,
    val id_invernadero: Int,
    val id_usuario: Int
)

data class ReporteHistorialData(
    val id_reporte: Int,
    val fecha_registro: String,
    val id_invernadero: Int,
    val id_usuario: Int,
    val nombre_usuario: String,
    val nivel_infestacion: String
)

data class HistorialResponse(
    val status: String,
    val message: String,
    val data: List<ReporteHistorialData>
)

data class ObservableDetalle(
    val punto_visible: String,
    val cantidad: Int
)

data class EvidenciaDetalle(
    val url_foto: String
)

data class ReporteMonitoreoDetalleData(
    val id_reporte: Int,
    val fecha_registro: String,
    val id_invernadero: Int,
    val id_usuario: Int,
    val nombre_usuario: String,
    val zona: String,
    val seccion: String,
    val temperatura: Double?,
    val humedad: Double?,
    val tipo_observacion: String,
    val especie_tipo: String,
    val nivel_infestacion: String,
    val notas: String?,
    val observables: List<ObservableDetalle>,
    val evidencias: List<EvidenciaDetalle>
)

data class DetalleMonitoreoResponse(
    val status: String,
    val data: ReporteMonitoreoDetalleData
)

data class PerfilEmpleadoData(
    val id_empleado: Int,
    val nombre_completo: String,
    val rol: String,
    val departamento: String?,
    val nombre_supervisor: String?,
    val fecha_hora_servidor: String,
    val qr_string: String
)

data class PerfilEmpleadoResponse(
    val status: String,
    val data: PerfilEmpleadoData
)

data class EscanerRequest(
    val qr_string: String
)

data class EscanerResponse(
    val status: String,
    val acceso: Boolean,
    val mensaje: String,
    val nombre: String? = null,
    val puesto: String? = null
)

data class ZonaAsignada(
    val invernadero_id: Int,
    val nombre: String,
    val cultivo: String? = null,
    val estado: String
)

data class AsignacionesResponse(
    val status: String,
    val usuario_id: Int,
    val nombre: String,
    val asignaciones: List<ZonaAsignada>
)

data class ReporteAsistenciaRow(
    val fecha: String,
    val worker_id: Int,
    val minutos_retardo: Int,
    val minutos_salida_anticipada: Int,
    val horas_totales: Double,
    val horas_ordinarias: Double,
    val horas_extra: Double
)

data class ReporteAsistenciaResponse(
    val status: String,
    val data: List<ReporteAsistenciaRow>
)

data class PermisoRequest(
    val worker_id: Int,
    val fecha_permiso: String,
    val motivo: String
)

data class PermisoResponse(
    val status: String,
    val message: String
)

// ==========================================
// MODELOS DEL QR DEL TRABAJADOR
// ==========================================

data class QrUsuarioData(
    val qr_string_data: String,
    val expires_in_seconds: Int
)

data class QrUsuarioResponse(
    val status: String,
    val data: QrUsuarioData
)

// ==========================================
// MODELOS DE LISTA DE EMPLEADOS
// ==========================================

data class EmpleadoResumen(
    val id_empleado: Int,
    val nombre_completo: String,
    val rol: String,
    val departamento: String?,
    val estatus: String?
)

data class ListaEmpleadosResponse(
    val status: String,
    val data: List<EmpleadoResumen>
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
        @Header("Authorization") token: String,
        @Body request: AsistenciaRequest
    ): Response<AsistenciaResponse>

    @GET("api/auth/empleados/me")
    suspend fun obtenerPerfilEmpleado(
        @Header("Authorization") token: String
    ): Response<PerfilEmpleadoResponse>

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

    @POST("api/auth/permisos")
    suspend fun registrarPermiso(
        @Header("Authorization") token: String,
        @Body request: PermisoRequest
    ): Response<PermisoResponse>

    @GET("api/dashboard/resumen")
    suspend fun obtenerDashboard(
        @Header("Authorization") token: String
    ): Response<DashboardResponse>

    @POST("api/escaner/validar")
    suspend fun validarQr(
        @Header("Authorization") token: String,
        @Body request: EscanerRequest
    ): Response<EscanerResponse>

    @GET("api/escaner/api/usuarios/{usuario_id}/asignaciones")
    suspend fun obtenerAsignaciones(
        @Header("Authorization") token: String,
        @Path("usuario_id") usuarioId: Int
    ): Response<AsignacionesResponse>

    @GET("api/auth/asistencia/reporte")
    suspend fun obtenerReporteAsistencia(
        @Header("Authorization") token: String,
        @retrofit2.http.Query("fecha_inicio") fechaInicio: String,
        @retrofit2.http.Query("fecha_fin") fechaFin: String,
        @retrofit2.http.Query("worker_id") workerId: Int? = null
    ): Response<ReporteAsistenciaResponse>

    @GET("api/auth/usuarios/me/qr")
    suspend fun obtenerMiQr(
        @Header("Authorization") token: String,
        @retrofit2.http.Query("latitud") latitud: Double,
        @retrofit2.http.Query("longitud") longitud: Double
    ): Response<QrUsuarioResponse>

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

    @GET("api/auth/empleados")
    suspend fun obtenerEmpleados(
        @Header("Authorization") token: String
    ): Response<ListaEmpleadosResponse>

    @Multipart
    @POST("api/monitoreo/subir-fotos")
    suspend fun subirFotosEvidencia(
        @Header("Authorization") token: String,
        @Part("id_reporte") idReporte: okhttp3.RequestBody,
        @Part fotos: List<okhttp3.MultipartBody.Part>
    ): Response<FotosResponse>

    @GET("api/monitoreo/catalogos/observables")
    suspend fun obtenerCatalogosObservables(
        @Header("Authorization") token: String // Solo si tu endpoint requiere token
    ): Response<List<CatalogoObservable>>

    @GET("api/monitoreo/reportes/{id_reporte}")
    suspend fun obtenerDetalleMonitoreo(
        @Header("Authorization") token: String,
        @Path("id_reporte") idReporte: Int
    ): Response<DetalleMonitoreoResponse>

}