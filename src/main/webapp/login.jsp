<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width,initial-scale=1.0" />
    <title>BonuApp - Iniciar Sesión</title>
    <link rel="stylesheet" href="css/estilos.css">
</head>

<body>
<div class="container">

    <img src="img/logoBonuApp.webp" width="150" class="logo" alt="Logo BonuApp">

    <h2>Iniciar Sesión</h2>

    <!-- Formulario configurado con ID para JavaScript -->
    <form id="formLogin">
        <div class="form-group">
            <input type="email" id="email" placeholder="Correo electrónico" required>
        </div>
        <div class="form-group">
            <input type="password" id="password" placeholder="Contraseña" required>
        </div>

        <!-- Parrafo para mostrar los mensajes de respuesta del servidor -->
        <p id="mensaje-error" class="error-texto"></p>

        <button type="submit">Ingresar</button>
    </form>

    <p class="form-footer">
        ¿No tienes cuenta?
        <a href="registro.jsp" class="login-link">Registrarse</a>
    </p>

</div>

<!-- Script de integración con LoginServlet.java -->
<script>
    const formLogin = document.getElementById('formLogin');
    const mensajeError = document.getElementById('mensaje-error');

    formLogin.addEventListener('submit', async function(event) {
        event.preventDefault(); // Evita la recarga de página

        // Capturar datos usando los IDs exactos de los inputs (email y password)
        const datosLogin = {
            email: document.getElementById('email').value,
            password: document.getElementById('password').value
        };

        try {
            // Enviar petición POST en formato JSON al endpoint unificado
            const respuesta = await fetch('${pageContext.request.contextPath}/api/usuarios/login', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify(datosLogin)
            });

            const resultado = await respuesta.json();

            // Evaluar respuesta del Servlet (200 OK vs 401 Unauthorized)
            if (respuesta.ok && resultado.status === 'exito') {
                mensajeError.style.color = "green";
                mensajeError.textContent = "✅ " + resultado.mensaje;

                setTimeout(() => {
                    window.location.href = "bono.jsp";
                }, 1500);
            } else {
                mensajeError.style.color = "red";
                mensajeError.textContent = "❌ " + (resultado.mensaje || "Error en la autenticación");
            }
        } catch (error) {
            console.error("Error al conectar con la API:", error);
            mensajeError.style.color = "red";
            mensajeError.textContent = "⚠️ Error de conexión con el servidor backend.";
        }
    });
</script>
</body>
</html>


