# GymWeb Pro

<p>
  <img src="capturas/1-entreno.jpg" width="180" alt="Rutina del día">
  <img src="capturas/2-ejercicio.jpg" width="180" alt="Tarjeta de ejercicio con top set y back-off">
  <img src="capturas/3-progreso.jpg" width="180" alt="Gráficas de top set y back-off">
  <img src="capturas/4-cardio.jpg" width="180" alt="Caminadora a inclinación 15">
  <img src="capturas/5-historial.jpg" width="180" alt="Historial de caminatas y recomendaciones">
</p>

App de gimnasio para Android. Toda la interfaz es una página web (`app/src/main/assets/index.html`) dentro de un `WebView`, con dos puentes nativos: un temporizador que avisa aunque la pantalla esté apagada y una copia privada de los registros en el teléfono.

## Descargar

El APK de la última versión está en [Releases](https://github.com/felipero99/gymweb-pro/releases/latest). Está firmado con una clave de depuración, así que Android pedirá permitir la instalación de apps de origen desconocido. Si ya tienes una versión firmada con la misma clave, se instala encima sin perder tus registros.

## Qué hace

- **Rutina de 6 días en máquinas**, con enfoque en hombros y abdomen y rodillas protegidas. Tres niveles (principiante, medio, avanzado). Los aislamientos van primero y los compuestos al final.
- **Registro por ejercicio** según el tipo:
  - Con peso: top set y back-off por separado, con back-off sugerido al 85 %.
  - Por tiempo (planchas): segundos por serie, peso encima opcional y cronómetro.
  - Solo repeticiones (elevación de rodillas) y asistencia (dominadas asistidas: menos peso es progreso).
- **Recomendación de progresión** calculada solo a partir del top set.
- **Gráficas por ejercicio**: una para el top set y otra para el back-off.
- **Temporizador de descanso** con notificación y sonido nativos.
- **Caminadora** (pestaña Cardio): 30 min a inclinación 15 con bloques de ritmo base y empuje, más 5 min de enfriamiento.
  - Avisa 10 s antes de cada cambio y mantiene la pantalla encendida.
  - Ajusta la velocidad del día siguiente según cómo te sentiste.
  - Calcula las calorías con la ecuación de caminata del ACSM.
  - Botón "Terminar ya y guardar" para cuando tienes que irte antes.
  - Cronómetro del tiempo que te sostienes de la barra.
  - Historial con recomendaciones.
- **Progreso**: peso corporal, notas y exportar/importar en JSON.

Los registros se guardan solo en el teléfono, en libras (lb). No se envían a ningún servidor.

## Imágenes de los ejercicios

Las animaciones son de terceros (FitnessProgramer, Fitcron, SmartWorkout, LoadMuscle), con sus respectivos derechos. **No se incluyen en el código de este repositorio**; el APK de Releases sí las lleva dentro para uso personal. Los enlaces de cada una están en `MEDIA`, dentro de `index.html`.

La app usa primero `img/<id>.webp` y, si no existe, el enlace. El manifiesto no pide permiso de internet, así que dentro del APK los enlaces no cargan. Para ver las imágenes en el teléfono, descárgalas con esos nombres en `app/src/main/assets/img/` antes de compilar. En el navegador, los enlaces sí funcionan.

## Compilar

Requiere JDK 17, Gradle 8.9 o compatible, Android SDK plataforma 35 y Build Tools 35.0.0.

```bash
gradle assembleDebug
```

El APK queda en `app/build/outputs/apk/debug/app-debug.apk`.

Para probar solo la interfaz, abre `app/src/main/assets/index.html` en el navegador. Los puentes de Android no existen ahí, así que la app usa `localStorage` y el temporizador del navegador.
