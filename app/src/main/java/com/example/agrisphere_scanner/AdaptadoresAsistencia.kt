package com.example.agrisphere_scanner

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import android.content.res.ColorStateList

// 1. MODELO DE DATOS
data class RegistroAsistenciaDummy(
    val nombre: String,
    val ubicacion: String,
    val estado: String, // "Asistencia", "Retardo", "Falta"
    val hora: String
)

// 2. ADAPTADOR
  class AsistenciaAdapter(private val registros: List<RegistroAsistenciaDummy>,
  private val onItemClick: () -> Unit
): RecyclerView.Adapter<AsistenciaAdapter.AsistenciaViewHolder>() {

    class AsistenciaViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvNombre: TextView = view.findViewById(R.id.tvNombreRegistro)
        val tvSubtitulo: TextView = view.findViewById(R.id.tvSubtituloRegistro)
        val tvEtiquetaEstado: TextView = view.findViewById(R.id.tvEtiquetaEstado)
        val tvHora: TextView = view.findViewById(R.id.tvHoraRegistro)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AsistenciaViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_registro_asistencia, parent, false)
        return AsistenciaViewHolder(view)
    }

    override fun onBindViewHolder(holder: AsistenciaViewHolder, position: Int) {
        val registro = registros[position]
        holder.tvNombre.text = registro.nombre
        holder.tvSubtitulo.text = registro.ubicacion
        holder.tvHora.text = registro.hora

        // Configurar el texto de la etiqueta
        holder.tvEtiquetaEstado.text = "● ${registro.estado}"

        // Cambia el color del texto y el tinte del fondo dependiendo del estado
        when (registro.estado) {
            "Asistencia" -> {
                holder.tvEtiquetaEstado.setTextColor(Color.parseColor("#059669"))
                holder.tvEtiquetaEstado.backgroundTintList =
                    ColorStateList.valueOf(Color.parseColor("#D1FAE5"))
            }

            "Retardo" -> {
                holder.tvEtiquetaEstado.setTextColor(Color.parseColor("#D97706"))
                holder.tvEtiquetaEstado.backgroundTintList =
                    ColorStateList.valueOf(Color.parseColor("#FEF3C7"))
            }

            "Falta" -> {
                holder.tvEtiquetaEstado.setTextColor(Color.parseColor("#DC2626"))
                holder.tvEtiquetaEstado.backgroundTintList =
                    ColorStateList.valueOf(Color.parseColor("#FEE2E2"))
            }
        }
        holder.itemView.setOnClickListener {
            onItemClick()
        }
    }

        override fun getItemCount() = registros.size
    }
class EmpleadoAsistenciaAdapter(
    private val empleados: List<EmpleadoResumen>,
    private val onItemClick: (EmpleadoResumen) -> Unit
) : RecyclerView.Adapter<EmpleadoAsistenciaAdapter.EmpleadoViewHolder>() {

    class EmpleadoViewHolder(
        view: View
    ) : RecyclerView.ViewHolder(view) {

        val tvInicial: TextView =
            view.findViewById(
                R.id.tvInicialEmpleado
            )

        val tvNombre: TextView =
            view.findViewById(
                R.id.tvNombreEmpleadoLista
            )

        val tvArea: TextView =
            view.findViewById(
                R.id.tvAreaEmpleadoLista
            )

        val tvId: TextView =
            view.findViewById(
                R.id.tvIdEmpleadoLista
            )

        val tvEstado: TextView =
            view.findViewById(
                R.id.tvEstadoEmpleadoLista
            )
    }


    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): EmpleadoViewHolder {

        val view =
            LayoutInflater.from(parent.context)
                .inflate(
                    R.layout.item_empleado_asistencia,
                    parent,
                    false
                )

        return EmpleadoViewHolder(view)
    }


    override fun onBindViewHolder(
        holder: EmpleadoViewHolder,
        position: Int
    ) {

        val empleado =
            empleados[position]

        holder.tvNombre.text =
            empleado.nombre_completo

        holder.tvInicial.text =
            empleado.nombre_completo
                .trim()
                .firstOrNull()
                ?.uppercaseChar()
                ?.toString()
                ?: "?"

        holder.tvArea.text =
            empleado.departamento
                ?.takeIf { it.isNotBlank() }
                ?: empleado.rol

        holder.tvId.text =
            "ID: ${empleado.id_empleado}"

        holder.tvEstado.text =
            empleado.estatus
                ?.uppercase()
                ?: "ACTIVO"

        holder.itemView.setOnClickListener {

            onItemClick(empleado)
        }
    }


    override fun getItemCount(): Int =
        empleados.size
}