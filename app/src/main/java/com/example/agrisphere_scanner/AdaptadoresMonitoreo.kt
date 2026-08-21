package com.example.agrisphere_scanner

import android.content.res.ColorStateList
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.FragmentActivity
import androidx.recyclerview.widget.RecyclerView

class MonitoreoAdapter(
    private val listaReportes: List<ReporteHistorialData>,
    private val onItemClick: ((ReporteHistorialData) -> Unit)? = null
) : RecyclerView.Adapter<MonitoreoAdapter.MonitoreoViewHolder>() {

    class MonitoreoViewHolder(
        itemView: View
    ) : RecyclerView.ViewHolder(itemView) {

        val tvUrgenciaMonitoreo: TextView =
            itemView.findViewById(
                R.id.tvUrgenciaMonitoreo
            )

        val tvTipoObservacion: TextView =
            itemView.findViewById(
                R.id.tvTipoObservacion
            )

        val tvDetalleZona: TextView =
            itemView.findViewById(
                R.id.tvDetalleZona
            )

        val tvHoraMonitoreo: TextView =
            itemView.findViewById(
                R.id.tvHoraMonitoreo
            )
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): MonitoreoViewHolder {

        val view =
            LayoutInflater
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

        val reporte =
            listaReportes[position]

        holder.tvUrgenciaMonitoreo.text =
            "Reporte #${reporte.id_reporte}"

        holder.tvTipoObservacion.text =
            reporte.nombre_usuario

        holder.tvDetalleZona.text =
            "Invernadero ${reporte.id_invernadero}"

        holder.tvHoraMonitoreo.text =
            reporte.fecha_registro

        val nivel =
            reporte.nivel_infestacion
                .trim()
                .lowercase()

        val colorFondo: Int
        val colorTexto: Int

        when {

            nivel.contains("crítico") ||
                    nivel.contains("critico") -> {

                colorFondo =
                    Color.parseColor("#FEE2E2")

                colorTexto =
                    Color.parseColor("#DC2626")
            }

            nivel.contains("alerta") ||
                    nivel.contains("warning") -> {

                colorFondo =
                    Color.parseColor("#FEF3C7")

                colorTexto =
                    Color.parseColor("#D97706")
            }

            nivel.contains("estable") ||
                    nivel.contains("normal") -> {

                colorFondo =
                    Color.parseColor("#D1FAE5")

                colorTexto =
                    Color.parseColor("#059669")
            }

            else -> {

                colorFondo =
                    Color.parseColor("#E5E7EB")

                colorTexto =
                    Color.parseColor("#4B5563")
            }
        }

        holder.tvUrgenciaMonitoreo.backgroundTintList =
            ColorStateList.valueOf(
                colorFondo
            )

        holder.tvUrgenciaMonitoreo.setTextColor(
            colorTexto
        )

        holder.itemView.setOnClickListener {

            if (onItemClick != null) {

                onItemClick.invoke(
                    reporte
                )

            } else {

                val activity =
                    holder.itemView.context
                            as? FragmentActivity

                activity
                    ?.supportFragmentManager
                    ?.beginTransaction()
                    ?.replace(
                        R.id.contenedorFragmentos,
                        DetalleMonitoreoFragment.newInstance(
                            reporte.id_reporte
                        )
                    )
                    ?.addToBackStack(null)
                    ?.commit()
            }
        }
    }

    override fun getItemCount(): Int =
        listaReportes.size
}