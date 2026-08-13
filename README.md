# AgriSphere - Aplicación Android

Aplicación móvil de **AgriSphere**, desarrollada para apoyar el control de personal y el monitoreo agrícola dentro de invernaderos.

La aplicación utiliza una sola instalación para los distintos tipos de usuario. Después del inicio de sesión, las pantallas y funciones disponibles se habilitan de acuerdo con el rol proporcionado por el backend.

## Funciones principales

### Trabajador

El trabajador puede:

- Iniciar sesión con validación de ubicación.
- Mantener su sesión mientras el token siga vigente.
- Consultar su información.
- Consultar sus invernaderos asignados.
- Generar un código QR dinámico.
- Generar el QR únicamente cuando se encuentra dentro de la geocerca autorizada.
- Registrar reportes de monitoreo agrícola.
- Adjuntar fotografías como evidencia.
- Consultar el historial de monitoreo.
- Recuperar su contraseña mediante código de verificación.
- Cerrar sesión.

### Oficina / Jefe de Área

Los perfiles encargados pueden:

- Consultar el dashboard.
- Consultar los invernaderos.
- Consultar el personal registrado.
- Escanear los códigos QR de los trabajadores.
- Registrar entradas y salidas.
- Consultar registros de asistencia.
- Consultar horas trabajadas, retardos, horas extra y salidas anticipadas.
- Registrar permisos.
- Registrar reportes de monitoreo.
- Consultar el historial de monitoreo.
- Adjuntar evidencias fotográficas.
- Recuperar contraseñas.
- Mantener y cerrar sesión.

---

# Arquitectura

La aplicación Android funciona como cliente de la API REST de AgriSphere.

```text
Aplicación Android
        │
        │ HTTP / REST
        ▼
    API FastAPI
        │
        │ SQLAlchemy
        ▼
    PostgreSQL
```

La aplicación Android **no se conecta directamente a PostgreSQL**, no crea la base de datos, no crea tablas y no carga datos iniciales.

Toda la configuración de PostgreSQL, usuarios, invernaderos, geocercas y demás información utilizada por la aplicación corresponde al backend de AgriSphere.

Repositorio del backend:

```text
https://github.com/JuliVelazquez/AgriSphere
```

Por lo tanto, antes de utilizar esta aplicación es necesario tener funcionando correctamente el backend.

---

# Tecnologías utilizadas

La aplicación fue desarrollada con:

- Android Studio.
- Kotlin.
- Android SDK.
- Material Components.
- Retrofit.
- Gson.
- Kotlin Coroutines.
- CameraX.
- Google ML Kit.
- ZXing.
- Google Play Services Location.

La aplicación consume una API desarrollada con:

- Python.
- FastAPI.
- SQLAlchemy.
- PostgreSQL.

---

# Configuración actual del proyecto

La versión actual utiliza:

```text
Application ID: com.example.agrisphere_scanner
minSdk: 24
targetSdk: 36
compileSdk: 36.1
Gradle: 9.5.0
```

Las dependencias se descargan automáticamente mediante Gradle.

No es necesario instalar manualmente Retrofit, CameraX, ML Kit, ZXing o las demás bibliotecas declaradas en el proyecto.

---

# Requisitos

Antes de descargar el proyecto se necesita:

- Git.
- Android Studio.
- Android SDK.
- JDK compatible con la versión de Android Studio utilizada.
- Un dispositivo virtual Android o teléfono físico.
- El backend de AgriSphere configurado y ejecutándose.
- Conexión con el servidor donde se encuentre la API.

Para las pruebas locales se recomienda utilizar Android Emulator con una imagen que incluya **Google Play Services**, ya que la aplicación utiliza los servicios de ubicación de Google.

---

# Instalación

## 1. Clonar el repositorio

Abrir una terminal y ejecutar:

```bash
git clone https://github.com/oscar-ramirez-26/AgriSphere-Scanner.git
```

Entrar a la carpeta del proyecto:

```bash
cd AgriSphere-Scanner
```

También se puede utilizar la opción **Download ZIP** de GitHub y descomprimir el proyecto.

---

## 2. Abrir el proyecto en Android Studio

