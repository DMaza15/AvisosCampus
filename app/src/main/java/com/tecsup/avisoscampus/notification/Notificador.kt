package com.tecsup.avisoscampus.notification

import android.content.Context
import com.tecsup.avisoscampus.model.Aviso

object Notificador{
    const val CANAL = "avisos"

    fun crearCanal(context: Context){

    }

    fun tienePermiso(context: Context): Boolean{

        return false
    }

    fun mostrar(context: Context, aviso: Aviso): Boolean{

        return false
    }
}