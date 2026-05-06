package com.example.proyecto_gestion_estudiantes.adapter

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.Button
import android.widget.TextView
import com.example.proyecto_gestion_estudiantes.EditarCursosActivity
import com.example.proyecto_gestion_estudiantes.R
import com.example.proyecto_gestion_estudiantes.database.DBHelper
import com.example.proyecto_gestion_estudiantes.model.Curso

// Esta clase sirve para mostrar la lista de cursos en el ListView
class CursoAdapter(

    // context es necesario para acceder a layouts, actividades, base de datos, etc
    private val context: Context,

    // esta es la lista de cursos que se van a mostrar
    private var cursos: List<Curso>

) : BaseAdapter() {

    // devuelve cuántos cursos hay en la lista
    override fun getCount() = cursos.size

    // devuelve el curso en una posición específica
    override fun getItem(position: Int) = cursos[position]

    // devuelve el id del curso
    override fun getItemId(position: Int) = cursos[position].id.toLong()


    // esta función se ejecuta por cada fila del ListView donde se crea la vista y llena los datos
    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {

        // si la vista ya existe la reutiliza, si no, la crea desde el layout item_cursos
        val view = convertView ?: LayoutInflater.from(context)
            .inflate(R.layout.item_cursos, parent, false)

        // obtiene el curso actual según la posición
        val curso = cursos[position]

        // aquí se colocan los datos del curso en los TextView
        view.findViewById<TextView>(R.id.txtNombreCurso).text = curso.nombreCurso
        view.findViewById<TextView>(R.id.txtDescripcionCurso).text = curso.descripcionCurso
        view.findViewById<TextView>(R.id.txtProfesor).text = curso.profesor
        view.findViewById<TextView>(R.id.txtTurno).text = curso.horarioTurno


        // ================= BOTÓN EDITAR =================
        // cuando presionas editar, abre la pantalla EditarCursosActivity
        view.findViewById<Button>(R.id.btnEditarCurso).setOnClickListener {

            val intent = Intent(context, EditarCursosActivity::class.java)

            // envía el id del curso para saber cuál editar
            intent.putExtra("id", curso.id)

            // abre la pantalla de edición
            context.startActivity(intent)
        }


        // ================= BOTÓN ELIMINAR =================
        // cuando presionas eliminar, borra el curso de la base de datos
        view.findViewById<Button>(R.id.btnEliminarCurso).setOnClickListener {

            // crea conexión con la base de datos
            val db = DBHelper(context)

            // elimina el curso usando su id
            db.eliminarCurso(curso.id)

            actualizarLista(db.obtenerCursos())
        }

        return view
    }


    // esta función sirve para actualizar la lista cuando agregas o eliminas cursos
    fun actualizarLista(nuevaLista: List<Curso>) {

        // reemplaza la lista antigua con la nueva
        cursos = nuevaLista


        notifyDataSetChanged()
    }
}