1. Abrir Android Studio.
2. Seleccionar **Open**.
3. Seleccionar la carpeta raíz del proyecto.
4. Esperar a que Android Studio detecte Gradle.
5. Esperar a que termine la descarga de dependencias.
6. Si Android Studio solicita una sincronización, ejecutar:

```text
Sync Project with Gradle Files
```

La primera sincronización puede tardar algunos minutos.

---

# Configuración del backend

Antes de ejecutar la aplicación, la API de AgriSphere debe estar funcionando.

Si el backend se ejecuta localmente en la misma computadora, se puede comprobar desde el navegador:

```text
http://127.0.0.1:8000/docs
```

Si se muestra la documentación Swagger de FastAPI, el servidor se encuentra disponible.

La instalación de Python, PostgreSQL, variables de entorno, tablas y datos iniciales se explica por separado en el repositorio del backend.

---

# Dirección de la API

La dirección utilizada por Retrofit se encuentra en:

```text
app/src/main/java/com/example/agrisphere_scanner/RetrofitClient.kt
```

Actualmente está configurada para trabajar con Android Emulator:

```kotlin
private const val BASE_URL = "http://10.0.2.2:8000/"
```

## ¿Por qué se utiliza `10.0.2.2`?

Cuando FastAPI y Android Emulator se ejecutan en la misma computadora, no se debe utilizar `127.0.0.1` dentro de Android.

En el emulador:

```text
127.0.0.1
```

representa al propio dispositivo virtual.

Android Emulator proporciona la dirección especial:

```text
10.0.2.2
```

para acceder al `localhost` de la computadora anfitriona.

Por lo tanto:

```text
FastAPI desde Windows:
http://127.0.0.1:8000

FastAPI desde Android Emulator:
http://10.0.2.2:8000
```

Si la aplicación muestra errores de conexión mientras Swagger funciona correctamente en Windows, comprobar primero que `BASE_URL` tenga esta dirección.

---

# Crear un emulador

Desde Android Studio abrir:

```text
Device Manager
```

Crear o iniciar un dispositivo virtual.

Se recomienda utilizar una imagen de Android que incluya Google Play Services.

Una vez creado:

1. Encender el dispositivo virtual.
2. Esperar a que Android termine de iniciar.
3. Mantener el emulador abierto.
4. Seleccionarlo como dispositivo de ejecución en Android Studio.

---

# Configurar la ubicación del emulador

AgriSphere utiliza la ubicación del dispositivo para comprobar que el usuario se encuentre dentro de la zona autorizada.

Con el emulador encendido:

1. Abrir **Extended Controls** mediante el botón de tres puntos.
2. Entrar a **Location**.
3. Seleccionar **Single points**.
4. Indicar unas coordenadas que se encuentren dentro de la geocerca configurada en el backend.
5. Aplicar la ubicación al emulador.

La ubicación exacta y el radio permitido se obtienen de la configuración almacenada por el backend.

## Importante

Si el dispositivo está fuera de la geocerca:

- el inicio de sesión desde la aplicación puede ser rechazado;
- un trabajador no podrá generar su código QR.

En estos casos el backend responderá normalmente con un código:

```text
403 Forbidden
```

Esto no necesariamente significa que las credenciales sean incorrectas. También puede significar que el dispositivo se encuentra fuera del área autorizada.

---

# Ejecutar la aplicación

Antes de presionar Run comprobar que:

- el backend está funcionando;
- PostgreSQL está disponible para el backend;
- Gradle terminó de sincronizar;
- el emulador está encendido;
- la ubicación del emulador está configurada.

Después:

1. Seleccionar el dispositivo en Android Studio.
2. Presionar el botón **Run** ▶.
3. Esperar a que Android Studio compile e instale la aplicación.

La pantalla de inicio de sesión aparecerá automáticamente si no existe una sesión vigente.

---

# Permisos requeridos

La aplicación utiliza los siguientes permisos.

## Internet

Necesario para enviar solicitudes al backend.

## Cámara

Necesario para que los perfiles autorizados puedan escanear los códigos QR de los trabajadores.

## Ubicación aproximada y precisa

La ubicación se utiliza para:

- validar la geocerca durante el inicio de sesión;
- comprobar la ubicación del trabajador antes de generar un código QR.

Cuando Android solicite el permiso, se recomienda permitir **ubicación precisa**.

