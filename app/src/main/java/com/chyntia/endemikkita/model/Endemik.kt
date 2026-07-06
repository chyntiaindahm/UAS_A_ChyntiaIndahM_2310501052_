package com.chyntia.endemikkita.model

import java.io.Serializable

data class Endemik(
    val id:String,
    val tipe:String,
    val nama:String,
    val nama_latin:String,
    val famili:String,
    val genus:String,
    val deskripsi:String,
    val asal:String,
    val sebaran:String,
    val foto:String,
    val sumber_foto:String,
    val vidio:String,
    val sumber_vidio:String,
    val status:String
): Serializable