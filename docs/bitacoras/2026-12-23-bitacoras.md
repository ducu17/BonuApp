## Entrada #001 — 23 de diciembre de 2026
**Proyecto:** BonuApp (Proyecto Productivo SENA ADSO)  
**Entorno:** Producción — Hostinger VPS (`187.6.170.172`), Docker (`bonuapp-app` / `bonuapp-db`), `https://bonuapp.cloud`  
**Módulo / Archivo afectado:** `src/main/webapp/registro.jsp` (línea 68)  
**Tipo de actividad:** Corrección de incidencia (Bugfix), despliegue en contenedor y pruebas funcionales.

### 1. Síntoma / Problema detectado
* Al intentar registrar un nuevo usuario desde `https://bonuapp.cloud/registro.jsp`, el navegador mostraba la alerta *"No se pudo conectar con el servidor."* mientras el resto de los módulos (búsquedas y generación de bonos) operaban con normalidad.
* En las Herramientas de Desarrollador (DevTools > Console) se evidenciaron dos errores encadenados:
  * `Failed to load resource: the server responded with a status of 404 ()` en `api/registro`
  * `SyntaxError: Unexpected token '<', "<! doctype "... is not valid JSON` en `registro.jsp:85`

### 2. Diagnóstico y Causa Raíz
1. **Desalineación de ruta en el frontend (404):** `RegistroServlet.java` tenía mapeada la ruta unificada `@WebServlet(name = "RegistroServlet", urlPatterns = {"/api/usuarios/registro"})`, pero `registro.jsp` enviaba la petición `POST` hacia `${pageContext.request.contextPath}/api/registro`. Al recibir un HTML de error 404, `response.json()` fallaba en el bloque `catch`.
2. **Validación de duplicidad en base de datos (500 en prueba posterior):** Una vez corregida la ruta, el intento de registro con `patriciaconde2377@gmail.com` devolvió HTTP `500`. Al revisar los logs de `bonuapp-app`, se confirmó la causa real: `Duplicate entry 'patriciaconde2377@gmail.com' for key 'usuarios.email'`.

### 3. Acciones y Cambios Aplicados
* **Ajuste en código fuente (`registro.jsp`, línea 68):** Se actualizó la URL del `fetch` para apuntar a `${pageContext.request.contextPath}/api/usuarios/registro`.
* **Carga y despliegue en el VPS (`srv2227315`):**
  * Subida del archivo desde Windows 11 mediante `scp`:
    ```powershell
    scp "C:\Projects Developers\BonuApp\src\main\webapp\registro.jsp" root@187.6.170.172:/root/registro.jsp
    ```
  * Respaldo y reemplazo dentro del contenedor `bonuapp-app`:
    ```bash
    docker exec bonuapp-app cp /usr/local/tomcat/webapps/ROOT/registro.jsp /tmp/registro.jsp.bak
    docker cp /root/registro.jsp bonuapp-app:/usr/local/tomcat/webapps/ROOT/registro.jsp
    ```
  * Reinicio controlado de Tomcat (`bonuapp-app`, sin afectar `bonuapp-db`):
    ```bash
    docker restart bonuapp-app
    ```
* **Limpieza de entorno local:** Se determinó que ya no es necesario mantener Docker Desktop instalado en el equipo local para operar `bonuapp.cloud`, evitando consumo de espacio en WSL2 (`docker-desktop`).

### 4. Verificación y Resultado
* `docker logs bonuapp-app` confirmó el arranque limpio de Apache Tomcat 10.1.62 (`Server startup in [1732] milliseconds`).
* `grep` dentro del contenedor confirmó la presencia de `/api/usuarios/registro` en `/usr/local/tomcat/webapps/ROOT/registro.jsp:68`.
* Prueba funcional en `https://bonuapp.cloud/registro.jsp` con un correo nuevo: **Registro exitoso verificado** sin errores `404` ni `SyntaxError`.