Una ubicación solamente aproximada puede no ser suficiente para una geocerca pequeña.

---

# Inicio de sesión

El proceso de autenticación funciona de la siguiente manera:

```text
Usuario y contraseña
        │
        ▼
Obtener ubicación
        │
        ▼
Enviar datos a FastAPI
        │
        ▼
Validar credenciales
        │
        ▼
Validar geocerca
        │
        ▼
Generar JWT
        │
        ▼
Guardar sesión
        │
        ▼
Mostrar interfaz correspondiente al rol
```

Después de una autenticación correcta, el backend devuelve principalmente:

- token JWT;
- ID del usuario;
- rol.

La aplicación utiliza esta información para mantener la sesión y decidir qué pantallas puede utilizar cada usuario.

---

# Sesión persistente

La aplicación guarda localmente la información necesaria para conservar la sesión.

Si la aplicación se cierra y posteriormente se vuelve a abrir, el usuario no tendrá que iniciar sesión nuevamente mientras el JWT siga vigente.

Si el token ha expirado, la aplicación vuelve a solicitar el inicio de sesión.

También existe un botón:

```text
Cerrar sesión
```

que elimina los datos locales de la sesión y regresa a la pantalla de acceso.

---

# Roles

La aplicación trabaja actualmente con los siguientes roles:

```text
USUARIO
OFICINA
JEFE_AREA
```

Los valores recibidos por el backend son normalizados por la aplicación antes de definir la navegación.

## Trabajador / Usuario

La navegación principal contiene:

```text
Inicio
Mi QR
Monitoreo
```

El trabajador no tiene acceso a las operaciones administrativas o al escáner de asistencias.

## Oficina / Jefe de Área

La navegación principal contiene:

```text
Inicio
Invernaderos
Historial
Monitoreo
```

Estos perfiles también pueden utilizar las funciones de escaneo y gestión del personal.

Las restricciones no dependen solamente de que una opción esté oculta en Android. El backend también valida el JWT y los roles permitidos para las operaciones protegidas.

---

# Código QR del trabajador

Los trabajadores pueden generar un código QR desde la sección:

```text
Mi QR
```

Antes de solicitar el QR:

1. la aplicación obtiene la ubicación actual;
2. envía las coordenadas y el JWT al backend;
3. FastAPI comprueba que el trabajador esté dentro de la geocerca;
4. si la ubicación es válida, el servidor genera un QR firmado.

El QR:

- pertenece al usuario autenticado;
- contiene un timestamp;
- contiene una firma;
- tiene una vigencia limitada;
- se renueva automáticamente.

Si el trabajador sale de la geocerca, el backend deja de permitir nuevas generaciones y la aplicación elimina el QR mostrado en pantalla.

Al regresar a la zona autorizada se puede generar nuevamente.

---

# Escaneo del QR

Los perfiles autorizados pueden utilizar el escáner de la aplicación para leer el código de un trabajador.

El backend valida:

- formato del QR;
- ID del usuario;
- timestamp;
- firma;
- tiempo de vigencia.

Un código modificado o expirado es rechazado.

Después de validar correctamente al trabajador, la aplicación puede registrar su asistencia.

---

# Asistencias

Desde la sección de historial se consulta el personal registrado.

La pantalla muestra información obtenida desde el backend, incluyendo:

- trabajadores;
- área;
- estatus;
- registros de asistencia;
- personal registrado;
- retardos;
- trabajadores sin registro.

Al seleccionar un empleado se muestra su detalle.

Entre la información disponible se encuentra:

- nombre;
- ID;
- área;
- estatus;
- horas trabajadas;
- minutos de retardo;
- horas extra;
- salida anticipada;
- registros del día.

También es posible registrar un permiso para el trabajador seleccionado.

---

# Invernaderos

Los perfiles autorizados pueden consultar la información de los invernaderos proporcionada por el backend.

Entre los datos mostrados se encuentran:

- nombre;
- estado;
- cultivo;
- responsable;
- última revisión.

La aplicación no contiene una copia independiente de estos datos. La información se obtiene mediante la API.

---

# Monitoreo agrícola

El módulo de monitoreo permite registrar observaciones realizadas dentro de los invernaderos.

Un reporte puede incluir:

