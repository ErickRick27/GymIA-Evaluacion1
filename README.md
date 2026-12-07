# GymIA — Interfaz de Usuario (Evaluación Sumativa N°1)

## EVALUACION 1
1. **LoginActivity** (`activity_login.xml`): Logo, título de la app, correo, contraseña (`textPassword`) y botones de ingreso/registro.
2. **RegistroActivity** (`activity_registro.xml`): Nombre de atleta, correo, doble contraseña (`textPassword`), selección de objetivo (`RadioGroup`), aceptación de términos (`CheckBox`) y botón de registro.
3. **ListaRutinasActivity** (`activity_lista_rutinas.xml`): Barra superior con acciones y `ScrollView` con tres tarjetas de sesiones de ejemplo.
4. **AgregarRutinaActivity** (`activity_agregar_rutina.xml`): Formulario de nueva sesión (grupo muscular, ejercicio, series, repeticiones, peso en kg y notas).
5. **DetalleRutinaActivity** (`activity_detalle_rutina.xml`): Detalle completo de una rutina y botones de acción (marcar como completada, editar y eliminar).
6. **IaRutinaActivity** (`activity_ia_rutina.xml`): Campo de consulta para el entrenador IA, botón de envío y área de respuesta con ejemplo de rutina generada.

---

## EVALUACION 2

### Configuración, Arquitectura y Navegación
* **Conexión con Firebase Authentication:** Se integró `google-services.json` en `app/`, el permiso `INTERNET` en `AndroidManifest.xml` y la dependencia `firebase-auth` (vía Firebase BoM) para gestionar autenticación real con correo y contraseña.
* **Eventos y referencias:** Todos los botones y enlaces interactivos utilizan `android:onClick` en XML vinculado a sus funciones en Kotlin, obteniendo vistas con `findViewById` y cerrando pantallas secundarias con `finish()`.

### Actualizaciones por Pantalla y Componentes
1. **LoginActivity (`activity_login.xml`):**
   * Validación local de correo vacío, formato de correo (`Patterns.EMAIL_ADDRESS`) y clave mínima de 6 caracteres mediante `.error`, `requestFocus()` y `return`.
   * Inicio de sesión con `signInWithEmailAndPassword`, redirección directa a la lista si existe sesión activa (`auth.currentUser != null`) y navegación hacia `RegistroActivity`.
2. **RegistroActivity (`activity_registro.xml`):**
   * Validación de nombre vacío, correo, longitud de contraseña, coincidencia entre ambas contraseñas y aceptación de términos (`Toast`).
   * Lectura del objetivo seleccionado en el `RadioGroup` (`Fuerza máxima`, `Hipertrofia muscular` o `Resistencia y condición`).
   * Creación de cuenta en Firebase con `createUserWithEmailAndPassword` (controlando `FirebaseAuthUserCollisionException` cuando el correo ya existe), cierre de sesión automático tras registrar y retorno al Login con `finish()`.
3. **ListaRutinasActivity (`activity_lista_rutinas.xml` + `item_ejercicio.xml`):**
   * Reemplazo del `ScrollView` estático por un `RecyclerView` alimentado por `EjercicioAdapter` y la data class `Ejercicio(nombre, peso, series)` con 6 ejercicios de ejemplo.
   * Botón `+1` en cada fila para incrementar dinámicamente el contador de series de ese ejercicio.
   * Navegación al tocar una fila hacia `DetalleRutinaActivity` enviando `nombre`, `peso` y `series` mediante `putExtra`.
   * Botones en la barra superior para abrir Agregar, abrir IA y cerrar sesión (`X`) ejecutando `auth.signOut()`.
4. **AgregarRutinaActivity (`activity_agregar_rutina.xml`):**
   * Incorporación de un `Spinner` para elegir el grupo muscular (`@array/grupos_musculares_array`).
   * Validación de campo vacío en el buscador de ejercicios y despliegue de `Toast` con el grupo seleccionado y el texto buscado.
5. **DetalleRutinaActivity (`activity_detalle_rutina.xml`):**
   * Recepción y visualización dinámica de los datos del ejercicio seleccionado usando `getStringExtra` y `getIntExtra`.
6. **IaRutinaActivity (`activity_ia_rutina.xml`):**
   * Validación de consulta no vacía antes de mostrar la rutina sugerida en el área de respuesta y botón `X` para regresar a la lista con `finish()`.