### 5. Pendientes / Mejoras Identificadas
* [ ] Sincronizar el cambio de `registro.jsp` en el repositorio de GitHub (`ducu17`) mediante GitHub Desktop.
* [ ] Mejorar el manejo de excepciones en `RegistroServlet` / `UsuarioDAO` para devolver `HTTP 409 Conflict` (en lugar de `500`) con mensaje claro cuando el correo o usuario ya existan.
* [ ] Realizar respaldo periódico de la base de datos `bonuapp` en `bonuapp-db` (`mysqldump`) antes de futuros cambios estructurales.

---

## Entrada #002 — 23 de diciembre de 2026
**Proyecto:** BonuApp (Proyecto Productivo SENA ADSO)  
**Entorno:** Producción — Hostinger VPS (`187.6.170.172`), Docker (`bonuapp-app` / `bonuapp-db`), `https://bonuapp.cloud`  
**Módulo / Área:** Flujo completo de usuario (búsqueda, generación y canje de bonos) + respaldo de base de datos + limpieza de entorno local.  
**Tipo de actividad:** Pruebas funcionales E2E, documentación de evidencias y respaldo (backup) operativo.

### 1. Objetivo de la sesión
* Validar el recorrido completo de un usuario registrado en `https://bonuapp.cloud` (búsqueda con acumulación de puntos, generación de bono y canje).
* Verificar y generar un respaldo actualizado de la base de datos `bonuapp` en `bonuapp-db`.
* Confirmar la limpieza de Docker Desktop y WSL2 en el equipo local Windows 11.

### 2. Pruebas funcionales realizadas
1. **Búsqueda y acumulación de puntos:** Usuario registrado ejecutó búsqueda y recibió confirmación (*"¡Búsqueda guardada! Ganaste 10 puntos."*).
2. **Generación de bono:** Se generó correctamente un bono para **Alkosto** por monto de **$20.000**, código **`BN-01`**.
3. **Visualización de detalle:** El bono se mostró en estado *"Disponible para canje"* con vigencia de 30 días calendario.
4. **Canje de bono:** Se ejecutó el canje con confirmación (*"¡Bono canjeado con éxito! Código: BN-01"*).

### 3. Evidencias
* ![Búsqueda guardada y puntos](evidencias/002-01-busqueda-puntos.jpeg)
* ![Bono generado Alkosto](evidencias/002-02-bono-generado-alkosto.jpeg)
* ![Detalle bono Alkosto](evidencias/002-03-detalle-bono-alkosto.jpeg)
* ![Canje exitoso BN-01](evidencias/002-04-canje-exitoso-bn01.jpeg)

### 4. Respaldo y mantenimiento
* **Respaldo MySQL (`bonuapp-db`):** Se detectó un respaldo antiguo (`/root/bonuapp.sql`, 9.0K del 1 de diciembre). Se generó uno actualizado mediante `mysqldump` (`--single-transaction --routines --triggers`):
  * Archivo en VPS: `/root/bonuapp_backup_2026-12-23.sql`
  * Copia descargada a Windows 11 (`Downloads`): `15KB`, transferida al 100% vía `scp` (**no subir a GitHub** por contener correos y contraseñas de usuarios).
  * Verificación: Contiene estructura de tablas y registros actuales (incluidos los nuevos usuarios registrados el 2026-12-23: `IVAN` y `Robinson largo`).
* **Limpieza local (Windows 11):** Se verificó mediante `wsl --list --verbose` que no existen distribuciones residuales de WSL2 (`docker-desktop` ya no se encuentra registrada).

### 5. Estado y próximos pasos
* Flujo principal de **registro → búsqueda → generación de bono → canje** operativo en producción (`https://bonuapp.cloud`).
* [ ] Implementar respuesta `HTTP 409 Conflict` en `RegistroServlet` / `UsuarioDAO` para correos o usuarios duplicados.
* [ ] Mantener respaldos periódicos de `bonuapp-db` antes de cambios estructurales.
* [ ] Continuar pruebas de estabilidad y mejoras funcionales en enero de 2027.