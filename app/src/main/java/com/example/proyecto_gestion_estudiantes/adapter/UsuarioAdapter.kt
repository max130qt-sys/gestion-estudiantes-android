package com.example.proyecto_gestion_estudiantes.adapter

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.Button
import android.widget.TextView
import com.example.proyecto_gestion_estudiantes.EditarActivity
import com.example.proyecto_gestion_estudiantes.R
import com.example.proyecto_gestion_estudiantes.database.DBHelper
import com.example.proyecto_gestion_estudiantes.model.Usuario

class UsuarioAdapter(
    private val context: Context,
    private var usuarios: List<Usuario>
) : BaseAdapter() {

    override fun getCount() = usuarios.size
    override fun getItem(position: Int) = usuarios[position]
    override fun getItemId(position: Int) = usuarios[position].id.toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view = convertView ?: LayoutInflater.from(context)
            .inflate(R.layout.item_usuario, parent, false)

        val usuario = usuarios[position]

        view.findViewById<TextView>(R.id.txtNombre).text = usuario.nombre
        view.findViewById<TextView>(R.id.txtEmail).text = usuario.email
        view.findViewById<TextView>(R.id.txtPass).text = usuario.password
        view.findViewById<TextView>(R.id.txtRol).text = usuario.rol

        //Boton Editar
        view.findViewById<Button>(R.id.btnEditar).setOnClickListener {
            val intent = Intent(context, EditarActivity::class.java)
            intent.putExtra("id", usuario.id)
            context.startActivity(intent)
        }

        //Boton Eliminar
        view.findViewById<Button>(R.id.btnEliminar).setOnClickListener {
            val db = DBHelper(context)
            db.eliminarUsuario(usuario.id)
            actualizarLista(db.obtenerUsuarios())
        }

        return view
    }

    fun actualizarLista(nuevaLista: List<Usuario>) {
        usuarios = nuevaLista
        notifyDataSetChanged()
    }
}
