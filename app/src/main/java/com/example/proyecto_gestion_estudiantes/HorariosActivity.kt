package com.example.proyecto_gestion_estudiantes

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.proyecto_gestion_estudiantes.adapter.HorarioAdapter
import com.example.proyecto_gestion_estudiantes.database.DBHelper
import com.example.proyecto_gestion_estudiantes.databinding.ActivityHorariosBinding

class HorariosActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHorariosBinding
    private lateinit var db: DBHelper
    private lateinit var adapter: HorarioAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityHorariosBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = DBHelper(this)

        adapter = HorarioAdapter(this, db.obtenerHorarios())
        binding.listViewHorarios.adapter = adapter

        binding.btnAgregarHorario.setOnClickListener {
            startActivity(Intent(this, EditarHorariosActivity::class.java))
        }

        binding.toolbarHorarios.setNavigationOnClickListener {
            binding.drawerLayoutHorarios.open()
        }

        binding.navigationViewHorarios.setNavigationItemSelectedListener { item ->

            when (item.itemId) {

                R.id.nav_usuarios ->
                    startActivity(Intent(this, MainActivity::class.java))

                R.id.nav_estudiantes ->
                    startActivity(Intent(this, EstudianteActivity::class.java))

                R.id.nav_cursos ->
                    startActivity(Intent(this, CursosActivity::class.java))

                R.id.nav_notas ->
                    startActivity(Intent(this, NotasActivity::class.java))

                R.id.nav_horarios -> {
                    // Ya estás aquí
                }

                R.id.nav_logout -> {
                    startActivity(Intent(this, LoginActivity::class.java))
                    finish()
                }
            }

            binding.drawerLayoutHorarios.close()
            true
        }
    }

    override fun onResume() {
        super.onResume()
        adapter.actualizarLista(db.obtenerHorarios())
    }
}