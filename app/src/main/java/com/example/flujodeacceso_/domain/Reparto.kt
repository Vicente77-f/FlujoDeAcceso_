package com.example.flujodeacceso_.domain

fun repartir(total: Int, pesos: List<Int>): List<Int> {
    val sumaPesos = pesos.sum()
    val partes = pesos.dropLast(1).map { peso -> total * peso / sumaPesos }
    return partes + (total - partes.sum())
}