package com.example.proyecto_gestion_estudiantes.model

data class Curso(
    val id: Int,
    val nombreCurso: String,
    val descripcionCurso: String,
    val profesor: String,
    val horarioTurno: String
)