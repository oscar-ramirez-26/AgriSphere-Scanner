package com.example.agrisphere_scanner

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.GET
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
// MODELOS DE MONITOREO
// ==========================================
data class ReporteMonitoreoResponse(
    val id_reporte: Int,
    val fecha_registro: String,
    val id_invernadero: Int,
    val id_usuario: Int
)

data class HistorialResponse(
    val status: String,
    val message: String,
    val data: List<ReporteMonitoreoResponse>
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

    @GET("api/monitoreo/reportes/historial")
    suspend fun obtenerHistorialMonitoreo(
        @Query("fecha") fecha: String? = null,
        @Query("id_invernadero") idInvernadero: Int? = null,
        @Query("id_usuario") idUsuario: Int? = null
    ): Response<HistorialResponse>
}