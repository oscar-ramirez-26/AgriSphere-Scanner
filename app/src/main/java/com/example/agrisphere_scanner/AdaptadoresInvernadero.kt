package com.example.agrisphere_scanner

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

// 1. Modelos de datos (datos estáticos por ahora)
data class TrabajadorDummy(
    val nombre: String,
    val zona: String,
    val tituloNovedad: String,
    val detalleNovedad: String,
    val fiabilidad: String
)

data class InvernaderoDummy(
    val nombre: String,
    val trabajadores: List<TrabajadorDummy>
)

// 2. Adaptador de la lista horizontal de trabajadores
class TrabajadorAdapter(private val trabajadores: List<TrabajadorDummy>) : RecyclerView.Adapter<TrabajadorAdapter.TrabajadorViewHolder>() {

    class TrabajadorViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvNombre: TextView = view.findViewById(R.id.tvNombreTrabajador)
        val tvZona: TextView = view.findViewById(R.id.tvZonaTrabajador)
        val tvNovedadTitulo: TextView = view.findViewById(R.id.tvNovedadTitulo)
        val tvNovedadDetalle: TextView = view.findViewById(R.id.tvNovedadDetalle)
        val tvFiabilidad: TextView = view.findViewById(R.id.tvFiabilidad)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TrabajadorViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_trabajador, parent, false)
        return TrabajadorViewHolder(view)
    }

    override fun onBindViewHolder(holder: TrabajadorViewHolder, position: Int) {
        val trabajador = trabajadores[position]
        holder.tvNombre.text = trabajador.nombre
        holder.tvZona.text = trabajador.zona
        holder.tvNovedadTitulo.text = trabajador.tituloNovedad
        holder.tvNovedadDetalle.text = trabajador.detalleNovedad
        holder.tvFiabilidad.text = trabajador.fiabilidad
    }

    override fun getItemCount() = trabajadores.size
}

// 3. Adaptador de invernaderos para la lista vertical (principal)
class InvernaderoAdapter(private val invernaderos: List<InvernaderoDummy>) : RecyclerView.Adapter<InvernaderoAdapter.InvernaderoViewHolder>() {

    class InvernaderoViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvTitulo: TextView = view.findViewById(R.id.tvTituloInvernadero)
        val tvAsignados: TextView = view.findViewById(R.id.tvAsignados)
        val rvTrabajadores: RecyclerView = view.findViewById(R.id.rvTrabajadores)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): InvernaderoViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_invernadero, parent, false)
        return InvernaderoViewHolder(view)
    }

    override fun onBindViewHolder(holder: InvernaderoViewHolder, position: Int) {
        val invernadero = invernaderos[position]
        holder.tvTitulo.text = invernadero.nombre
        holder.tvAsignados.text = "${invernadero.trabajadores.size} Asignados"

        // Mete la lista horizontal dentro de la vertical
        holder.rvTrabajadores.layoutManager = LinearLayoutManager(holder.itemView.context, LinearLayoutManager.HORIZONTAL, false)
        holder.rvTrabajadores.adapter = TrabajadorAdapter(invernadero.trabajadores)
    }

    override fun getItemCount() = invernaderos.size
}