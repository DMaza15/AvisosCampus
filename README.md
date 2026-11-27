# AvisosCampus - Laboratorio 15

AvisosCampus es una aplicación Android desarrollada en **Kotlin** utilizando **Jetpack Compose** y **Material 3**, siguiendo la arquitectura **MVVM + Repository**. La aplicación demuestra el uso de notificaciones locales (`NotificationCompat`), manejo de permisos en Android 13+ (`POST_NOTIFICATIONS`), corrutinas para recordatorios temporizados y `BroadcastReceiver` para escuchar eventos del sistema (Modo Avión).

---

## 📁 Estructura del Proyecto

```text
com.tecsup.avisoscampus/
├── AvisosApp.kt
├── MainActivity.kt
├── data/
│   └── AvisosRepository.kt
├── model/
│   └── Modelos.kt
├── notification/
│   └── Notificador.kt
├── receiver/
│   └── ModoAvionReceiver.kt
├── ui/
│   ├── HistorialAvisos.kt
│   └── theme/
│       ├── Color.kt
│       ├── PantallaAvisos.kt
│       ├── Theme.kt
│       └── Type.kt
└── viewmodel/
    ├── AvisosViewModel.kt
    └── AvisosViewModelFactory.kt
```

---

## 🏗️ Diagrama de Arquitectura MVVM

```text
+-------------------------------------------------------+
|                       PANTALLA                        |
|                  (PantallaAvisos.kt)                  |
+-----------------------------------+-------------------+
                                    |
            Recolecta Eventos/State | Llama funciones de acción
                                    v
+-------------------------------------------------------+
|                      VIEWMODEL                        |
|                  (AvisosViewModel.kt)                 |
+-----------------------------------+-------------------+
                                    |
              Registra avisos       v
+-------------------------------------------------------+
|                      REPOSITORY                       |
|               (AvisosRepositoryMemoria)               |
+-------------------------------------------------------+
                                    |
              Dispara Notificación  v
+-------------------------------------------------------+
|                     NOTIFICADOR                       |
|                   (Notificador.kt)                    |
+-------------------------------------------------------+
```

---

## 📸 Capturas de Pantalla

| Notificación en el panel | Recordatorio |
| :---: | :---: |
| *(Insertar captura de notificación en el panel)* | *(Insertar captura de recordatorio)* |

| Modo avión | Historial | Permiso denegado |
| :---: | :---: | :---: |
| *(Insertar captura de modo avión)* | *(Insertar captura de historial)* | *(Insertar captura de permiso denegado)* |

---

## 💡 Para Pensar (Respuestas)

### 1. ¿Por qué una notificación necesita un canal y un permiso? ¿Qué pasa si falta cada uno?
- **Canal de notificación:** Permite categorizar y clasificar los avisos para que el usuario pueda personalizar la importancia, sonido o desactivar canales específicos desde los ajustes del sistema sin tener que bloquear todas las notificaciones de la app. En Android 8.0+ (API 26+), si falta el canal, la notificación se descarta y no se muestra.
- **Permiso (`POST_NOTIFICATIONS`):** Garantiza el consentimiento explícito del usuario antes de mostrar notificaciones en la barra de estado. En Android 13+ (API 33+), si no se concede el permiso, las llamadas a `notify()` son bloqueadas por el sistema.

### 2. ¿Por qué el ViewModel emite un evento y no muestra la notificación él mismo?
- Por la regla de **separación de responsabilidades** y **arquitectura limpia**. El `ViewModel` no debe contener referencias a `Context`, `NotificationManager` ni elementos del sistema Android para evitar **fugas de memoria (*memory leaks*)** y permitir que sea 100% testeable mediante pruebas unitarias. El ViewModel registra la información en la capa de datos (`Repository`) y notifica el evento a la UI mediante un `SharedFlow`. La vista (`PantallaAvisos`) es la responsable de recolectar el evento y llamar al controlador de notificaciones `Notificador`.

### 3. ¿Qué pasa si usas el mismo `id` en dos notificaciones?
- Si se llama a `notify(id, ...)` reutilizando un `id` de una notificación que aún está visible en el panel del dispositivo, Android **actualiza y sobreescribe** la notificación existente con los nuevos datos en lugar de crear una segunda entrada en la barra de estado.

### 4. ¿Por qué `onReceive` debe ser corto y por qué hay que quitar el receptor al salir?
- `onReceive` se ejecuta directamente en el **hilo principal (Main UI Thread)**. Si realiza tareas extensas o bloqueantes, congelará la interfaz gráfica y provocará un error **ANR (Application Not Responding)**.
- Se debe cancelar el registro mediante `unregisterReceiver` (en la fase `onDispose` de Compose) para evitar **fugas de memoria** y prevenir que la app continúe consumiendo batería y recursos procesando eventos del sistema cuando la pantalla ya no está activa.

### 5. ¿En qué casos usarías una notificación local y en cuáles una push de Firebase?
- **Notificación local:** Se utiliza cuando el evento es generado localmente dentro del mismo dispositivo (temporizadores, alarmas, recordatorios locales, cambio de estado de conectividad o modo avión, geocercas).
- **Notificación Push (Firebase Cloud Messaging - FCM):** Se utiliza cuando la alerta se origina de forma remota desde un servidor centralizado (anuncios institucionales globales, mensajes en tiempo real, alertas de compras o cambios de estado generados por el backend).
