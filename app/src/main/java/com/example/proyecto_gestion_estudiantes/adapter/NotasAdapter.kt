package com.example.proyecto_gestion_estudiantes.adapter

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.Button
import android.widget.TextView
import com.example.proyecto_gestion_estudiantes.EditarNotasActivity
import com.example.proyecto_gestion_estudiantes.R
import com.example.proyecto_gestion_estudiantes.database.DBHelper
import com.example.proyecto_gestion_estudiantes.model.Notas

class NotasAdapter(
    private val context: Context,
    private var notas: List<Notas>
) : BaseAdapter() {

    override fun getCount() = notas.size
    override fun getItem(position: Int) = notas[position]
    override fun getItemId(position: Int) = notas[position].id.toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view = convertView ?: LayoutInflater.from(context)
            .inflate(R.layout.item_notas, parent, false)

        val nota = notas[position]

        view.findViewById<TextView>(R.id.txtCodigoEstudiante).text = nota.estudianteCodigo
        view.findViewById<TextView>(R.id.txtNombreEstudiante).text = nota.nombreEstudiante
        view.findViewById<TextView>(R.id.txtNombreCurso).text = nota.nombreCurso
        view.findViewById<TextView>(R.id.txtNota1).text = nota.nota1.toString()
        view.findViewById<TextView>(R.id.txtNota2).text = nota.nota2.toString()
        view.findViewById<TextView>(R.id.txtNota3).text = nota.nota3.toString()
        view.findViewById<TextView>(R.id.txtPromedio).text = "%.2f".format(nota.promedio)

        view.findViewById<Button>(R.id.btnEditarNotas).setOnClickListener {
            val intent = Intent(context, EditarNotasActivity::class.java)
            intent.putExtra("id", nota.id)
            context.startActivity(intent)
        }

        view.findViewById<Button>(R.id.btnEliminarNotas).setOnClickListener {
            val db = DBHelper(context)
            db.eliminarNotas(nota.id)
            actualizarLista(db.obtenerNotas())
        }

        return view
    }

    fun actualizarLista(nuevaLista: List<Notas>) {
        notas = nuevaLista
        notifyDataSetChanged()
    }
}