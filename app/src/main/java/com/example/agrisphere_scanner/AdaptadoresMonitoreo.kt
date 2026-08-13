package com.example.agrisphere_scanner

import android.content.res.ColorStateList
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

// ==========================================
// MODELO DUMMY ANTIGUO
// ==========================================
data class RegistroMonitoreoDummy(
    val urgencia: String,
    val tipo: String,
    val zona: String,
    val descripcion: String,
    val hora: String
)

// ==========================================
// CATÁLOGO DE OBSERVABLES
// Lo usa el formulario de monitoreo.
// ==========================================
data class CatalogoObservable(
    val id_observable: Int,
    val tipo: String,
    val nombre: String,
    val descripcion: String?
)

// ==========================================
// ADAPTADOR DEL HISTORIAL DE MONITOREO
// ==========================================
class MonitoreoAdapter(
    private val registros: List<ReporteHistorialData>
) : RecyclerView.Adapter<MonitoreoAdapter.MonitoreoViewHolder>() {

    class MonitoreoViewHolder(view: View) :
        RecyclerView.ViewHolder(view) {

        val tvUrgencia: TextView =
            view.findViewById(R.id.tvUrgenciaMonitoreo)

        val tvTipo: TextView =
            view.findViewById(R.id.tvTipoObservacion)

        val tvZona: TextView =
            view.findViewById(R.id.tvDetalleZona)

        val tvDescripcion: TextView =
            view.findViewById(R.id.tvDetalleDescripcion)

        val tvHora: TextView =
            view.findViewById(R.id.tvHoraMonitoreo)

        val ivIconoTipo: ImageView =
            view.findViewById(R.id.ivIconoTipo)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): MonitoreoViewHolder {

        val view = LayoutInflater
            .from(parent.context)
            .inflate(
                R.layout.item_registro_monitoreo,
                parent,
                false
            )

        return MonitoreoViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: MonitoreoViewHolder,
        position: Int
    ) {

        val registro = registros[position]

        holder.tvUrgencia.text =
            "Reporte #${registro.id_reporte}"

        holder.tvTipo.text =
            "Usuario ${registro.id_usuario}"

        holder.tvZona.text =
            "Invernadero ${registro.id_invernadero}"

        holder.tvDescripcion.text =
            "Registro de monitoreo agrícola"

        holder.tvHora.text =
            registro.fecha_registro

        holder.tvUrgencia.setTextColor(
            Color.parseColor("#059669")
        )

        holder.tvUrgencia.backgroundTintList =
            ColorStateList.valueOf(
                Color.parseColor("#D1FAE5")
            )

        holder.ivIconoTipo.setImageResource(
            R.drawable.baseline_bug_report_24
        )

        holder.ivIconoTipo.imageTintList =
            ColorStateList.valueOf(
                Color.parseColor("#059669")
            )
    }

    override fun getItemCount(): Int {
        return registros.size
    }
}