package com.example.proyecto_gestion_estudiantes.adapter

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.Button
import android.widget.TextView
import com.example.proyecto_gestion_estudiantes.EditarHorariosActivity
import com.example.proyecto_gestion_estudiantes.R
import com.example.proyecto_gestion_estudiantes.database.DBHelper
import com.example.proyecto_gestion_estudiantes.model.Horario

class HorarioAdapter(
    private val context: Context,
    private var horarios: List<Horario>
) : BaseAdapter() {

    override fun getCount() = horarios.size
    override fun getItem(position: Int) = horarios[position]
    override fun getItemId(position: Int) = horarios[position].id.toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {

        val view = convertView ?: LayoutInflater.from(context)
            .inflate(R.layout.item_horarios, parent, false)

        val horario = horarios[position]

        view.findViewById<TextView>(R.id.txtNombreCursoHorario).text = horario.nombreHorario
        view.findViewById<TextView>(R.id.txtHora).text = horario.horario
        view.findViewById<TextView>(R.id.txtTurno).text = horario.nombreCurso
        view.findViewById<TextView>(R.id.txtModalidad).text = horario.modalidad

        // EDITAR
        view.findViewById<Button>(R.id.btnEditarHorario).setOnClickListener {
            val intent = Intent(context, EditarHorariosActivity::class.java)
            intent.putExtra("id", horario.id)
            context.startActivity(intent)
        }

        // ELIMINAR
        view.findViewById<Button>(R.id.btnEliminarHorario).setOnClickListener {
            val db = DBHelper(context)
            db.eliminarHorario(horario.id)
            actualizarLista(db.obtenerHorarios())
        }

        return view
    }

    fun actualizarLista(nuevaLista: List<Horario>) {
        horarios = nuevaLista
        notifyDataSetChanged()
    }
}