package com.example.proyecto_gestion_estudiantes

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.proyecto_gestion_estudiantes.adapter.EstudianteAdapter
import com.example.proyecto_gestion_estudiantes.database.DBHelper
import com.example.proyecto_gestion_estudiantes.databinding.ActivityEstudianteBinding

class EstudianteActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEstudianteBinding
    private lateinit var db: DBHelper
    private lateinit var adapter: EstudianteAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityEstudianteBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = DBHelper(this)

        // Lista de Estudiantes
        adapter = EstudianteAdapter(this, db.obtenerEstudiantes())
        binding.listViewEstudiantes.adapter = adapter

        // Boton de agregar estudiante
        binding.btnAgregarEstudiante.setOnClickListener {

            val intent = Intent(this, EditarEstudianteActivity::class.java)
            startActivity(intent)

        }

        // Menu Toolbar
        binding.toolbarEstudiantes.setNavigationOnClickListener {
            binding.drawerLayoutEstudiantes.open()
        }

        // Menu lateral
        binding.navigationViewEstudiantes.setNavigationItemSelectedListener { item ->

            when (item.itemId) {

                R.id.nav_usuarios ->
                    startActivity(Intent(this, MainActivity::class.java))

                R.id.nav_estudiantes -> {
                    //Esta aqui
                }

                R.id.nav_cursos ->
                    startActivity(Intent(this, CursosActivity::class.java))

                R.id.nav_notas ->
                    startActivity(Intent(this, NotasActivity::class.java))

                R.id.nav_horarios ->
                    startActivity(Intent(this, HorariosActivity::class.java))

                R.id.nav_logout -> {
                    startActivity(Intent(this, LoginActivity::class.java))
                    finish()
                }
            }

            binding.drawerLayoutEstudiantes.close()
            true
        }
    }

    //Recarga automatica
    override fun onResume() {
        super.onResume()

        // Esto refresca la lista cuando vuelves de agregar o editar
        adapter.actualizarLista(db.obtenerEstudiantes())
    }
}