package com.example.agrisphere_scanner

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class InvernaderoAdapter(
    private val invernaderos: List<InvernaderoResumen>
) : RecyclerView.Adapter<InvernaderoAdapter.InvernaderoViewHolder>() {

    class InvernaderoViewHolder(
        view: View
    ) : RecyclerView.ViewHolder(view) {

        val tvTitulo: TextView =
            view.findViewById(R.id.tvTituloInvernadero)

        val tvEstado: TextView =
            view.findViewById(R.id.tvEstadoInvernadero)

        val tvCultivo: TextView =
            view.findViewById(R.id.tvCultivoInvernadero)

        val tvResponsable: TextView =
            view.findViewById(R.id.tvResponsableInvernadero)

        val tvRevision: TextView =
            view.findViewById(R.id.tvRevisionInvernadero)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): InvernaderoViewHolder {

        val view =
            LayoutInflater.from(parent.context)
                .inflate(
                    R.layout.item_invernadero,
                    parent,
                    false
                )

        return InvernaderoViewHolder(view)
    }

    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(
        holder: InvernaderoViewHolder,
        position: Int
    ) {

        val invernadero =
            invernaderos[position]

        holder.tvTitulo.text =
            invernadero.nombre

        holder.tvEstado.text =
            invernadero.estado.uppercase()

        holder.tvCultivo.text =
            "Cultivo: ${
                invernadero.cultivo
                    ?.takeIf { it.isNotBlank() }
                    ?: "No especificado"
            }"

        holder.tvResponsable.text =
            "Responsable: ${
                invernadero.responsable
                    ?.takeIf { it.isNotBlank() }
                    ?: "No asignado"
            }"

        holder.tvRevision.text =
            "Última revisión: ${
                invernadero.ultima_revision
                    ?.takeIf { it.isNotBlank() }
                    ?: "Sin registro"
            }"
    }

    override fun getItemCount(): Int =
        invernaderos.size
}