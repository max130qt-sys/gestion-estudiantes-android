package com.example.proyecto_gestion_estudiantes

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.proyecto_gestion_estudiantes.adapter.CursoAdapter
import com.example.proyecto_gestion_estudiantes.database.DBHelper
import com.example.proyecto_gestion_estudiantes.databinding.ActivityCursosBinding

class CursosActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCursosBinding
    private lateinit var db: DBHelper
    private lateinit var adapter: CursoAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityCursosBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = DBHelper(this)

        adapter = CursoAdapter(this, db.obtenerCursos())
        binding.listViewCursos.adapter = adapter

        binding.btnAgregarCurso.setOnClickListener {
            startActivity(Intent(this, EditarCursosActivity::class.java))
        }

        binding.toolbarCursos.setNavigationOnClickListener {
            binding.drawerLayoutCursos.open()
        }

        binding.navigationViewCursos.setNavigationItemSelectedListener { item ->

            when (item.itemId) {

                R.id.nav_usuarios ->
                    startActivity(Intent(this, MainActivity::class.java))

                R.id.nav_estudiantes ->
                    startActivity(Intent(this, EstudianteActivity::class.java))

                R.id.nav_cursos -> {
                    // Ya estás aquí
                }

                R.id.nav_notas ->
                    startActivity(Intent(this, NotasActivity::class.java))

                R.id.nav_horarios ->
                    startActivity(Intent(this, HorariosActivity::class.java))

                R.id.nav_logout -> {
                    startActivity(Intent(this, LoginActivity::class.java))
                    finish()
                }
            }

            binding.drawerLayoutCursos.close()
            true
        }
    }

    override fun onResume() {
        super.onResume()
        adapter.actualizarLista(db.obtenerCursos())
    }
}