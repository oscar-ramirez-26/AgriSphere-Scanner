package com.example.agrisphere_scanner

import android.content.res.ColorStateList
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

// 1. MODELO DE DATOS
data class RegistroMonitoreoDummy(
    val urgencia: String,    // "Crítico", "Alerta", "Estable"
    val tipo: String,        // "Plaga", "Enfermedad", "Benéficos"
    val zona: String,
    val descripcion: String,
    val hora: String
)
// 2. CATALOGO DE MENU OBSERVABLE
data class CatalogoObservable(
    val id_observable: Int,
    val tipo: String,
    val nombre: String,
    val descripcion: String?
)
// 3. ADAPTADOR
class MonitoreoAdapter(
    private val registros: List<ReporteHistorialData>
) : RecyclerView.Adapter<MonitoreoAdapter.MonitoreoViewHolder>() {

    class MonitoreoViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvUrgencia: TextView = view.findViewById(R.id.tvUrgenciaMonitoreo)
        val tvTipo: TextView = view.findViewById(R.id.tvTipoObservacion)
        val tvZona: TextView = view.findViewById(R.id.tvDetalleZona)
        val tvDescripcion: TextView = view.findViewById(R.id.tvDetalleDescripcion)
        val tvHora: TextView = view.findViewById(R.id.tvHoraMonitoreo)
        val ivIconoTipo: ImageView = view.findViewById(R.id.ivIconoTipo)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MonitoreoViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_registro_monitoreo, parent, false)
        return MonitoreoViewHolder(view)
    }

    override fun onBindViewHolder(holder: MonitoreoViewHolder, position: Int) {
        val registro = registros[position]

        // Textos básicos (ahora apuntando a las variables reales de ReporteHistorialData)
        holder.tvUrgencia.text = "● ${registro.nivel_infestacion}"
        holder.tvTipo.text = registro.tipo_observacion
        holder.tvZona.text = "${registro.zona} - ${registro.seccion}"
        holder.tvDescripcion.text = registro.notas ?: "Sin notas adicionales"

        // Si fecha_registro viene como String en tu modelo, esto funcionará directo.
        // Si viene como Date, le agregas .toString() al final.
        holder.tvHora.text = registro.fecha_registro.toString()

        // Colores de la etiqueta de urgencia
        when (registro.nivel_infestacion ?: "") {
            "Crítico" -> {
                holder.tvUrgencia.setTextColor(Color.parseColor("#DC2626")) // Rojo oscuro
                holder.tvUrgencia.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#FEE2E2")) // Rojo claro
            }
            "Alerta" -> {
                holder.tvUrgencia.setTextColor(Color.parseColor("#F59E0B")) // Naranja/Amarillo
                holder.tvUrgencia.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#FEF3C7")) // Naranja claro
            }
            "Estable" -> {
                holder.tvUrgencia.setTextColor(Color.parseColor("#059669")) // Verde
                holder.tvUrgencia.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#D1FAE5")) // Verde claro
            }
        }

        // Ícono y color del tipo de observación
        when (registro.tipo_observacion ?: "") {
            "Plaga" -> {
                holder.ivIconoTipo.setImageResource(R.drawable.baseline_bug_report_24)
                holder.ivIconoTipo.imageTintList = ColorStateList.valueOf(Color.parseColor("#DC2626"))
            }
            "Enfermedad" -> {
                holder.ivIconoTipo.setImageResource(R.drawable.round_warning_24)
                holder.ivIconoTipo.imageTintList = ColorStateList.valueOf(Color.parseColor("#F59E0B"))
            }
            "Benéficos" -> {
                holder.ivIconoTipo.setImageResource(R.drawable.round_align_vertical_center_24)
                holder.ivIconoTipo.imageTintList = ColorStateList.valueOf(Color.parseColor("#059669"))
            }
        }
    }

    override fun getItemCount() = registros.size
}