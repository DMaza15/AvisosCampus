package com.tecsup.avisoscampus

import android.app.Application
import com.tecsup.avisoscampus.notification.Notificador

class AvisosApp: Application() {
    override fun onCreate() {
        super.onCreate()
            Notificador.crearCanal(this)
        }
    }