- invernadero;
- zona;
- sección;
- temperatura;
- humedad;
- tipo de observación;
- especie o tipo;
- nivel de infestación o urgencia;
- observables;
- notas.

La información se envía al backend utilizando Retrofit.

## Evidencias fotográficas

Después de crear un reporte es posible seleccionar fotografías y enviarlas como evidencia.

Las imágenes se envían al backend mediante una petición multipart.

El almacenamiento definitivo de estas imágenes corresponde al servidor y no a la base de datos interna de la aplicación Android.

---

# Recuperación de contraseña

La aplicación cuenta con un flujo de recuperación de acceso.

```text
Ingresar correo
      │
      ▼
Solicitar recuperación
      │
      ▼
Ingresar código OTP
      │
      ▼
Verificar código
      │
      ▼
Obtener token de restablecimiento
      │
      ▼
Ingresar contraseña nueva
      │
      ▼
Actualizar contraseña
```

La nueva contraseña debe cumplir con los requisitos mostrados en la aplicación:

- mínimo 8 caracteres;
- al menos una letra mayúscula;
- al menos una letra minúscula;
- al menos un número;
- al menos un símbolo.

Estas reglas también son validadas por el backend.

---

# Utilizar un teléfono físico

La dirección:

```text
http://10.0.2.2:8000/
```

funciona únicamente en Android Emulator.

Para utilizar un teléfono físico con un backend ejecutándose en la misma red local, se debe modificar:

```text
RetrofitClient.kt
```

Y colocar la dirección IP local de la computadora.

Ejemplo:

```kotlin
private const val BASE_URL = "http://192.168.1.100:8000/"
```

El backend debe iniciarse permitiendo conexiones externas:

```bash
uvicorn app.main:app --host 0.0.0.0 --port 8000
```

El teléfono y la computadora deben encontrarse conectados a la misma red.

Si no existe comunicación:

1. comprobar la dirección IP de la computadora;
2. comprobar que FastAPI esté ejecutándose;
3. revisar el Firewall de Windows;
4. comprobar que ambos dispositivos estén en la misma red;
5. comprobar que `BASE_URL` termine con `/`.

---

# Problemas comunes

## La aplicación no se conecta al servidor

Primero comprobar desde Windows:

```text
http://127.0.0.1:8000/docs
```

Si Swagger tampoco abre, el problema se encuentra en el backend.

Si Swagger funciona pero Android Emulator no conecta, revisar:

```kotlin
private const val BASE_URL = "http://10.0.2.2:8000/"
```

---

## Error 401

Un código `401` normalmente indica un problema de autenticación.

Puede ocurrir porque:

- no se envió un JWT;
- el token es inválido;
- el token expiró.

Cerrar sesión y volver a iniciar puede solucionar una sesión expirada.

---

## Error 403

Un código `403` indica que la solicitud fue reconocida, pero no está autorizada.

Puede ocurrir porque:

- el rol no tiene permiso para utilizar el endpoint;
- el usuario se encuentra fuera de la geocerca.

Revisar el mensaje enviado por FastAPI para conocer el motivo exacto.

---

## Error 422

FastAPI devuelve `422` cuando los datos enviados por Android no coinciden con los parámetros esperados por el endpoint.

Si aparece después de modificar la API, comprobar que la definición correspondiente en:

```text
ApiService.kt
```

coincida con el schema y la ruta definidos en FastAPI.

---

## El trabajador no puede generar su QR

Comprobar:

- que inició sesión con un usuario de tipo trabajador;
- que el permiso de ubicación precisa está concedido;
- que el GPS está disponible;
- que el dispositivo se encuentra dentro de la geocerca;
- que el backend está funcionando;
- que la sesión sigue vigente.

---

## El encargado no puede escanear un QR

Comprobar:

- que el permiso de cámara fue concedido;
- que la cuenta tiene un rol autorizado;
- que el QR no haya expirado;
- que el QR haya sido generado por el backend;
- que exista comunicación con FastAPI.

---

## Los cambios de código no aparecen al ejecutar

Android Studio puede conservar archivos generados de una compilación anterior.

Ejecutar:

```text
Build
→ Clean Project
```

y posteriormente:

```text
Build
→ Rebuild Project
```

Si se modificaron dependencias o archivos de Gradle:

