package com.example.proyecto_gestion_estudiantes.adapter

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.Button
import android.widget.TextView
import com.example.proyecto_gestion_estudiantes.EditarEstudianteActivity
import com.example.proyecto_gestion_estudiantes.R
import com.example.proyecto_gestion_estudiantes.database.DBHelper
import com.example.proyecto_gestion_estudiantes.model.Estudiante

// Esta clase sirve para mostrar la lista de estudiantes en el ListView tambien controla los botones editar y eliminar
class EstudianteAdapter(

    private val context: Context,

    // esta es la lista de estudiantes que se va a mostrar
    private var estudiantes: List<Estudiante>

) : BaseAdapter() {

    // devuelve cuántos estudiantes hay en la lista
    override fun getCount() = estudiantes.size

    override fun getItem(position: Int) = estudiantes[position]

    // devuelve el id del estudiante
    override fun getItemId(position: Int) = estudiantes[position].id.toLong()


    // esta función crea cada fila del ListView y pone los datos
    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {

        // reutiliza la vista si existe, si no, crea una nueva desde item_estudiante.xml
        val view = convertView ?: LayoutInflater.from(context)
            .inflate(R.layout.item_estudiante, parent, false)

        val estudiante = estudiantes[position]

        // coloca los datos del estudiante en los TextView
        view.findViewById<TextView>(R.id.txtCodigo).text = estudiante.codigo
        view.findViewById<TextView>(R.id.txtDNI).text = estudiante.dni
        view.findViewById<TextView>(R.id.txtNombre).text = estudiante.nombre
        view.findViewById<TextView>(R.id.txtCurso).text = estudiante.curso
        // convierte la nota a texto para mostrarla
        view.findViewById<TextView>(R.id.txtNota).text = estudiante.nota.toString()


        // ================= BOTÓN EDITAR =================
        // cuando presionas editar, abre la pantalla para modificar el estudiante
        view.findViewById<Button>(R.id.btnEditar).setOnClickListener {

            val intent = Intent(context, EditarEstudianteActivity::class.java)

            // envía el id del estudiante para saber cuál editar
            intent.putExtra("id", estudiante.id)

            context.startActivity(intent)
        }


        // ================= BOTÓN ELIMINAR =================
        // cuando presionas eliminar, borra el estudiante de la base de datos
        view.findViewById<Button>(R.id.btnEliminar).setOnClickListener {

            // crea conexión con la base de datos
            val db = DBHelper(context)

            // elimina el estudiante usando su id
            db.eliminarEstudiante(estudiante.id)

            actualizarLista(db.obtenerEstudiantes())
        }

        return view
    }


    // esta función sirve para actualizar la lista cuando hay cambios
    fun actualizarLista(nuevaLista: List<Estudiante>) {

        // reemplaza la lista vieja por la nueva
        estudiantes = nuevaLista

        notifyDataSetChanged()
    }
}