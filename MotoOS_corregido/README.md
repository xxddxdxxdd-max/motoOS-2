# MotoOS 1.0 — Beta

Proyecto inicial de un launcher Android original, hecho desde cero en Kotlin.

## Incluye
- Pantalla de inicio MotoOS.
- Reloj y fecha.
- Buscador de aplicaciones.
- Cajón de aplicaciones con filtro.
- Accesos rápidos a teléfono, mensajes, cámara y ajustes.
- Se puede elegir como aplicación de inicio predeterminada.

## Abrir en Android Studio
1. Descomprime `MotoOS_1_0.zip`.
2. Abre Android Studio y elige **Open**.
3. Selecciona la carpeta `MotoOS_1_0`.
4. Espera a que Gradle sincronice.
5. Conecta el Motorola con depuración USB activada.
6. Pulsa Run para instalarlo.

Para elegirlo como inicio: Ajustes de Android → Aplicaciones → Aplicaciones predeterminadas → Aplicación de inicio → MotoOS.

## Requisitos
- Android Studio con JDK 17.
- Android SDK 35 instalado.
- Gradle se descarga/sincroniza desde Android Studio.

## Nota
Es una primera beta de launcher, no un sistema operativo completo ni una ROM. Android sigue siendo el sistema base. El proyecto aún debe compilarse y probarse en el teléfono.

## Obtener el APK sin Android Studio (GitHub Actions)
1. Crea un repositorio nuevo en GitHub y sube todo el contenido de esta carpeta (incluida `.github`).
2. Ve a la pestaña **Actions** → **Build MotoOS APK** (se ejecuta solo al subir; o pulsa *Run workflow*).
3. Al terminar, descarga el artefacto **MotoOS-debug-apk** (contiene `app-debug.apk`).
4. Pásalo al teléfono, ábrelo y permite "instalar apps desconocidas".
