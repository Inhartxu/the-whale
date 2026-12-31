# Cuida a tu personaje

Juego para Android, estilo Tamagotchi: adopta hasta 3 personajes, dales de comer, juega con ellos, duérmelos, límpialos y cúralos.

## Compilar

El APK se compila en GitHub Actions (pestaña Actions, flujo "Compilar APK"). Al terminar, descarga el artefacto `cuida-personajes-apk` e instala `app-debug.apk` en el móvil.

## Estructura

- `app/src/main/java/com/inhartxu/cuidapersonajes/Modelo.kt`: personajes, estadísticas, simulación del tiempo y guardado.
- `app/src/main/java/com/inhartxu/cuidapersonajes/Dibujo.kt`: dibujo de los personajes con Canvas.
- `app/src/main/java/com/inhartxu/cuidapersonajes/MainActivity.kt`: pantalla y diálogos.
