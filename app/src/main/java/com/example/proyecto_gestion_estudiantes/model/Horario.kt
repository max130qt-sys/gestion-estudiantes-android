package com.example.proyecto_gestion_estudiantes.model

data class Horario(
    val id: Int,
    val nombreHorario: String,
    val nombreCurso: String,
    val horario: String, // Ejemplo: 7:00 PM - 9:00 PM
    val modalidad: String // PRESENCIAL - VIRTUAL - SEMIPRESENCIAL
)