```text
File
→ Sync Project with Gradle Files
```

---

## Gradle no sincroniza

Comprobar:

- conexión a Internet;
- Android SDK instalado;
- Gradle JDK configurado correctamente;
- que no exista una descarga de dependencias interrumpida.

Se recomienda utilizar el JDK incluido con una versión reciente de Android Studio.

---

# Estructura principal del proyecto

```text
app/
├── src/main/
│   ├── AndroidManifest.xml
│   │
│   ├── java/com/example/agrisphere_scanner/
│   │   ├── AdaptadoresAsistencia.kt
│   │   ├── AdaptadoresInvernadero.kt
│   │   ├── AdaptadoresMonitoreo.kt
│   │   ├── ApiService.kt
│   │   ├── AsistenciaIndividualFragment.kt
│   │   ├── DashboardEncargadoActivity.kt
│   │   ├── DashboardFragment.kt
│   │   ├── DashboardTrabajadorFragment.kt
│   │   ├── ExitoPasswordActivity.kt
│   │   ├── FormularioMonitoreoFragment.kt
│   │   ├── HistorialFragment.kt
│   │   ├── InvernaderosFragment.kt
│   │   ├── MainActivity.kt
│   │   ├── MiQrFragment.kt
│   │   ├── NuevaPasswordActivity.kt
│   │   ├── RecuperarPasswordActivity.kt
│   │   ├── ResumenMonitoreoFragment.kt
│   │   ├── RetrofitClient.kt
│   │   ├── ScannerActivity.kt
│   │   └── VerificacionCodigoActivity.kt
│   │
│   └── res/
│       ├── drawable/
│       ├── layout/
│       ├── menu/
│       ├── mipmap/
│       ├── values/
│       └── xml/
│
├── build.gradle.kts
└── ...
```

Los archivos principales de comunicación con el servidor son:

```text
ApiService.kt
RetrofitClient.kt
```

`RetrofitClient.kt` define la dirección del backend y `ApiService.kt` contiene los endpoints utilizados por Android.

---

# Relación con el backend

Este repositorio contiene únicamente la **aplicación móvil Android**.

El backend se mantiene en un repositorio independiente:

```text
https://github.com/JuliVelazquez/AgriSphere
```

Consultar su README para conocer:

- instalación de Python;
- creación del entorno virtual;
- instalación de dependencias;
- PostgreSQL;
- variables de entorno;
- creación de la base de datos;
- tablas;
- datos iniciales;
- ejecución de FastAPI;
- documentación Swagger.

La aplicación Android debe considerarse el cliente del sistema. El backend es responsable de la lógica de negocio, autorización y persistencia.

---

# Seguridad

AgriSphere utiliza en conjunto con el backend:

- JWT para autenticación y sesiones;
- control de acceso basado en roles;
- hashing de contraseñas;
- recuperación mediante OTP;
- geolocalización;
- geocercas;
- códigos QR firmados;
- expiración temporal de los códigos QR.

Ocultar una pantalla de Android no se utiliza como única medida de seguridad.

Los endpoints protegidos también comprueban los permisos y la identidad desde FastAPI.

---

# Consideraciones para producción

La configuración actual está orientada principalmente a desarrollo y pruebas locales.

Actualmente se utiliza:

```text
http://10.0.2.2:8000/
```

para conectar Android Emulator con FastAPI.

En un entorno de producción se debe utilizar una dirección pública mediante HTTPS.

También se debe evitar almacenar en este repositorio:

- contraseñas;
- secretos JWT;
- archivos `.env`;
- credenciales de PostgreSQL;
- claves privadas;
- credenciales de producción.

---

# Estado actual

La versión actual integra funcionalmente:

- autenticación;
- sesión persistente;
- cierre de sesión;
- recuperación de contraseña;
- separación de funciones por rol;
- control de acceso;
- geolocalización;
- geocerca;
- QR dinámico;
- escaneo de QR;
- registro de asistencias;
- consulta de asistencias;
- retardos;
- horas trabajadas;
- permisos;
- consulta de trabajadores;
- consulta de invernaderos;
- monitoreo agrícola;
- evidencias fotográficas;
- historiales.

El proyecto se encuentra preparado actualmente para ejecución y pruebas en entorno local.