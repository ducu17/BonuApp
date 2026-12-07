<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!doctype html>
<html lang="es">
<head>
  <meta charset="utf-8" />
  <meta name="viewport" content="width=device-width,initial-scale=1.0" />
  <title>BonuApp - Iniciar sesión</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/estilos.css">
  <link href="https://fonts.googleapis.com/css2?family=Inter:wght@300;400;600;700&display=swap" rel="stylesheet">
</head>
<body>
<main class="page">
  <section class="card" role="main" aria-labelledby="login-title">

    <!-- Logo de BonuApp integrado -->
    <img src="${pageContext.request.contextPath}/img/logoBonuApp.webp" class="logo" alt="Logo BonuApp">

    <h1 id="login-title" class="title">Bienvenido a BonuApp</h1>
    <p class="subtitle">Gana bonos por buscar y comprar en tus tiendas aliadas</p>

    <form id="loginForm" class="form" novalidate>

      <div class="campo">
        <label for="email" class="label">Correo electrónico</label>
        <input id="email" type="email" name="email" class="input" placeholder="tucorreo@ejemplo.com" required aria-required="true">
      </div>

      <div class="campo">
        <label for="password" class="label">Contraseña</label>
        <input id="password" type="password" name="password" class="input" placeholder="••••••••" required aria-required="true">
      </div>

      <button type="submit" class="btn-primary">Iniciar sesión</button>

      <div class="links">
        <a href="#" class="link">¿Olvidaste tu contraseña?</a>
        <a href="registro.jsp" class="link">¿No tienes cuenta? Regístrate</a>
      </div>

      <div id="msg" class="msg" aria-live="polite"></div>
    </form>

  </section>
</main>

<script>
  const form = document.getElementById('loginForm');
  const msg = document.getElementById('msg');

  form.addEventListener('submit', async (e) => {
    e.preventDefault();

    const email = form.email.value.trim();
    const password = form.password.value.trim();

    if (!email || !password) {
      msg.textContent = 'Por favor completa todos los campos.';
      msg.className = 'msg error';
      form.email.focus();
      return;
    }

    try {
      const response = await fetch('${pageContext.request.contextPath}/api/usuarios/login', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json'
        },
        body: JSON.stringify({ email, password })
      });

      const resultado = await response.json();

      if (response.ok && resultado.status === 'exito') {
        msg.textContent = resultado.mensaje || '¡Acceso correcto!';
        msg.className = 'msg success';

        setTimeout(() => {
          window.location.href = 'bono.jsp';
        }, 1000);
      } else {
        msg.textContent = resultado.mensaje || 'Error en la autenticación. Credenciales inválidas.';
        msg.className = 'msg error';
      }
    } catch (error) {
      console.error('Error de conexión:', error);
      msg.textContent = 'No se pudo conectar con el servidor.';
      msg.className = 'msg error';
    }
  });
</script>

<footer class="footer-manual">
  <a href="${pageContext.request.contextPath}/docs/manual-usuario-bonuapp.pdf"
     download="Manual-Usuario-BonuApp.pdf"
     class="btn-manual-usuario">
    Descargar Manual de Usuario (PDF)
  </a>
</footer>
</body>
</html>