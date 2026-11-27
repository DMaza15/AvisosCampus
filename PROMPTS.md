# Análisis Crítico de Mejoras e Interacción con IA (Fase 2)

Este documento registra el análisis crítico de los prompts utilizados, las respuestas obtenidas de la IA (Gemini) y las decisiones tomadas durante el desarrollo de la **Fase 2 (Rama `mejora-ia`)**.

---

## 📊 Tabla de Evaluación de Prompts

| Prompt que escribí | Qué respondió Gemini | Qué cambié o descarté | Por qué |
| :--- | :--- | :--- | :--- |
| *"¿Cómo agregar un segundo canal de notificaciones prioritario 'urgentes' para recordatorios en Notificador.kt sin violar las reglas de arquitectura MVVM?"* | Sugirió crear el canal `"urgentes"` con `IMPORTANCE_HIGH` en `Notificador.kt` y recibir el canal dinámicamente desde el `AvisosViewModel`. | Se descartó pasar la referencia del canal desde el `AvisosViewModel`. En su lugar, `Notificador.mostrar()` evalúa la propiedad `aviso.origen == Origen.RECORDATORIO` localmente. | Para no violar la regla de oro del proyecto: el ViewModel no debe conocer detalles específicos de notificaciones del sistema Android ni del canal utilizado. |
| *"¿Cómo hacer que el texto de la notificación sea expandible si el mensaje es largo utilizando Jetpack NotificationCompat?"* | Propuso agregar `.setStyle(NotificationCompat.BigTextStyle().bigText(aviso.texto))` en el `Builder` de la notificación. | Se aceptó la solución e integró directamente en el método `Notificador.mostrar()`. | Es la solución estándar e idiomática en Android para permitir que el sistema expanda avisos con contenido extenso sin truncar el texto en la barra de estado. |
| *"¿Cómo implementar un BroadcastReceiver dinámico en Compose para detectar cuándo el cargador se conecta o desconecta del dispositivo?"* | Sugirió crear `CargadorReceiver` extendiendo `BroadcastReceiver` escuchando `ACTION_POWER_CONNECTED` y `ACTION_POWER_DISCONNECTED`, registrado dentro de `DisposableEffect` en Compose. | Se implementó respetando el uso de `ContextCompat.RECEIVER_NOT_EXPORTED` en `ContextCompat.registerReceiver` y la desuscripción obligatoria en `onDispose`. | Garantiza la seguridad en Android 13+, previene errores de receptores exportados y evita fugas de memoria (*memory leaks*) al destruir la pantalla. |

---

## 🏛️ Conclusión y Reflexión sobre la Arquitectura

El uso de asistentes de IA como Gemini agiliza la implementación de APIs Android como `NotificationCompat` y `BroadcastReceiver`. Sin embargo, es fundamental revisar críticamente el código propuesto para asegurar que **respete las fronteras de arquitectura MVVM**:
- Mantener el `AvisosViewModel` independiente del contexto de la aplicación (`Context`) y de clases del sistema.
- Garantizar que los receptores registrados en Compose se desregistren adecuadamente en `onDispose`.
